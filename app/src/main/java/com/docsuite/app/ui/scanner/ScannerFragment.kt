package com.docsuite.app.ui.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.docsuite.app.ui.common.showSnackbar
import com.google.android.material.button.MaterialButton
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@AndroidEntryPoint
class ScannerFragment : Fragment() {

    private lateinit var viewFinder: PreviewView
    private lateinit var btnCapture: MaterialButton
    private lateinit var btnSavePdf: MaterialButton
    private lateinit var btnExtractText: MaterialButton
    private lateinit var tvResult: TextView
    private lateinit var overlay: View

    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    private var capturedBitmap: Bitmap? = null

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startCamera()
            } else {
                view?.showSnackbar("Camera permission is required")
                findNavController().navigateUp()
            }
        }

    private val outputSaver = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let { saveToPdf(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_scanner, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewFinder = view.findViewById(R.id.view_finder)
        btnCapture = view.findViewById(R.id.btn_capture)
        btnSavePdf = view.findViewById(R.id.btn_save_pdf)
        btnExtractText = view.findViewById(R.id.btn_extract_text)
        tvResult = view.findViewById(R.id.tv_result)
        overlay = view.findViewById(R.id.flash_overlay)

        cameraExecutor = Executors.newSingleThreadExecutor()

        btnCapture.setOnClickListener { takePhoto() }
        btnSavePdf.setOnClickListener { outputSaver.launch("scan_${System.currentTimeMillis()}.pdf") }
        btnExtractText.setOnClickListener { extractText() }
        view.findViewById<View>(R.id.btn_close).setOnClickListener { findNavController().navigateUp() }

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(viewFinder.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder().build()
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            } catch (exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return
        
        // Flash overlay effect
        overlay.show()
        overlay.postDelayed({ overlay.gone() }, 50)

        val photoFile = File(requireContext().cacheDir, "temp_scan.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e(TAG, "Photo capture failed: ${exc.message}", exc)
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    processCapturedImage(photoFile)
                }
            }
        )
    }

    private fun processCapturedImage(file: File) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            
            // Adjust rotation (simplistic)
            val matrix = Matrix().apply { postRotate(90f) }
            capturedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            
            withContext(Dispatchers.Main) {
                btnCapture.gone()
                viewFinder.gone()
                btnSavePdf.show()
                btnExtractText.show()
                tvResult.show()
                tvResult.text = getString(R.string.scan_success)
            }
            file.delete()
        }
    }

    private fun extractText() {
        val bitmap = capturedBitmap ?: return
        tvResult.text = getString(R.string.scan_extracting)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val image = InputImage.fromBitmap(bitmap, 0)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                val result = recognizer.process(image).await()
                
                tvResult.text = if (result.text.isBlank()) getString(R.string.scan_no_text) else result.text
            } catch (e: Exception) {
                tvResult.text = getString(R.string.error_generic)
            }
        }
    }

    private fun saveToPdf(destinationUri: Uri) {
        val bitmap = capturedBitmap ?: return
        
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val document = PDDocument()
                    val page = PDPage(PDRectangle(bitmap.width.toFloat(), bitmap.height.toFloat()))
                    document.addPage(page)

                    val pdfImage = LosslessFactory.createFromImage(document, bitmap)
                    val contentStream = PDPageContentStream(document, page)
                    contentStream.drawImage(pdfImage, 0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
                    contentStream.close()

                    requireContext().contentResolver.openOutputStream(destinationUri)?.use { out ->
                        document.save(out)
                    }
                    document.close()
                }
                view?.showSnackbar(getString(R.string.tool_saved))
                findNavController().navigateUp()
            } catch (e: Exception) {
                view?.showSnackbar(getString(R.string.error_generic))
            }
        }
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    override fun onDestroyView() {
        super.onDestroyView()
        cameraExecutor.shutdown()
        capturedBitmap?.recycle()
    }

    companion object {
        private const val TAG = "ScannerFragment"
    }
}
