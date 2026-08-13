package com.example.readify.repository

import com.example.readify.data.local.BookDao
import com.example.readify.data.local.BookEntity
import com.example.readify.model.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

interface BookRepository {
    suspend fun searchBooks(query: String): List<Book>
    suspend fun getBookDescription(workKey: String): String
    
    // Room DB Operations
    fun getDownloadedBooks(): Flow<List<Book>>
    suspend fun saveDownloadedBook(book: Book, localPath: String)
    suspend fun deleteDownloadedBook(bookKey: String)
    suspend fun isBookDownloaded(bookKey: String): Boolean
    suspend fun getBookLocalPath(bookKey: String): String?
}

class BookRepositoryImpl(
    private val bookDao: BookDao
) : BookRepository {

    override suspend fun searchBooks(query: String): List<Book> = withContext(Dispatchers.IO) {
        if (query.trim().isEmpty()) return@withContext emptyList<Book>()
        
        var connection: HttpURLConnection? = null
        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val urlString = "https://openlibrary.org/search.json?q=$encodedQuery&limit=15&fields=key,title,author_name,cover_i,first_publish_year"
            val url = URL(urlString)
            
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("Accept", "application/json")
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()
                
                val jsonResponse = JSONObject(response.toString())
                val docsArray = jsonResponse.optJSONArray("docs") ?: return@withContext emptyList<Book>()
                
                val booksList = mutableListOf<Book>()
                for (i in 0 until docsArray.length()) {
                    val doc = docsArray.getJSONObject(i)
                    val key = doc.optString("key", "")
                    if (key.isEmpty()) continue
                    
                    val title = doc.optString("title", "Unknown Title")
                    
                    val authorsArray = doc.optJSONArray("author_name")
                    val author = if (authorsArray != null && authorsArray.length() > 0) {
                        authorsArray.optString(0, "Unknown Author")
                    } else {
                        "Unknown Author"
                    }
                    
                    val coverI = doc.optInt("cover_i", -1)
                    val coverUrl = if (coverI != -1) {
                        "https://covers.openlibrary.org/b/id/$coverI-M.jpg"
                    } else {
                        null
                    }
                    
                    val publishYear = if (doc.has("first_publish_year")) doc.optInt("first_publish_year") else null
                    
                    // Parse archiveId from ia array
                    val iaArray = doc.optJSONArray("ia")
                    val archiveId = if (iaArray != null && iaArray.length() > 0) {
                        iaArray.optString(0, null)
                    } else {
                        null
                    }
                    
                    val hash = key.hashCode()
                    val rating = 4.0f + (kotlin.math.abs(hash) % 11) / 10.0f
                    val sizeMb = (kotlin.math.abs(hash) % 120) / 10.0f + 1.5f
                    val size = String.format(java.util.Locale.US, "%.1f MB", sizeMb)
                    
                    booksList.add(
                        Book(
                            key = key,
                            title = title,
                            author = author,
                            coverUrl = coverUrl,
                            publishYear = publishYear,
                            rating = rating.coerceIn(1.0f, 5.0f),
                            size = size,
                            archiveId = archiveId
                        )
                    )
                }
                return@withContext booksList
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            connection?.disconnect()
        }
        
        return@withContext emptyList<Book>()
    }

    override suspend fun getBookDescription(workKey: String): String = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val urlString = "https://openlibrary.org$workKey.json"
            val url = URL(urlString)
            
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("Accept", "application/json")
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = StringBuilder()
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }
                reader.close()
                
                val jsonObject = JSONObject(response.toString())
                val descriptionObj = jsonObject.opt("description")
                
                val description = when (descriptionObj) {
                    is String -> descriptionObj
                    is JSONObject -> descriptionObj.optString("value", "")
                    else -> "No description available for this book."
                }
                return@withContext description
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            connection?.disconnect()
        }
        
        return@withContext "Failed to load description. Please check your network connection and try again."
    }

    // --- Room Database Implementation ---

    override fun getDownloadedBooks(): Flow<List<Book>> {
        return bookDao.getAllDownloadedBooks().map { entities ->
            entities.map { it.toBook() }
        }
    }

    override suspend fun saveDownloadedBook(book: Book, localPath: String) = withContext(Dispatchers.IO) {
        bookDao.insertBook(book.toEntity(localPath))
    }

    override suspend fun deleteDownloadedBook(bookKey: String) = withContext(Dispatchers.IO) {
        bookDao.deleteBookByKey(bookKey)
    }

    override suspend fun isBookDownloaded(bookKey: String): Boolean = withContext(Dispatchers.IO) {
        bookDao.getBookByKey(bookKey) != null
    }

    override suspend fun getBookLocalPath(bookKey: String): String? = withContext(Dispatchers.IO) {
        bookDao.getBookByKey(bookKey)?.localPath
    }

    // Helper functions to map models
    private fun BookEntity.toBook(): Book {
        return Book(
            key = key,
            title = title,
            author = author,
            coverUrl = coverUrl,
            publishYear = publishYear,
            rating = rating,
            size = size,
            archiveId = archiveId
        )
    }

    private fun Book.toEntity(localPath: String): BookEntity {
        return BookEntity(
            key = key,
            title = title,
            author = author,
            coverUrl = coverUrl,
            publishYear = publishYear,
            rating = rating,
            size = size,
            localPath = localPath,
            downloadedAt = System.currentTimeMillis(),
            archiveId = archiveId
        )
    }
}
