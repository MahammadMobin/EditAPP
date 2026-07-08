package com.docsuite.app.ui.viewer.docx

import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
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
import androidx.navigation.fragment.navArgs
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.google.android.material.appbar.MaterialToolbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.apache.poi.xwpf.usermodel.XWPFParagraph
import org.apache.poi.xwpf.usermodel.XWPFTable
import java.io.InputStream

/**
 * DOCX viewer — parses Word documents using Apache POI and renders
 * content into native Android TextViews with formatting.
 *
 * Supports:
 * - Paragraph text with bold, italic, underline, font size
 * - Tables rendered as formatted text grids
 * - Heading styles (H1-H6) with appropriate sizes
 * - Color support
 */
@AndroidEntryPoint
class DocxViewerFragment : Fragment() {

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
        toolbar.title = uri.lastPathSegment ?: getString(R.string.docx_viewer)

        viewLifecycleOwner.lifecycleScope.launch {
            progress.show()
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                    ?: throw Exception("Cannot open file")

                val views = withContext(Dispatchers.IO) {
                    parseDocx(inputStream)
                }

                progress.gone()
                for (ssb in views) {
                    val tv = TextView(requireContext()).apply {
                        text = ssb
                        setPadding(48, 8, 48, 8)
                        textSize = 15f
                        setTextIsSelectable(true)
                    }
                    contentLayout.addView(tv)
                }
            } catch (e: Exception) {
                progress.gone()
                tvError.text = e.message ?: getString(R.string.error_generic)
                tvError.show()
            }
        }
    }

    private fun parseDocx(inputStream: InputStream): List<SpannableStringBuilder> {
        val result = mutableListOf<SpannableStringBuilder>()
        val document = XWPFDocument(inputStream)

        for (element in document.bodyElements) {
            when (element) {
                is XWPFParagraph -> {
                    val ssb = parseParagraph(element)
                    if (ssb.isNotEmpty()) result.add(ssb)
                }
                is XWPFTable -> {
                    result.add(parseTable(element))
                }
            }
        }

        document.close()
        inputStream.close()
        return result
    }

    private fun parseParagraph(paragraph: XWPFParagraph): SpannableStringBuilder {
        val ssb = SpannableStringBuilder()

        // Detect heading style
        val styleName = paragraph.style ?: ""
        val headingLevel = when {
            styleName.contains("Heading1", true) || styleName == "heading 1" -> 1
            styleName.contains("Heading2", true) || styleName == "heading 2" -> 2
            styleName.contains("Heading3", true) || styleName == "heading 3" -> 3
            styleName.contains("Heading4", true) || styleName == "heading 4" -> 4
            else -> 0
        }

        for (run in paragraph.runs) {
            val text = run.text() ?: continue
            val start = ssb.length
            ssb.append(text)
            val end = ssb.length

            // Bold
            if (run.isBold) {
                ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            // Italic
            if (run.isItalic) {
                ssb.setSpan(StyleSpan(Typeface.ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            // Underline
            if (run.underline != org.apache.poi.xwpf.usermodel.UnderlinePatterns.NONE) {
                ssb.setSpan(UnderlineSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            // Font size
            val fontSize = run.fontSize
            if (fontSize > 0) {
                ssb.setSpan(AbsoluteSizeSpan(fontSize, true), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            // Color
            val color = run.color
            if (color != null && color != "000000") {
                try {
                    val colorInt = android.graphics.Color.parseColor("#$color")
                    ssb.setSpan(ForegroundColorSpan(colorInt), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                } catch (_: Exception) {}
            }
        }

        // Apply heading sizing
        if (headingLevel > 0 && ssb.isNotEmpty()) {
            val scale = when (headingLevel) {
                1 -> 1.8f
                2 -> 1.5f
                3 -> 1.3f
                else -> 1.15f
            }
            ssb.setSpan(RelativeSizeSpan(scale), 0, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            ssb.setSpan(StyleSpan(Typeface.BOLD), 0, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        return ssb
    }

    private fun parseTable(table: XWPFTable): SpannableStringBuilder {
        val ssb = SpannableStringBuilder()
        ssb.append("┌─────────────────────────────┐\n")

        for ((rowIdx, row) in table.rows.withIndex()) {
            ssb.append("│ ")
            for ((cellIdx, cell) in row.tableCells.withIndex()) {
                val cellText = cell.text.take(20)
                ssb.append(cellText.padEnd(20))
                if (cellIdx < row.tableCells.size - 1) ssb.append(" │ ")
            }
            ssb.append(" │\n")
            if (rowIdx == 0) {
                ssb.append("├─────────────────────────────┤\n")
            }
        }

        ssb.append("└─────────────────────────────┘\n")
        return ssb
    }
}
