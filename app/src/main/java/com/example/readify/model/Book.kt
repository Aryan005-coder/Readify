package com.example.readify.model

/**
 * Representation of a book entity in Readify.
 */
data class Book(
    val key: String,         // e.g. "/works/OL27448W"
    val title: String,
    val author: String,
    val coverUrl: String?,
    val publishYear: Int?,
    val rating: Float,
    val size: String,
    val archiveId: String? = null   // Internet Archive identifier for PDF downloading
)
