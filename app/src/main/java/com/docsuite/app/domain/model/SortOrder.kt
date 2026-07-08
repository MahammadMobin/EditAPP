package com.docsuite.app.domain.model

enum class SortOrder(val displayNameRes: String) {
    NAME_ASC("Name (A-Z)"),
    NAME_DESC("Name (Z-A)"),
    DATE_NEWEST("Newest first"),
    DATE_OLDEST("Oldest first"),
    SIZE_LARGEST("Largest first"),
    SIZE_SMALLEST("Smallest first"),
    TYPE("By type")
}
