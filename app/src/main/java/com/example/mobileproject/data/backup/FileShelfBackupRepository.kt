package com.example.mobileproject.data.backup

import android.content.Context
import android.net.Uri
import com.example.mobileproject.data.BookRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class FileShelfBackupRepository(
    context: Context,
    private val bookRepository: BookRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ShelfBackupRepository {

    private val contentResolver = context.applicationContext.contentResolver

    override suspend fun export(location: String): Int {
        val books = bookRepository.getAllBooks()
        val json = ShelfBackupSerializer.toJson(books)

        withContext(ioDispatcher) {
            val stream = contentResolver.openOutputStream(Uri.parse(location), "wt")
                ?: throw IOException("Cannot open the file for writing")
            stream.bufferedWriter().use { it.write(json) }
        }
        return books.size
    }

    override suspend fun import(location: String): ImportResult {
        val json = withContext(ioDispatcher) {
            val stream = contentResolver.openInputStream(Uri.parse(location))
                ?: throw IOException("Cannot open the file")
            stream.bufferedReader().use { it.readText() }
        }
        val books = ShelfBackupSerializer.fromJson(json)
        val added = bookRepository.addBooks(books)
        return ImportResult(added = added, skipped = books.size - added)
    }
}