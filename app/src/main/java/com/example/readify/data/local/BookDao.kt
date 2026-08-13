package com.example.readify.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) defining SQL query operations for Room.
 */
@Dao
interface BookDao {

    @Query("SELECT * FROM downloaded_books ORDER BY downloadedAt DESC")
    fun getAllDownloadedBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM downloaded_books WHERE `key` = :key LIMIT 1")
    suspend fun getBookByKey(key: String): BookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Query("DELETE FROM downloaded_books WHERE `key` = :key")
    suspend fun deleteBookByKey(key: String)
}
