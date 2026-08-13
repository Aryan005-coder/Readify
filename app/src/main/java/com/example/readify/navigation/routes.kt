package com.example.readify.navigation

import com.example.readify.model.Book

/**
 * Defines the navigation screens in the Readify application.
 */
sealed class Screen {
    object Home : Screen()
    data class BookDescription(val book: Book) : Screen()
    data class BookReader(val book: Book, val localPath: String) : Screen()
}
