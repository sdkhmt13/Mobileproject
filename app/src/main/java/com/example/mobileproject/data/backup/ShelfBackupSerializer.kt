package com.example.mobileproject.data.backup

import com.example.mobileproject.data.Book
import com.google.gson.GsonBuilder
import com.google.gson.JsonParseException

class InvalidBackupException(message: String) : Exception(message)

object ShelfBackupSerializer {

    private val gson = GsonBuilder().setPrettyPrinting().create()

    fun toJson(books: List<Book>, exportedAt: Long = System.currentTimeMillis()): String =
        gson.toJson(
            ShelfBackup(
                version = BACKUP_VERSION,
                exportedAt = exportedAt,
                books = books.map { it.toBackupDto() }
            )
        )

    fun fromJson(json: String): List<Book> {
        val backup = try {
            gson.fromJson(json, ShelfBackup::class.java)
        } catch (e: JsonParseException) {
            throw InvalidBackupException("This file is not a Book Tracker backup")
        } ?: throw InvalidBackupException("The file is empty")

        if (backup.version != BACKUP_VERSION) {
            throw InvalidBackupException("Unsupported backup version: ${backup.version}")
        }
        val books = backup.books ?: throw InvalidBackupException("The file has no books list")
        return books.mapNotNull { it.toBookOrNull() }
    }
}