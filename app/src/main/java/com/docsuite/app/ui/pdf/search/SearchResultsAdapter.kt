package com.docsuite.app.ui.pdf.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.docsuite.app.R
import com.docsuite.app.ui.pdf.viewer.PdfTextHelper

class SearchResultsAdapter(
    private val results: List<PdfTextHelper.SearchResult>,
    private val onClick: (PdfTextHelper.SearchResult) -> Unit
) : RecyclerView.Adapter<SearchResultsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(results[position])
    }

    override fun getItemCount() = results.size

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvPage: TextView = view.findViewById(R.id.tv_page)
        private val tvSnippet: TextView = view.findViewById(R.id.tv_snippet)
        private val tvMatches: TextView = view.findViewById(R.id.tv_matches)

        fun bind(result: PdfTextHelper.SearchResult) {
            tvPage.text = "Page ${result.pageIndex + 1}"
            tvSnippet.text = result.snippet
            tvMatches.text = "${result.matchCount} match${if (result.matchCount > 1) "es" else ""}"
            itemView.setOnClickListener { onClick(result) }
        }
    }
}
