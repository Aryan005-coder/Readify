package com.example.readify.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readify.model.Book
import com.example.readify.ui.theme.ReadifyTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDescriptionScreen(
    book: Book,
    description: String,
    isLoadingDescription: Boolean,
    status: DownloadStatus,
    progress: Float,
    onDownloadClick: () -> Unit,
    onReadClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Book Details", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back to Home"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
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
            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                // Book Meta Header section (Cover & Core Info)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Big Book Cover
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
                            .size(width = 110.dp, height = 160.dp)
                            .clip(RoundedCornerShape(12.dp))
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
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "READIFY",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    // Title, Author, Year, Rating
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = book.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "by ${book.author}",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (book.publishYear != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "First Published: ${book.publishYear}",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Rating pill & Size pill
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rating Badge
                            Row(
                                modifier = Modifier
                                    .background(
                                        color = Color(0xFFFFB300).copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Rating",
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = String.format(java.util.Locale.US, "%.1f", book.rating),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            // Size Badge
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = book.size,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Book Description Body
                Text(
                    text = "Description",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (isLoadingDescription) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Text(
                        text = description,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Justify
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Bottom Action Download Bar (Fixed at bottom)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    when (status) {
                        DownloadStatus.IDLE -> {
                            Button(
                                onClick = onDownloadClick,
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DownloadIcon(tint = Color.White, modifier = Modifier.size(22.dp))
                                    Text("Download Book (${book.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        DownloadStatus.DOWNLOADING -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Downloading...",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${(progress * 100).toInt()}%",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            }
                        }
                        DownloadStatus.COMPLETED -> {
                            Button(
                                onClick = onReadClick,
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10B981)
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Success",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text("Read Book Now", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// PREVIEWS FOR DESIGN EDITOR

@Preview(showBackground = true, name = "Description Screen - Light")
@Composable
fun BookDescriptionScreenPreviewLight() {
    val sampleBook = Book(
        key = "/works/OL27448W",
        title = "The Lord of the Rings",
        author = "J.R.R. Tolkien",
        coverUrl = null,
        publishYear = 1954,
        rating = 4.9f,
        size = "8.4 MB"
    )
    ReadifyTheme(darkTheme = false) {
        BookDescriptionScreen(
            book = sampleBook,
            description = "A historical epic masterpiece that tells the story of the Great War of the Ring. The Lord of the Rings has been translated into dozens of languages and has sold over 150 million copies worldwide. It follows Frodo Baggins as he journeyed to Mount Doom to destroy the One Ring.",
            isLoadingDescription = false,
            status = DownloadStatus.IDLE,
            progress = 0.0f,
            onDownloadClick = {},
            onReadClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Description Screen - Dark")
@Composable
fun BookDescriptionScreenPreviewDark() {
    val sampleBook = Book(
        key = "/works/OL27448W",
        title = "The Lord of the Rings",
        author = "J.R.R. Tolkien",
        coverUrl = null,
        publishYear = 1954,
        rating = 4.9f,
        size = "8.4 MB"
    )
    ReadifyTheme(darkTheme = true) {
        BookDescriptionScreen(
            book = sampleBook,
            description = "A historical epic masterpiece that tells the story of the Great War of the Ring. The Lord of the Rings has been translated into dozens of languages and has sold over 150 million copies worldwide. It follows Frodo Baggins as he journeyed to Mount Doom to destroy the One Ring.",
            isLoadingDescription = false,
            status = DownloadStatus.DOWNLOADING,
            progress = 0.65f,
            onDownloadClick = {},
            onReadClick = {},
            onBackClick = {}
        )
    }
}
