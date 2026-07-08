package com.docsuite.app.ui.home.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.docsuite.app.R
import com.docsuite.app.databinding.ItemQuickToolBinding

data class QuickTool(
    val id: String,
    val label: String,
    val iconRes: Int
)

class QuickToolsAdapter(
    private val onClick: (QuickTool) -> Unit
) : ListAdapter<QuickTool, QuickToolsAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQuickToolBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemQuickToolBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(tool: QuickTool) {
            binding.tvLabel.text = tool.label
            binding.ivIcon.setImageResource(tool.iconRes)
            binding.card.setOnClickListener { onClick(tool) }
        }
    }

    companion object {
        fun getDefaultTools(context: Context): List<QuickTool> = listOf(
            QuickTool("merge", context.getString(R.string.tool_merge_pdf), R.drawable.ic_add),
            QuickTool("split", context.getString(R.string.tool_split_pdf), R.drawable.ic_add),
            QuickTool("compress", context.getString(R.string.tool_compress), R.drawable.ic_add),
            QuickTool("img2pdf", context.getString(R.string.tool_image_to_pdf), R.drawable.ic_add),
            QuickTool("scan", context.getString(R.string.tool_scan), R.drawable.ic_search),
            QuickTool("convert", context.getString(R.string.tool_convert), R.drawable.ic_add)
        )

        private val DiffCallback = object : DiffUtil.ItemCallback<QuickTool>() {
            override fun areItemsTheSame(old: QuickTool, new: QuickTool) = old.id == new.id
            override fun areContentsTheSame(old: QuickTool, new: QuickTool) = old == new
        }
    }
}
