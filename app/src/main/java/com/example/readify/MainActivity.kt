package com.example.readify

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.example.readify.navigation.AppNavigation
import com.example.readify.navigation.Screen
import com.example.readify.screens.BookDescriptionScreen
import com.example.readify.screens.BookReaderScreen
import com.example.readify.screens.DownloadStatus
import com.example.readify.screens.HomeScreen
import com.example.readify.ui.theme.ReadifyTheme
import com.example.readify.viewmodel.BookViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReadifyTheme {
                val viewModel = remember { BookViewModel(application) }
                val navigation = remember { AppNavigation() }

                // Intercept system/hardware back presses when not on the Home screen
                BackHandler(enabled = navigation.currentScreen != Screen.Home) {
                    val current = navigation.currentScreen
                    if (current is Screen.BookReader) {
                        navigation.navigateTo(Screen.BookDescription(current.book))
                    } else {
                        navigation.navigateBack()
                    }
                }

                when (val currentScreen = navigation.currentScreen) {
                    is Screen.Home -> {
                        HomeScreen(
                            viewModel = viewModel,
                            onBookClick = { book ->
                                viewModel.selectBook(book)
                                navigation.navigateTo(Screen.BookDescription(book))
                            }
                        )
                    }
                    is Screen.BookDescription -> {
                        val book = currentScreen.book
                        val status = viewModel.downloadStatuses[book.key] ?: DownloadStatus.IDLE
                        val progress = viewModel.downloadProgress[book.key] ?: 0.0f

                        BookDescriptionScreen(
                            book = book,
                            description = viewModel.bookDescription,
                            isLoadingDescription = viewModel.isLoadingDescription,
                            status = status,
                            progress = progress,
                            onDownloadClick = {
                                viewModel.startBookDownload(book)
                            },
                            onReadClick = {
                                viewModel.getBookLocalPath(book.key) { path ->
                                    navigation.navigateTo(Screen.BookReader(book, path))
                                }
                            },
                            onBackClick = {
                                viewModel.clearSelectedBook()
                                navigation.navigateBack()
                            }
                        )
                    }
                    is Screen.BookReader -> {
                        BookReaderScreen(
                            book = currentScreen.book,
                            filePath = currentScreen.localPath,
                            onBackClick = {
                                navigation.navigateTo(Screen.BookDescription(currentScreen.book))
                            }
                        )
                    }
                }
            }
        }
    }
}