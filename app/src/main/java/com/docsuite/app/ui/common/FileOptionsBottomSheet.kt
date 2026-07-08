package com.docsuite.app.ui.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.docsuite.app.R
import com.docsuite.app.domain.model.Document
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * Bottom sheet presenting file operations for a selected document.
 */
class FileOptionsBottomSheet : BottomSheetDialogFragment() {

    var document: Document? = null
    var onOptionSelected: ((String) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val root = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 32, 0, 32)
        }

        // File name header
        val header = TextView(requireContext()).apply {
            text = document?.name ?: getString(R.string.file_options)
            textSize = 18f
            setPadding(48, 24, 48, 24)
            setTextColor(context.getColor(com.google.android.material.R.color.material_on_surface_emphasis_high_type))
        }
        root.addView(header)

        // Add divider
        val divider = View(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1
            ).apply { setMargins(0, 8, 0, 8) }
            setBackgroundColor(context.getColor(com.google.android.material.R.color.material_on_surface_emphasis_medium))
            alpha = 0.12f
        }
        root.addView(divider)

        val isFavorite = document?.isFavorite == true
        val options = listOf(
            if (isFavorite) getString(R.string.action_unfavorite) else getString(R.string.action_favorite),
            getString(R.string.action_share),
            getString(R.string.action_rename),
            getString(R.string.action_move),
            getString(R.string.action_tag),
            getString(R.string.action_info),
            getString(R.string.action_print),
            getString(R.string.action_delete)
        )

        for (option in options) {
            val item = TextView(requireContext()).apply {
                text = option
                textSize = 16f
                setPadding(48, 36, 48, 36)
                isClickable = true
                isFocusable = true
                setBackgroundResource(android.R.attr.selectableItemBackground.let {
                    val attrs = intArrayOf(it)
                    val ta = context.obtainStyledAttributes(attrs)
                    val resId = ta.getResourceId(0, 0)
                    ta.recycle()
                    resId
                })
                setOnClickListener {
                    onOptionSelected?.invoke(option)
                    dismiss()
                }
                // Make delete option red
                if (option == getString(R.string.action_delete)) {
                    setTextColor(context.getColor(com.google.android.material.R.color.design_default_color_error))
                }
            }
            root.addView(item)
        }

        return root
    }

    companion object {
        const val TAG = "FileOptionsBottomSheet"

        fun newInstance(document: Document): FileOptionsBottomSheet {
            return FileOptionsBottomSheet().apply {
                this.document = document
            }
        }
    }
}
