package com.example.mobileproject.data.backup

import androidx.annotation.Keep
import com.example.mobileproject.data.Book
import com.example.mobileproject.data.ReadingStatus

const val BACKUP_VERSION = 1

@Keep
data class ShelfBackup(
    val version: Int?,
    val exportedAt: Long?,
    val books: List<BookBackupDto>?
)

@Keep
data class BookBackupDto(
    val id: String?,
    val title: String?,
    val author: String?,
    val description: String?,
    val status: String?,
    val coverUrl: String?,
    val year: Int?
)

fun Book.toBackupDto(): BookBackupDto = BookBackupDto(
    id = id,
    title = title,
    author = author,
    description = description,
    status = status.name,
    coverUrl = coverUrl,
    year = year
)

fun BookBackupDto.toBookOrNull(): Book? {
    val bookId = id?.takeIf { it.isNotBlank() } ?: return null
    val bookTitle = title?.takeIf { it.isNotBlank() } ?: return null
    return Book(
        id = bookId,
        title = bookTitle,
        author = author?.takeIf { it.isNotBlank() } ?: "Unknown author",
        description = description.orEmpty(),
        status = ReadingStatus.entries.find { it.name == status } ?: ReadingStatus.WANT,
        coverUrl = coverUrl,
        year = year
    )
}