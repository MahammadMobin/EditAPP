package com.docsuite.app.data.source

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

/**
 * Generates thumbnail images for documents.
 * Currently supports PDF thumbnails via PdfRenderer.
 */
class ThumbnailGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val thumbnailDir: File by lazy {
        File(context.filesDir, "thumbnails").also { if (!it.exists()) it.mkdirs() }
    }

    /**
     * Generates a thumbnail for the first page of a PDF document.
     * @return Path to the generated thumbnail file, or null on failure.
     */
    suspend fun generatePdfThumbnail(uri: Uri, documentId: Long): String? = withContext(Dispatchers.IO) {
        try {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return@withContext null
            val renderer = PdfRenderer(pfd)
            if (renderer.pageCount == 0) {
                renderer.close()
                pfd.close()
                return@withContext null
            }

            val page = renderer.openPage(0)
            val width = 300 // thumbnail width in pixels
            val height = (width.toFloat() / page.width * page.height).toInt()
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            renderer.close()
            pfd.close()

            val file = File(thumbnailDir, "thumb_${documentId}.webp")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, 75, out)
            }
            bitmap.recycle()

            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}
