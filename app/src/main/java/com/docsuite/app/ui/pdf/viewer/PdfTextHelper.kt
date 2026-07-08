package com.docsuite.app.ui.pdf.viewer

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

/**
 * Utility class for PDF text extraction, search, and outline parsing.
 * Uses PDFBox-Android for text operations (PdfRenderer doesn't support text).
 */
object PdfTextHelper {

    /**
     * Extracts all text from a PDF document.
     * @param inputStream InputStream of the PDF file
     * @return Full extracted text, or empty string on failure
     */
    suspend fun extractAllText(inputStream: InputStream): String = withContext(Dispatchers.IO) {
        try {
            val document = PDDocument.load(inputStream)
            val stripper = PDFTextStripper()
            val text = stripper.getText(document)
            document.close()
            text
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Extracts text from a specific page.
     * @param inputStream InputStream of the PDF (must be reopened for each call)
     * @param pageNumber 0-indexed page number
     */
    suspend fun extractPageText(inputStream: InputStream, pageNumber: Int): String = withContext(Dispatchers.IO) {
        try {
            val document = PDDocument.load(inputStream)
            val stripper = PDFTextStripper().apply {
                startPage = pageNumber + 1 // PDFBox is 1-indexed
                endPage = pageNumber + 1
            }
            val text = stripper.getText(document)
            document.close()
            text
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Searches for a query string across all pages of a PDF.
     * Returns a list of (pageIndex, matchCount, contextSnippet) tuples.
     */
    suspend fun searchInDocument(
        inputStream: InputStream,
        query: String,
        maxResults: Int = 100
    ): List<SearchResult> = withContext(Dispatchers.IO) {
        val results = mutableListOf<SearchResult>()
        if (query.isBlank()) return@withContext results

        try {
            val document = PDDocument.load(inputStream)
            val totalPages = document.numberOfPages
            val queryLower = query.lowercase()

            for (i in 0 until totalPages) {
                if (results.size >= maxResults) break

                val stripper = PDFTextStripper().apply {
                    startPage = i + 1
                    endPage = i + 1
                }
                val pageText = stripper.getText(document)
                val pageLower = pageText.lowercase()

                var searchFrom = 0
                var matchCount = 0
                var firstSnippet = ""

                while (true) {
                    val idx = pageLower.indexOf(queryLower, searchFrom)
                    if (idx < 0) break
                    matchCount++
                    if (firstSnippet.isEmpty()) {
                        val snippetStart = maxOf(0, idx - 40)
                        val snippetEnd = minOf(pageText.length, idx + query.length + 40)
                        firstSnippet = "..." + pageText.substring(snippetStart, snippetEnd).trim() + "..."
                    }
                    searchFrom = idx + 1
                }

                if (matchCount > 0) {
                    results.add(SearchResult(i, matchCount, firstSnippet))
                }
            }
            document.close()
        } catch (e: Exception) {
            // Search failed silently
        }
        results
    }

    /**
     * Parses the PDF document outline (table of contents / bookmarks).
     */
    suspend fun getOutline(inputStream: InputStream): List<OutlineItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<OutlineItem>()
        try {
            val document = PDDocument.load(inputStream)
            val outline: PDDocumentOutline? = document.documentCatalog.documentOutline
            if (outline != null) {
                parseOutlineItems(outline.getFirstChild(), items, 0, document)
            }
            document.close()
        } catch (e: Exception) {
            // No outline or parsing failed
        }
        items
    }

    private fun parseOutlineItems(
        item: PDOutlineItem?,
        items: MutableList<OutlineItem>,
        depth: Int,
        document: PDDocument
    ) {
        var current = item
        while (current != null) {
            val pageNumber = try {
                val dest = current.destination
                if (dest is com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination) {
                    dest.retrievePageNumber()
                } else {
                    val action = current.action
                    if (action is com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionGoTo) {
                        val actionDest = action.destination
                        if (actionDest is com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination) {
                            actionDest.retrievePageNumber()
                        } else -1
                    } else -1
                }
            } catch (e: Exception) { -1 }

            items.add(OutlineItem(
                title = current.title ?: "",
                pageNumber = pageNumber,
                depth = depth
            ))

            // Recurse into children
            parseOutlineItems(current.firstChild, items, depth + 1, document)
            current = current.nextSibling
        }
    }

    data class SearchResult(
        val pageIndex: Int,
        val matchCount: Int,
        val snippet: String
    )

    data class OutlineItem(
        val title: String,
        val pageNumber: Int,
        val depth: Int
    )
}
