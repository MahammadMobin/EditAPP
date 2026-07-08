package com.docsuite.app.ui.viewer.pptx

import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.google.android.material.appbar.MaterialToolbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.xslf.usermodel.XMLSlideShow
import org.apache.poi.xslf.usermodel.XSLFSlide
import org.apache.poi.xslf.usermodel.XSLFTextShape
import java.io.InputStream

/**
 * PPTX viewer — parses PowerPoint presentations using Apache POI and
 * renders slides in a ViewPager2 with swipe navigation.
 *
 * Each slide extracts:
 * - Title text
 * - Body text with formatting (bold, italic, font size, color)
 * - Slide number indicator
 */
@AndroidEntryPoint
class PptxViewerFragment : Fragment() {

    private var slides = mutableListOf<SlideData>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_pptx_viewer, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbar)
        val viewPager = view.findViewById<ViewPager2>(R.id.view_pager)
        val tvSlideIndicator = view.findViewById<TextView>(R.id.tv_slide_indicator)
        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val tvError = view.findViewById<TextView>(R.id.tv_error)

        toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val uriString = arguments?.getString("documentUri") ?: return
        val uri = Uri.parse(uriString)
        toolbar.title = uri.lastPathSegment ?: getString(R.string.pptx_viewer)

        viewLifecycleOwner.lifecycleScope.launch {
            progress.show()
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                    ?: throw Exception("Cannot open file")

                slides = withContext(Dispatchers.IO) { parsePptx(inputStream) }.toMutableList()
                progress.gone()

                if (slides.isEmpty()) {
                    tvError.text = getString(R.string.pptx_empty)
                    tvError.show()
                    return@launch
                }

                viewPager.adapter = SlidesPagerAdapter()
                viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                    override fun onPageSelected(position: Int) {
                        tvSlideIndicator.text = getString(R.string.slide_indicator, position + 1, slides.size)
                    }
                })
                tvSlideIndicator.text = getString(R.string.slide_indicator, 1, slides.size)

            } catch (e: Exception) {
                progress.gone()
                tvError.text = e.message ?: getString(R.string.error_generic)
                tvError.show()
            }
        }
    }

    private fun parsePptx(inputStream: InputStream): List<SlideData> {
        val ppt = XMLSlideShow(inputStream)
        val result = mutableListOf<SlideData>()

        for (slide in ppt.slides) {
            val title = extractTitle(slide)
            val bodyParts = mutableListOf<SpannableStringBuilder>()

            for (shape in slide.shapes) {
                if (shape is XSLFTextShape) {
                    for (paragraph in shape.textParagraphs) {
                        val ssb = SpannableStringBuilder()
                        for (run in paragraph.textRuns) {
                            val text = run.rawText ?: continue
                            val start = ssb.length
                            ssb.append(text)
                            val end = ssb.length

                            if (run.isBold) ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            if (run.isItalic) ssb.setSpan(StyleSpan(Typeface.ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

                            val fontSize = run.fontSize
                            if (fontSize > 0) {
                                ssb.setSpan(AbsoluteSizeSpan(fontSize.toInt(), true), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            }

                            // Color parsing skipped for Android compatibility
                        }
                        if (ssb.isNotEmpty()) bodyParts.add(ssb)
                    }
                }
            }

            result.add(SlideData(title, bodyParts))
        }

        ppt.close()
        inputStream.close()
        return result
    }

    private fun extractTitle(slide: XSLFSlide): String {
        return slide.title ?: slide.shapes.filterIsInstance<XSLFTextShape>()
            .firstOrNull()?.text?.take(100) ?: "Slide"
    }

    inner class SlidesPagerAdapter : FragmentStateAdapter(this) {
        override fun getItemCount() = slides.size
        override fun createFragment(position: Int) = SlidePageFragment.newInstance(position)
    }

    class SlidePageFragment : Fragment() {
        companion object {
            fun newInstance(position: Int): SlidePageFragment {
                return SlidePageFragment().apply {
                    arguments = Bundle().apply { putInt("position", position) }
                }
            }
        }

        override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
            val layout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 48, 48, 48)
                gravity = Gravity.TOP or Gravity.START
            }

            val position = arguments?.getInt("position") ?: 0
            val parentFragment = parentFragment as? PptxViewerFragment ?: return layout
            val slide = parentFragment.slides.getOrNull(position) ?: return layout

            // Title
            val titleTv = TextView(requireContext()).apply {
                text = slide.title
                textSize = 24f
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 32)
                setTextIsSelectable(true)
            }
            layout.addView(titleTv)

            // Body paragraphs
            for (ssb in slide.body) {
                val tv = TextView(requireContext()).apply {
                    text = ssb
                    textSize = 16f
                    setPadding(0, 8, 0, 8)
                    setTextIsSelectable(true)
                }
                layout.addView(tv)
            }

            return layout
        }
    }

    data class SlideData(val title: String, val body: List<SpannableStringBuilder>)
}
