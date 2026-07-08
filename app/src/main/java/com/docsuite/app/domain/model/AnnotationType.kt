package com.docsuite.app.domain.model

/**
 * All supported annotation types for PDF documents.
 */
enum class AnnotationType {
    HIGHLIGHT,
    UNDERLINE,
    STRIKETHROUGH,
    FREEHAND,
    TEXT_NOTE,
    SIGNATURE,
    STAMP,
    IMAGE;

    companion object {
        fun fromString(value: String): AnnotationType {
            return try {
                valueOf(value.uppercase())
            } catch (e: IllegalArgumentException) {
                HIGHLIGHT
            }
        }
    }
}
