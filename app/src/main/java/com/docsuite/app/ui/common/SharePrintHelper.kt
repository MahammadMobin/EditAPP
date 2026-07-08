package com.docsuite.app.ui.common

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.docsuite.app.R
import java.io.File

/**
 * Utility for sharing and printing documents.
 */
object SharePrintHelper {

    /**
     * Share a document via Android's share sheet.
     */
    fun shareDocument(fragment: Fragment, uri: Uri, mimeType: String, fileName: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        fragment.startActivity(Intent.createChooser(shareIntent, fragment.getString(R.string.action_share)))
    }

    /**
     * Print a PDF document using Android's print framework.
     */
    fun printPdf(context: Context, uri: Uri, documentName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printAdapter = webView.createPrintDocumentAdapter(documentName)
                printManager.print(
                    documentName,
                    printAdapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setResolution(PrintAttributes.Resolution("default", "Default", 300, 300))
                        .build()
                )
            }
        }
        webView.loadUrl(uri.toString())
    }

    /**
     * Share a file from internal storage via FileProvider.
     */
    fun shareFile(fragment: Fragment, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(
            fragment.requireContext(),
            "${fragment.requireContext().packageName}.fileprovider",
            file
        )
        shareDocument(fragment, uri, mimeType, file.name)
    }
}
