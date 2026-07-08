package com.docsuite.app.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.docsuite.app.databinding.ItemFileBrowserBinding
import com.docsuite.app.domain.model.Document
import com.docsuite.app.ui.common.loadThumbnail
import com.docsuite.app.util.FileUtils

class FileBrowserAdapter(
    private val onClick: (Document) -> Unit,
    private val onMoreClick: (Document) -> Unit
) : ListAdapter<Document, FileBrowserAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFileBrowserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemFileBrowserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(document: Document) {
            binding.tvName.text = document.name
            binding.tvMeta.text = buildString {
                append(document.type.displayName)
                append(" • ")
                append(document.formattedSize)
                document.lastOpenedAt?.let {
                    append(" • ")
                    append(FileUtils.formatTimestamp(it))
                }
            }
            binding.ivIcon.loadThumbnail(document.thumbnailPath)
            binding.itemRoot.setOnClickListener { onClick(document) }
            binding.ivMore.setOnClickListener { onMoreClick(document) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Document>() {
        override fun areItemsTheSame(old: Document, new: Document) = old.id == new.id
        override fun areContentsTheSame(old: Document, new: Document) = old == new
    }
}
