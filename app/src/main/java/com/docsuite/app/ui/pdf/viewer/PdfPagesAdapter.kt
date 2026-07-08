package com.docsuite.app.ui.pdf.viewer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.util.LruCache
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

/**
 * RecyclerView adapter that renders PDF pages as Bitmaps using PdfRenderer.
 *
 * Uses an LRU cache to hold recently rendered pages in memory,
 * avoiding redundant re-rendering during scroll.
 *
 * Each page is rendered at the screen width for crisp display.
 */
class PdfPagesAdapter(
    private val renderer: PdfRenderer,
    private val context: Context
) : RecyclerView.Adapter<PdfPagesAdapter.PageViewHolder>() {

    private val screenWidth = context.resources.displayMetrics.widthPixels

    // Cache up to 10 pages in memory (~10 * 4MB = ~40MB at ARGB_8888)
    private val bitmapCache = object : LruCache<Int, Bitmap>(10) {
        override fun entryRemoved(
            evicted: Boolean, key: Int?, oldValue: Bitmap?, newValue: Bitmap?
        ) {
            if (evicted && oldValue != null && !oldValue.isRecycled) {
                oldValue.recycle()
            }
        }
    }

    override fun getItemCount(): Int = renderer.pageCount

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val imageView = ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
        }
        return PageViewHolder(imageView)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        val cached = bitmapCache.get(position)
        if (cached != null && !cached.isRecycled) {
            holder.imageView.setImageBitmap(cached)
            return
        }

        // Render page synchronously (RecyclerView handles threading via prefetch)
        try {
            val page = renderer.openPage(position)
            val scale = screenWidth.toFloat() / page.width
            val width = screenWidth
            val height = (page.height * scale).toInt()
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()

            bitmapCache.put(position, bitmap)
            holder.imageView.setImageBitmap(bitmap)
        } catch (e: Exception) {
            // Failed to render this page — show nothing
            holder.imageView.setImageBitmap(null)
        }
    }

    override fun onViewRecycled(holder: PageViewHolder) {
        super.onViewRecycled(holder)
        holder.imageView.setImageBitmap(null)
    }

    fun close() {
        bitmapCache.evictAll()
    }

    class PageViewHolder(val imageView: ImageView) : RecyclerView.ViewHolder(imageView)
}
