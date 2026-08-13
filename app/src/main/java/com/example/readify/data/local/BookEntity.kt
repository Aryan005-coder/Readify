package com.example.readify.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database entity representing a downloaded book.
 */
@Entity(tableName = "downloaded_books")
data class BookEntity(
    @PrimaryKey
    val key: String,         // Open Library work key, e.g., "/works/OL123W"
    val title: String,
    val author: String,
    val coverUrl: String?,
    val publishYear: Int?,
    val rating: Float,
    val size: String,
    val localPath: String,   // Absolute local path to the saved PDF file
    val downloadedAt: Long,  // Unix timestamp when download occurred
    val archiveId: String?   // Internet Archive identifier for PDF downloading
)
