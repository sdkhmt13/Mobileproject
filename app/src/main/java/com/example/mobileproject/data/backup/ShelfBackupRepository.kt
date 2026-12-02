package com.example.mobileproject.data.backup


data class ImportResult(val added: Int, val skipped: Int)

interface ShelfBackupRepository {

    suspend fun export(location: String): Int

    suspend fun import(location: String): ImportResult
}