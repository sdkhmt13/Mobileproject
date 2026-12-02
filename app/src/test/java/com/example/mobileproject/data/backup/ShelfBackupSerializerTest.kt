package com.example.mobileproject.data.backup

import com.example.mobileproject.data.Book
import com.example.mobileproject.data.ReadingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ShelfBackupSerializerTest {

    private val dune = Book(
        id = "OL1W",
        title = "Dune",
        author = "Frank Herbert",
        status = ReadingStatus.READING,
        coverUrl = "https://covers.openlibrary.org/b/id/1-M.jpg",
        year = 1965
    )
    private val hobbit = Book("OL2W", "The Hobbit", "J.R.R. Tolkien", status = ReadingStatus.DONE)

    @Test
    fun toJsonAndBack_keepsAllBooks() {
        val json = ShelfBackupSerializer.toJson(listOf(dune, hobbit), exportedAt = 123L)
        assertEquals(listOf(dune, hobbit), ShelfBackupSerializer.fromJson(json))
    }

    @Test
    fun toJson_writesVersionAndStatusName() {
        val json = ShelfBackupSerializer.toJson(listOf(dune), exportedAt = 123L)
        assertTrue(json.contains("\"version\": 1"))
        assertTrue(json.contains("\"status\": \"READING\""))
    }

    @Test
    fun emptyShelf_roundTrips() {
        val json = ShelfBackupSerializer.toJson(emptyList())
        assertEquals(emptyList<Book>(), ShelfBackupSerializer.fromJson(json))
    }

    @Test
    fun fromJson_brokenJson_throws() {
        assertThrows(InvalidBackupException::class.java) {
            ShelfBackupSerializer.fromJson("{ this is not json")
        }
    }

    @Test
    fun fromJson_emptyFile_throws() {
        assertThrows(InvalidBackupException::class.java) {
            ShelfBackupSerializer.fromJson("")
        }
    }

    @Test
    fun fromJson_otherVersion_throws() {
        assertThrows(InvalidBackupException::class.java) {
            ShelfBackupSerializer.fromJson("""{"version": 99, "books": []}""")
        }
    }

    @Test
    fun fromJson_skipsBooksWithoutIdOrTitle_andFixesUnknownStatus() {
        val json = """
            {"version": 1, "books": [
              {"id": "OL1W", "title": "Dune", "author": "Frank Herbert", "status": "SOMETHING"},
              {"id": "", "title": "No id"},
              {"id": "OL3W"}
            ]}
        """.trimIndent()

        val books = ShelfBackupSerializer.fromJson(json)

        assertEquals(1, books.size)
        assertEquals("Dune", books[0].title)
        assertEquals(ReadingStatus.WANT, books[0].status)
    }
}