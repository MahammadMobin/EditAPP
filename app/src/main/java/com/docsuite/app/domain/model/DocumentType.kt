package com.docsuite.app.domain.model

/**
 * Supported document types and their associated MIME types.
 */
enum class DocumentType(val displayName: String, val extensions: List<String>) {
    PDF("PDF", listOf("pdf")),
    DOCX("Word", listOf("docx", "doc")),
    PPTX("PowerPoint", listOf("pptx", "ppt")),
    XLSX("Excel", listOf("xlsx", "xls")),
    TXT("Text", listOf("txt", "md", "csv", "json", "xml", "html", "log")),
    IMAGE("Image", listOf("jpg", "jpeg", "png", "webp", "bmp", "gif")),
    UNKNOWN("Unknown", emptyList());

    companion object {
        fun fromMimeType(mimeType: String): DocumentType = when {
            mimeType == "application/pdf" -> PDF
            mimeType.contains("wordprocessingml") || mimeType == "application/msword" -> DOCX
            mimeType.contains("presentationml") || mimeType == "application/vnd.ms-powerpoint" -> PPTX
            mimeType.contains("spreadsheetml") || mimeType == "application/vnd.ms-excel" -> XLSX
            mimeType.startsWith("text/") -> TXT
            mimeType.startsWith("image/") -> IMAGE
            else -> UNKNOWN
        }

        fun fromExtension(extension: String): DocumentType {
            val ext = extension.lowercase().removePrefix(".")
            return entries.find { ext in it.extensions } ?: UNKNOWN
        }
    }
}
