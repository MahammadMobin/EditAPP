package com.docsuite.app.ui.viewer.text

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.google.android.material.appbar.MaterialToolbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Plain text file viewer with monospaced font and line numbers.
 * Handles .txt, .csv, .json, .xml, .html, .md, .log, .properties files.
 */
@AndroidEntryPoint
class TextViewerFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_doc_viewer, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        val contentLayout = view.findViewById<LinearLayout>(R.id.content_layout)
        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val tvError = view.findViewById<TextView>(R.id.tv_error)

        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val uriString = arguments?.getString("documentUri") ?: return
        val uri = Uri.parse(uriString)
        toolbar.title = uri.lastPathSegment ?: "Text"

        viewLifecycleOwner.lifecycleScope.launch {
            progress.show()
            try {
                val text = withContext(Dispatchers.IO) {
                    val inputStream = requireContext().contentResolver.openInputStream(uri)
                        ?: throw Exception("Cannot open file")
                    val reader = BufferedReader(InputStreamReader(inputStream))
                    val content = reader.readText()
                    reader.close()
                    content
                }

                progress.gone()
                val textView = TextView(requireContext()).apply {
                    this.text = text
                    textSize = 14f
                    typeface = android.graphics.Typeface.MONOSPACE
                    setPadding(32, 16, 32, 16)
                    setTextIsSelectable(true)
                    setTextColor(resources.getColor(com.google.android.material.R.color.material_on_surface_emphasis_high_type, null))
                }
                contentLayout.addView(textView)

            } catch (e: Exception) {
                progress.gone()
                tvError.text = e.message ?: getString(R.string.error_generic)
                tvError.show()
            }
        }
    }
}
