package com.example.readify.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readify.model.Book
import com.example.readify.ui.theme.ReadifyTheme
import com.example.readify.viewmodel.BookViewModel

@Composable
fun DownloadIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        
        // Draw the downward arrow stem
        val stemWidth = width * 0.16f
        val stemHeight = height * 0.45f
        val stemLeft = (width - stemWidth) / 2f
        val stemTop = height * 0.15f
        drawRect(
            color = tint,
            topLeft = androidx.compose.ui.geometry.Offset(stemLeft, stemTop),
            size = androidx.compose.ui.geometry.Size(stemWidth, stemHeight)
        )
        
        // Draw the arrow head (triangle)
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(width * 0.22f, height * 0.58f)
            lineTo(width * 0.78f, height * 0.58f)
            lineTo(width * 0.5f, height * 0.85f)
            close()
        }
        drawPath(path = path, color = tint)

        // Draw horizontal line at the bottom
        val barWidth = width * 0.7f
        val barHeight = height * 0.08f
        val barLeft = (width - barWidth) / 2f
        val barTop = height * 0.82f
        drawRect(
            color = tint,
            topLeft = androidx.compose.ui.geometry.Offset(barLeft, barTop),
            size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
        )
    }
}

// State for book downloads
enum class DownloadStatus {
    IDLE, DOWNLOADING, COMPLETED
}

/**
 * HomeScreen wrapper that binds the layout to the BookViewModel.
 */
@Composable
fun HomeScreen(
    viewModel: BookViewModel,
    onBookClick: (Book) -> Unit,
    modifier: Modifier = Modifier
) {
    HomeScreenContent(
        books = viewModel.books,
        searchQuery = viewModel.searchQuery,
        isLoading = viewModel.isLoading,
        errorMessage = viewModel.errorMessage,
        downloadStatuses = viewModel.downloadStatuses,
        downloadProgress = viewModel.downloadProgress,
        onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
        onBookClick = onBookClick,
        onDownloadClick = { viewModel.startBookDownload(it) },
        modifier = modifier
    )
}

/**
 * Decoupled, state-hoisted layout content for HomeScreen.
 * This makes it easily mockable for previews without instantiating ViewModels.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    books: List<Book>,
    searchQuery: String,
    isLoading: Boolean,
    errorMessage: String?,
    downloadStatuses: Map<String, DownloadStatus>,
    downloadProgress: Map<String, Float>,
    onSearchQueryChange: (String) -> Unit,
    onBookClick: (Book) -> Unit,
    onDownloadClick: (Book) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Readify",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // App Greeting & Introduction
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Welcome Back!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Search books via Open Library API & read offline",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }

            // Styled Search Bar (EditText replacement in Jetpack Compose)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                placeholder = { Text("Search books by title, author...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Icon",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                )
            )

            // Book List Container / Loader / Errors
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else if (errorMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try searching for keywords like \"Hobbit\", \"Kotlin\", or \"History\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(books, key = { it.key }) { book ->
                            val status = downloadStatuses[book.key] ?: DownloadStatus.IDLE
                            val progress = downloadProgress[book.key] ?: 0.0f

                            BookCard(
                                book = book,
                                status = status,
                                progress = progress,
                                onDownloadClick = { onDownloadClick(book) },
                                onTitleClick = { onBookClick(book) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookCard(
    book: Book,
    status: DownloadStatus,
    progress: Float,
    onDownloadClick: () -> Unit,
    onTitleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Book Cover - gradient container with initials
            val coverGradient = remember(book.key) {
                val hash = book.key.hashCode()
                val gradients = listOf(
                    listOf(Color(0xFF6366F1), Color(0xFF4F46E5)),
                    listOf(Color(0xFFEC4899), Color(0xFFDB2777)),
                    listOf(Color(0xFF10B981), Color(0xFF059669)),
                    listOf(Color(0xFFF59E0B), Color(0xFFD97706)),
                    listOf(Color(0xFF8B5CF6), Color(0xFF7C3AED)),
                    listOf(Color(0xFF06B6D4), Color(0xFF0891B2)),
                    listOf(Color(0xFFEF4444), Color(0xFFDC2626))
                )
                gradients[kotlin.math.abs(hash) % gradients.size]
            }

            Box(
                modifier = Modifier
                    .size(width = 75.dp, height = 105.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(coverGradient)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val initials = if (book.title.length >= 2) {
                        book.title.take(2).uppercase()
                    } else {
                        book.title.take(1).uppercase()
                    }
                    Text(
                        text = initials,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "BOOK",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Book Details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                if (book.publishYear != null) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = book.publishYear.toString(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Title (clickable link)
                Text(
                    text = book.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { onTitleClick() }
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Author
                Text(
                    text = "by ${book.author}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Rating & Size
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating Star",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = String.format(java.util.Locale.US, "%.1f", book.rating),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = book.size,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Download Status & Action Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp)
            ) {
                when (status) {
                    DownloadStatus.IDLE -> {
                        FilledIconButton(
                            onClick = onDownloadClick,
                            modifier = Modifier.size(40.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            DownloadIcon(
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    DownloadStatus.DOWNLOADING -> {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(36.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp,
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    DownloadStatus.COMPLETED -> {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = Color(0xFF10B981).copy(alpha = 0.15f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Downloaded",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// PREVIEWS FOR DESIGN EDITOR

@Preview(showBackground = true, name = "Light Mode Search Preview")
@Composable
fun HomeScreenPreviewLight() {
    val mockBooks = listOf(
        Book("/works/OL1", "The Hobbit", "J.R.R. Tolkien", null, 1937, 4.8f, "4.2 MB"),
        Book("/works/OL2, ", "1984", "George Orwell", null, 1949, 4.7f, "2.1 MB"),
        Book("/works/OL3", "The Great Gatsby", "F. Scott Fitzgerald", null, 1925, 4.5f, "3.5 MB")
    )
    val mockStatuses = mapOf("/works/OL2" to DownloadStatus.COMPLETED, "/works/OL3" to DownloadStatus.DOWNLOADING)
    val mockProgress = mapOf("/works/OL3" to 0.45f)

    ReadifyTheme(darkTheme = false) {
        HomeScreenContent(
            books = mockBooks,
            searchQuery = "Classic",
            isLoading = false,
            errorMessage = null,
            downloadStatuses = mockStatuses,
            downloadProgress = mockProgress,
            onSearchQueryChange = {},
            onBookClick = {},
            onDownloadClick = {}
        )
    }
}
