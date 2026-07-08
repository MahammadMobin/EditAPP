package com.docsuite.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * User-defined tags for flexible document categorization.
 * Many-to-many relationship with documents via [DocumentTagCrossRef].
 */
@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    /** Hex color string (e.g., "#FF5722") for visual tag chips */
    @ColumnInfo(name = "color")
    val color: String = "#6750A4"
)
