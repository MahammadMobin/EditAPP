package com.docsuite.app.ui.pdf.viewer

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.docsuite.app.R
import com.docsuite.app.databinding.FragmentPdfViewerBinding
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * PDF viewer fragment using Android's PdfRenderer API.
 * Renders pages as Bitmaps in a vertical RecyclerView for continuous scrolling.
 *
 * Performance strategy:
 * - Pages are rendered on-demand by the RecyclerView adapter
 * - Bitmap memory is managed via an LRU cache in the adapter
 * - RecyclerView prefetch loads adjacent pages
 */
@AndroidEntryPoint
class PdfViewerFragment : Fragment() {

    private var _binding: FragmentPdfViewerBinding? = null
    private val binding get() = _binding!!

    private val args: PdfViewerFragmentArgs by navArgs()

    private var pdfRenderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfAdapter: PdfPagesAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPdfViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnRetry.setOnClickListener {
            openPdf()
        }

        openPdf()
    }

    private fun openPdf() {
        binding.loadingOverlay.show()
        binding.errorState.gone()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val uriString = arguments?.getString("documentUri") ?: return@launch showError()
                val uri = Uri.parse(uriString)

                withContext(Dispatchers.IO) {
                    fileDescriptor = requireContext().contentResolver.openFileDescriptor(uri, "r")
                    pdfRenderer = fileDescriptor?.let { PdfRenderer(it) }
                }

                val renderer = pdfRenderer ?: return@launch showError()
                val pageCount = renderer.pageCount

                binding.toolbar.title = uri.lastPathSegment ?: getString(R.string.pdf_viewer)

                // Setup RecyclerView
                pdfAdapter = PdfPagesAdapter(renderer, requireContext())
                binding.rvPdfPages.apply {
                    layoutManager = LinearLayoutManager(requireContext())
                    adapter = pdfAdapter
                    setHasFixedSize(false)

                    addOnScrollListener(object : RecyclerView.OnScrollListener() {
                        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                            val lm = recyclerView.layoutManager as LinearLayoutManager
                            val firstVisible = lm.findFirstVisibleItemPosition()
                            if (firstVisible >= 0) {
                                binding.tvPageIndicator.text = getString(
                                    R.string.pdf_page_of, firstVisible + 1, pageCount
                                )
                            }
                        }
                    })
                }

                binding.tvPageIndicator.text = getString(R.string.pdf_page_of, 1, pageCount)
                binding.loadingOverlay.gone()

            } catch (e: Exception) {
                showError()
            }
        }
    }

    private fun showError() {
        binding.loadingOverlay.gone()
        binding.errorState.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        pdfAdapter?.close()
        pdfRenderer?.close()
        fileDescriptor?.close()
        _binding = null
    }
}
