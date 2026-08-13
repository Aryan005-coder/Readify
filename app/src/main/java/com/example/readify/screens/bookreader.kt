package com.example.readify.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readify.model.Book
import com.example.readify.ui.theme.ReadifyTheme
import java.io.File

// Reader themes
enum class ReaderTheme(
    val backgroundColor: Color,
    val textColor: Color,
    val controlBgColor: Color,
    val controlTextColor: Color
) {
    LIGHT(
        backgroundColor = Color(0xFFFAF9F6), // Alabaster white
        textColor = Color(0xFF1E1E1E),
        controlBgColor = Color(0xFFE5E4E2),
        controlTextColor = Color(0xFF333333)
    ),
    SEPIA(
        backgroundColor = Color(0xFFF4ECD8), // Soft warm sepia
        textColor = Color(0xFF5B4636),
        controlBgColor = Color(0xFFE8DCC4),
        controlTextColor = Color(0xFF5B4636)
    ),
    DARK(
        backgroundColor = Color(0xFF121212), // Deep black
        textColor = Color(0xFFE0E0E0),
        controlBgColor = Color(0xFF262626),
        controlTextColor = Color(0xFFB0B0B0)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookReaderScreen(
    book: Book,
    filePath: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var readerTheme by remember { mutableStateOf(ReaderTheme.SEPIA) }
    var textSizeSp by remember { mutableStateOf(17f) }
    
    val scrollState = rememberScrollState()
    
    // Read local file contents
    val rawContent = remember(filePath) {
        try {
            val file = File(filePath)
            if (file.exists()) {
                file.readText()
            } else {
                "Book file not found. Please try re-downloading."
            }
        } catch (e: Exception) {
            "Error loading book: ${e.localizedMessage}"
        }
    }

    // Expand content with mock chapters for an authentic reading feel
    val bookText = remember(rawContent) {
        if (rawContent.contains("Readify Downloaded") || rawContent.contains("Readify Local Book")) {
            """
            $rawContent
            
            
            CHAPTER I. THE JOURNEY BEGINS
            
            The sun was setting behind the rolling hills of the northern country, casting long, dramatic shadows across the winding path. A single traveler, cloaked in deep emerald green, walked with a steady, determined pace. The air was crisp, scented with pine and the promise of rain.
            
            Every step forward felt like a step away from the life they had known, a life of comfort, quiet mornings, and safe boundaries. But the call of adventure, or perhaps the weight of destiny, had drawn them into the wild lands. 
            
            In their leather satchel lay the ancient key, cold to the touch and engraved with symbols no scholar in the capital could decipher. It was a burden, a mystery, and a guide. Where it would lead was uncertain, but there was no turning back now.
            
            
            CHAPTER II. AN UNEXPECTED ENCOUNTER
            
            As dusk fell and the stars began to poke holes in the velvet canopy of the night sky, a faint amber glow appeared in the distance. It was a campfire, tucked neatly under the shelter of an overhanging rock face.
            
            The traveler slowed down, keeping hand on the hilt of the small dagger at their belt. The crackle of wood and the scent of roasting herbs drifted forward. A low voice hummed a melancholy tune, a melody older than the trees surrounding them.
            
            "You can step forward, traveler," a voice called out from the shadows, calm and warm. "The woods are cold tonight, and there is stew enough for two."
            
            The traveler stepped into the light of the fire, where an old man sat cross-legged, eyes twinkling with ancient wisdom. "Thank you," the traveler replied, letting go of the dagger. The first chapter of their story was writing itself.
            """.trimIndent()
        } else {
            rawContent
        }
    }

    // Calculate scroll progress percentage
    val scrollProgress = if (scrollState.maxValue > 0) {
        scrollState.value.toFloat() / scrollState.maxValue.toFloat()
    } else {
        0.0f
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = book.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = readerTheme.textColor
                            )
                            Text(
                                text = book.author,
                                fontSize = 12.sp,
                                color = readerTheme.textColor.copy(alpha = 0.7f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Exit Reader",
                                tint = readerTheme.textColor
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = readerTheme.backgroundColor
                    )
                )
                // Reading progress indicator at top of reader
                LinearProgressIndicator(
                    progress = { scrollProgress },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = readerTheme.backgroundColor
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(readerTheme.backgroundColor)
        ) {
            // Text Viewport
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(vertical = 16.dp)
                ) {
                    Text(
                        text = bookText,
                        fontSize = textSizeSp.sp,
                        lineHeight = (textSizeSp * 1.55f).sp,
                        color = readerTheme.textColor,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Justify,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(100.dp)) // Buffer at the end of the book
                }
            }

            // Reader Controls Bar (Font Size, Themes)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = readerTheme.backgroundColor
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Font controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "A",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = readerTheme.textColor,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            
                            FilledTonalButton(
                                onClick = { if (textSizeSp > 12f) textSizeSp -= 1f },
                                modifier = Modifier.height(36.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = readerTheme.controlBgColor,
                                    contentColor = readerTheme.controlTextColor
                                )
                            ) {
                                Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            FilledTonalButton(
                                onClick = { if (textSizeSp < 28f) textSizeSp += 1f },
                                modifier = Modifier.height(36.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = readerTheme.controlBgColor,
                                    contentColor = readerTheme.controlTextColor
                                )
                            ) {
                                Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            Text(
                                text = "A",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = readerTheme.textColor,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }

                        // Theme switchers
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Light theme button
                            IconButton(
                                onClick = { readerTheme = ReaderTheme.LIGHT },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ReaderTheme.LIGHT.backgroundColor)
                            ) {}
                            
                            // Sepia theme button
                            IconButton(
                                onClick = { readerTheme = ReaderTheme.SEPIA },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ReaderTheme.SEPIA.backgroundColor)
                            ) {}
                            
                            // Dark theme button
                            IconButton(
                                onClick = { readerTheme = ReaderTheme.DARK },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ReaderTheme.DARK.backgroundColor)
                            ) {}
                        }
                    }
                }
            }
        }
    }
}

// PREVIEW FOR READER

@Preview(showBackground = true)
@Composable
fun BookReaderScreenPreview() {
    val sampleBook = Book(
        key = "/works/OL1",
        title = "The Hobbit",
        author = "J.R.R. Tolkien",
        coverUrl = null,
        publishYear = 1937,
        rating = 4.8f,
        size = "4.2 MB"
    )
    ReadifyTheme {
        BookReaderScreen(
            book = sampleBook,
            filePath = "",
            onBackClick = {}
        )
    }
}
