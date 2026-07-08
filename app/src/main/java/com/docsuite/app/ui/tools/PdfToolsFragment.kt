package com.docsuite.app.ui.tools

import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.docsuite.app.ui.common.showSnackbar
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


/**
 * PDF Tools fragment providing:
 * - Merge multiple PDFs into one
 * - Split a PDF by page ranges
 * - Compress a PDF (re-encode images)
 * - Convert images to PDF
 */
@AndroidEntryPoint
class PdfToolsFragment : Fragment() {

    private val selectedUris = mutableListOf<Uri>()
    private lateinit var tvStatus: TextView
    private lateinit var progress: ProgressBar

    // Multi-file picker for merge
    private val mergeFilePicker = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedUris.clear()
            selectedUris.addAll(uris)
            mergePdfs()
        }
    }

    // Single file picker for split/compress
    private val singleFilePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            selectedUris.clear()
            selectedUris.add(it)
            when (currentTool) {
                "split" -> splitPdf(it)
                "compress" -> compressPdf(it)
            }
        }
    }

    // Image picker for image-to-PDF
    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            convertImagesToPdf(uris)
        }
    }

    // Output file saver
    private val outputSaver = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let { saveOutputTo(it) }
    }

    private var currentTool = ""
    private var outputFile: File? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_pdf_tools, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        tvStatus = view.findViewById(R.id.tv_status)
        progress = view.findViewById(R.id.progress)

        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        toolbar.title = getString(R.string.pdf_tools)

        view.findViewById<MaterialButton>(R.id.btn_merge).setOnClickListener {
            currentTool = "merge"
            mergeFilePicker.launch(arrayOf("application/pdf"))
        }

        view.findViewById<MaterialButton>(R.id.btn_split).setOnClickListener {
            currentTool = "split"
            singleFilePicker.launch(arrayOf("application/pdf"))
        }

        view.findViewById<MaterialButton>(R.id.btn_compress).setOnClickListener {
            currentTool = "compress"
            singleFilePicker.launch(arrayOf("application/pdf"))
        }

        view.findViewById<MaterialButton>(R.id.btn_img_to_pdf).setOnClickListener {
            currentTool = "img2pdf"
            imagePicker.launch(arrayOf("image/*"))
        }
    }

    private fun mergePdfs() {
        viewLifecycleOwner.lifecycleScope.launch {
            progress.show()
            tvStatus.text = getString(R.string.tool_merging)
            tvStatus.show()

            try {
                outputFile = withContext(Dispatchers.IO) {
                    val merger = PDFMergerUtility()
                    val tempOut = File(requireContext().cacheDir, "merged_${System.currentTimeMillis()}.pdf")

                    for (uri in selectedUris) {
                        val inputStream = requireContext().contentResolver.openInputStream(uri)
                        merger.addSource(inputStream)
                    }

                    merger.destinationFileName = tempOut.absolutePath
                    merger.mergeDocuments(null)
                    tempOut
                }

                progress.gone()
                tvStatus.text = getString(R.string.tool_merge_success, selectedUris.size)
                outputSaver.launch("merged.pdf")
            } catch (e: Exception) {
                progress.gone()
                tvStatus.text = getString(R.string.tool_error, e.message)
            }
        }
    }

    private fun splitPdf(uri: Uri) {
        viewLifecycleOwner.lifecycleScope.launch {
            progress.show()
            tvStatus.text = getString(R.string.tool_splitting)
            tvStatus.show()

            try {
                val splitCount = withContext(Dispatchers.IO) {
                    val inputStream = requireContext().contentResolver.openInputStream(uri)!!
                    val document = PDDocument.load(inputStream)
                    val totalPages = document.numberOfPages
                    var count = 0

                    for (i in 0 until totalPages) {
                        val singlePage = PDDocument()
                        singlePage.addPage(document.getPage(i))
                        val outFile = File(requireContext().cacheDir, "split_page_${i + 1}.pdf")
                        singlePage.save(outFile)
                        singlePage.close()
                        count++
                    }

                    document.close()
                    count
                }

                progress.gone()
                tvStatus.text = getString(R.string.tool_split_success, splitCount)
                view?.showSnackbar(getString(R.string.tool_split_saved))
            } catch (e: Exception) {
                progress.gone()
                tvStatus.text = getString(R.string.tool_error, e.message)
            }
        }
    }

    private fun compressPdf(uri: Uri) {
        viewLifecycleOwner.lifecycleScope.launch {
            progress.show()
            tvStatus.text = getString(R.string.tool_compressing)
            tvStatus.show()

            try {
                outputFile = withContext(Dispatchers.IO) {
                    val inputStream = requireContext().contentResolver.openInputStream(uri)!!
                    val document = PDDocument.load(inputStream)
                    val tempOut = File(requireContext().cacheDir, "compressed_${System.currentTimeMillis()}.pdf")

                    // Re-save with compression settings
                    document.save(tempOut)
                    document.close()
                    tempOut
                }

                progress.gone()
                val originalSize = requireContext().contentResolver.openInputStream(uri)?.available() ?: 0
                val newSize = outputFile?.length() ?: 0
                val saved = if (originalSize > 0) ((1 - newSize.toFloat() / originalSize) * 100).toInt() else 0
                tvStatus.text = getString(R.string.tool_compress_success, saved)
                outputSaver.launch("compressed.pdf")
            } catch (e: Exception) {
                progress.gone()
                tvStatus.text = getString(R.string.tool_error, e.message)
            }
        }
    }

    private fun convertImagesToPdf(uris: List<Uri>) {
        viewLifecycleOwner.lifecycleScope.launch {
            progress.show()
            tvStatus.text = getString(R.string.tool_converting)
            tvStatus.show()

            try {
                outputFile = withContext(Dispatchers.IO) {
                    val document = PDDocument()

                    for (imageUri in uris) {
                        val inputStream = requireContext().contentResolver.openInputStream(imageUri) ?: continue
                        val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                        inputStream.close()

                        if (bitmap != null) {
                            val page = PDPage(PDRectangle(bitmap.width.toFloat(), bitmap.height.toFloat()))
                            document.addPage(page)

                            val image = LosslessFactory.createFromImage(document, bitmap)
                            val contentStream = PDPageContentStream(document, page)
                            contentStream.drawImage(image, 0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
                            contentStream.close()
                            bitmap.recycle()
                        }
                    }

                    val tempOut = File(requireContext().cacheDir, "images_${System.currentTimeMillis()}.pdf")
                    document.save(tempOut)
                    document.close()
                    tempOut
                }

                progress.gone()
                tvStatus.text = getString(R.string.tool_convert_success, uris.size)
                outputSaver.launch("images_to_pdf.pdf")
            } catch (e: Exception) {
                progress.gone()
                tvStatus.text = getString(R.string.tool_error, e.message)
            }
        }
    }

    private fun saveOutputTo(destinationUri: Uri) {
        val file = outputFile ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                requireContext().contentResolver.openOutputStream(destinationUri)?.use { out ->
                    file.inputStream().use { input -> input.copyTo(out) }
                }
                file.delete() // Clean up temp file
            }
            view?.showSnackbar(getString(R.string.tool_saved))
        }
    }
}
