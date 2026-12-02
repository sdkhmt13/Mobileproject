package com.example.mobileproject.viewmodel

import com.example.mobileproject.data.backup.ImportResult
import com.example.mobileproject.data.backup.ShelfBackupRepository
import com.example.mobileproject.ui.state.BackupUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

private class FakeBackupRepository : ShelfBackupRepository {
    var exportedCount: Int = 0
    var importResult: ImportResult = ImportResult(0, 0)
    var error: Throwable? = null
    var latencyMs: Long = 0
    var exportCalls: Int = 0
    var importCalls: Int = 0

    override suspend fun export(location: String): Int {
        exportCalls++
        if (latencyMs > 0) delay(latencyMs)
        error?.let { throw it }
        return exportedCount
    }

    override suspend fun import(location: String): ImportResult {
        importCalls++
        if (latencyMs > 0) delay(latencyMs)
        error?.let { throw it }
        return importResult
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BackupViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeBackupRepository
    private lateinit var viewModel: BackupViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeBackupRepository()
        viewModel = BackupViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_isIdle() {
        assertEquals(BackupUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun export_success_showsDoneWithCount() = runTest {
        repository.exportedCount = 3

        viewModel.exportShelf("content://backup")
        advanceUntilIdle()

        assertEquals(BackupUiState.Done("Exported 3 books"), viewModel.uiState.value)
    }

    @Test
    fun export_failure_showsError() = runTest {
        repository.error = IOException("disk full")

        viewModel.exportShelf("content://backup")
        advanceUntilIdle()

        assertEquals(BackupUiState.Error("disk full"), viewModel.uiState.value)
    }

    @Test
    fun export_failureWithoutMessage_showsDefaultError() = runTest {
        repository.error = IOException()

        viewModel.exportShelf("content://backup")
        advanceUntilIdle()

        assertEquals(BackupUiState.Error("Export failed"), viewModel.uiState.value)
    }

    @Test
    fun import_success_showsAddedAndSkipped() = runTest {
        repository.importResult = ImportResult(added = 2, skipped = 3)

        viewModel.importShelf("content://backup")
        advanceUntilIdle()

        assertEquals(
            BackupUiState.Done("Imported 2 books, 3 already on shelf"),
            viewModel.uiState.value
        )
    }

    @Test
    fun import_badFile_showsError_andDoesNotCrash() = runTest {
        repository.error = IllegalArgumentException("Not a valid backup file")

        viewModel.importShelf("content://backup")
        advanceUntilIdle()

        assertEquals(BackupUiState.Error("Not a valid backup file"), viewModel.uiState.value)
    }

    @Test
    fun whileRunning_stateIsWorking() = runTest {
        repository.latencyMs = 1_000

        viewModel.exportShelf("content://backup")
        runCurrent()
        assertEquals(BackupUiState.Working, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(BackupUiState.Done("Exported 0 books"), viewModel.uiState.value)
    }

    @Test
    fun secondCallWhileWorking_isIgnored() = runTest {
        repository.latencyMs = 1_000

        viewModel.exportShelf("content://one")
        runCurrent()
        viewModel.exportShelf("content://two")
        viewModel.importShelf("content://three")
        advanceUntilIdle()

        assertEquals(1, repository.exportCalls)
        assertEquals(0, repository.importCalls)
    }

    @Test
    fun consumeResult_returnsToIdle() = runTest {
        viewModel.exportShelf("content://backup")
        advanceUntilIdle()

        viewModel.consumeResult()

        assertEquals(BackupUiState.Idle, viewModel.uiState.value)
    }
}
