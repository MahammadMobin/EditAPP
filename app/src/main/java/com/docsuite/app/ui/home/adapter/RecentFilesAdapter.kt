package com.docsuite.app.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.docsuite.app.databinding.ItemRecentFileBinding
import com.docsuite.app.domain.model.Document
import com.docsuite.app.domain.model.DocumentType
import com.docsuite.app.ui.common.loadThumbnail
import com.docsuite.app.util.FileUtils

class RecentFilesAdapter(
    private val onClick: (Document) -> Unit
) : ListAdapter<Document, RecentFilesAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentFileBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemRecentFileBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(document: Document) {
            binding.tvName.text = document.name
            binding.tvDate.text = document.lastOpenedAt?.let { FileUtils.formatTimestamp(it) } ?: ""
            binding.tvTypeBadge.text = document.type.displayName
            binding.ivThumbnail.loadThumbnail(document.thumbnailPath)
            binding.card.setOnClickListener { onClick(document) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Document>() {
        override fun areItemsTheSame(old: Document, new: Document) = old.id == new.id
        override fun areContentsTheSame(old: Document, new: Document) = old == new
    }
}
