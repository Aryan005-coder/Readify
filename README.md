<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/Room%20DB-003B57?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room Database" />
  <img src="https://img.shields.io/badge/Open%20Library-E84D39?style=for-the-badge&logoColor=white" alt="Open Library API" />
</p>

<h1 align="center">📖 Readify</h1>

<p align="center">
  <b>Search. Download. Read Offline.</b><br/>
  A modern Android book reader app built with Jetpack Compose & the Open Library API.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Min%20SDK-24-blue?style=flat-square" alt="Min SDK" />
  <img src="https://img.shields.io/badge/Target%20SDK-35-green?style=flat-square" alt="Target SDK" />
  <img src="https://img.shields.io/badge/Version-1.0-orange?style=flat-square" alt="Version" />
  <img src="https://img.shields.io/github/license/Aryan005-coder/Readify?style=flat-square" alt="License" />
</p>

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔍 **Smart Search** | Search millions of books via the [Open Library API](https://openlibrary.org/) with debounced real-time results |
| 📥 **Download Books** | Download books as PDFs from Internet Archive with real-time progress tracking |
| 📚 **In-App Reader** | Built-in book reader with adjustable font sizes and multiple reading themes (Light, Sepia, Dark) |
| 💾 **Offline Storage** | Downloaded books are persisted locally using Room Database for offline access |
| 📄 **Book Descriptions** | Fetch and display detailed descriptions from Open Library's works API |
| 🎨 **Material 3 UI** | Beautiful, modern UI following Material Design 3 guidelines with dynamic theming |
| 🌙 **Edge-to-Edge** | Full edge-to-edge display support for an immersive reading experience |

---

## 🏗️ Architecture

Readify follows the **MVVM (Model-View-ViewModel)** architecture pattern with a clean separation of concerns:

```
📂 com.example.readify
├── 📂 data/local           # Room Database (Entity, DAO, Database)
├── 📂 model                # Data models (Book)
├── 📂 navigation           # Screen routes & navigation logic
├── 📂 repository           # Data layer (API calls + Room operations)
├── 📂 screens              # UI Composables (Home, Description, Reader)
├── 📂 ui/theme             # Material 3 theming (Colors, Typography, Theme)
├── 📂 viewmodel            # Business logic & state management
└── 📄 MainActivity.kt      # Single Activity entry point
```

```mermaid
graph TD
    A[MainActivity] --> B[AppNavigation]
    B --> C[HomeScreen]
    B --> D[BookDescriptionScreen]
    B --> E[BookReaderScreen]
    C --> F[BookViewModel]
    D --> F
    E --> F
    F --> G[BookRepository]
    G --> H[Open Library API]
    G --> I[Internet Archive API]
    G --> J[Room Database]
    J --> K[BookDao]
    K --> L[BookEntity]
```

---

## 📱 Screens

### 🏠 Home Screen
- **Welcome greeting** with personalized subtitle
- **Search bar** with real-time debounced search (600ms delay)
- **Book cards** showing title, author, publish year, rating, size & download status
- **Gradient book covers** with unique colors per book (hash-based)
- **One-tap download** with circular progress indicator

### 📖 Book Description Screen
- **Large book cover** with gradient background
- **Metadata display** — title, author, first publish year
- **Rating & size badges** with styled pill UI
- **Dynamic description** fetched live from Open Library
- **Bottom action bar** — Download / Progress / Read Now

### 📕 Book Reader Screen
- **Serif typography** for authentic reading feel
- **Three reader themes** — Light (Alabaster), Sepia (Warm), Dark (Deep Black)
- **Adjustable font size** — 12sp to 28sp range
- **Scroll progress bar** at the top
- **Chapter-based content** layout

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| **Kotlin** | Primary language |
| **Jetpack Compose** | Declarative UI framework |
| **Material 3** | Design system & components |
| **Room Database** | Local persistence for downloaded books |
| **Coroutines & Flow** | Async operations & reactive data |
| **Open Library API** | Book search & metadata |
| **Internet Archive** | PDF book downloads |
| **MVVM** | Architecture pattern |

---

## 🔌 API Integration

### Open Library Search API
```
GET https://openlibrary.org/search.json?q={query}&limit=15
```
Returns book metadata: title, author, cover ID, publish year, and Internet Archive identifiers.

### Open Library Works API
```
GET https://openlibrary.org{workKey}.json
```
Fetches detailed book descriptions for the description screen.

### Internet Archive Download
```
GET https://archive.org/download/{archiveId}/{archiveId}.pdf
```
Downloads actual PDF files with streaming progress support.

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** Ladybug or later
- **JDK 11** or higher
- **Android SDK 35** (compileSdk)
- **Min SDK 24** (Android 7.0 Nougat)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/Aryan005-coder/Readify.git
   ```
2. **Open in Android Studio**
   ```
   File → Open → Select the Readify folder
   ```
3. **Sync Gradle**
   ```
   Android Studio will automatically sync dependencies
   ```
4. **Run the app**
   ```
   Click ▶️ Run or press Shift+F10
   ```

> **Note:** The app requires an active internet connection for searching and downloading books. Downloaded books can be read offline.

---

## 📦 Dependencies

```kotlin
// Core
androidx.core:core-ktx
androidx.lifecycle:lifecycle-runtime-ktx
androidx.activity:activity-compose

// Compose
androidx.compose:compose-bom (Bill of Materials)
androidx.compose.ui
androidx.compose.ui.graphics
androidx.compose.material3

// Room Database
androidx.room:room-runtime
androidx.room:room-ktx
androidx.room:room-compiler (kapt)

// Testing
junit
androidx.test.ext:junit
androidx.test.espresso:espresso-core
androidx.compose.ui:ui-test-junit4
```

---

## 🗃️ Database Schema

```sql
CREATE TABLE downloaded_books (
    key         TEXT PRIMARY KEY,   -- Open Library work key
    title       TEXT NOT NULL,
    author      TEXT NOT NULL,
    coverUrl    TEXT,
    publishYear INTEGER,
    rating      REAL NOT NULL,
    size        TEXT NOT NULL,
    localPath   TEXT NOT NULL,      -- Path to local file
    downloadedAt INTEGER NOT NULL,  -- Download timestamp
    archiveId   TEXT               -- Internet Archive ID
);
```

---

## 🤝 Contributing

Contributions are welcome! Here's how you can help:

1. **Fork** the repository
2. **Create** your feature branch (`git checkout -b feature/amazing-feature`)
3. **Commit** your changes (`git commit -m 'Add amazing feature'`)
4. **Push** to the branch (`git push origin feature/amazing-feature`)
5. **Open** a Pull Request

---

## 📝 License

This project is open source and available under the [MIT License](LICENSE).

---

## 👨‍💻 Author

**Aryan Singh**

- GitHub: [@Aryan005-coder](https://github.com/Aryan005-coder)

---

<p align="center">
  Made with ❤️ using Jetpack Compose
</p>
