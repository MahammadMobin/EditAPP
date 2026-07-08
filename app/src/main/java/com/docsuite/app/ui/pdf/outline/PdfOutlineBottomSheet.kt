package com.docsuite.app.ui.pdf.outline

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.docsuite.app.R
import com.docsuite.app.ui.common.gone
import com.docsuite.app.ui.common.show
import com.docsuite.app.ui.pdf.viewer.PdfTextHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * Bottom sheet showing PDF table of contents (document outline).
 * Displays nested outline items with indentation based on depth.
 */
class PdfOutlineBottomSheet : BottomSheetDialogFragment() {

    var outlineItems: List<PdfTextHelper.OutlineItem> = emptyList()
    var onItemClicked: ((pageIndex: Int) -> Unit)? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.bottomsheet_pdf_outline, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvOutline = view.findViewById<RecyclerView>(R.id.rv_outline)
        val tvEmpty = view.findViewById<TextView>(R.id.tv_empty)
        val tvTitle = view.findViewById<TextView>(R.id.tv_title)

        tvTitle.text = getString(R.string.pdf_table_of_contents)

        if (outlineItems.isEmpty()) {
            tvEmpty.show()
            rvOutline.gone()
        } else {
            tvEmpty.gone()
            rvOutline.show()
            rvOutline.layoutManager = LinearLayoutManager(requireContext())
            rvOutline.adapter = OutlineAdapter(outlineItems) { item ->
                if (item.pageNumber >= 0) {
                    onItemClicked?.invoke(item.pageNumber)
                    dismiss()
                }
            }
        }
    }

    companion object {
        const val TAG = "PdfOutlineBottomSheet"
    }
}

class OutlineAdapter(
    private val items: List<PdfTextHelper.OutlineItem>,
    private val onClick: (PdfTextHelper.OutlineItem) -> Unit
) : RecyclerView.Adapter<OutlineAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_outline, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvTitle: TextView = view.findViewById(R.id.tv_title)
        private val tvPage: TextView = view.findViewById(R.id.tv_page)

        fun bind(item: PdfTextHelper.OutlineItem) {
            // Indent based on depth
            val indent = item.depth * 24
            itemView.setPadding(indent + 48, itemView.paddingTop, itemView.paddingRight, itemView.paddingBottom)

            tvTitle.text = item.title
            tvPage.text = if (item.pageNumber >= 0) "Page ${item.pageNumber + 1}" else ""
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
