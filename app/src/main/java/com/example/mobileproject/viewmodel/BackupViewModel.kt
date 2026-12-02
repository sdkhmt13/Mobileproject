package com.example.mobileproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileproject.data.backup.ShelfBackupRepository
import com.example.mobileproject.ui.state.BackupUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BackupViewModel(
    private val backupRepository: ShelfBackupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    fun exportShelf(location: String) {
        if (_uiState.value is BackupUiState.Working) return
        viewModelScope.launch {
            _uiState.value = BackupUiState.Working
            _uiState.value = try {
                val count = backupRepository.export(location)
                BackupUiState.Done("Exported $count books")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                BackupUiState.Error(e.message ?: "Export failed")
            }
        }
    }

    fun importShelf(location: String) {
        if (_uiState.value is BackupUiState.Working) return
        viewModelScope.launch {
            _uiState.value = BackupUiState.Working
            _uiState.value = try {
                val result = backupRepository.import(location)
                BackupUiState.Done(
                    "Imported ${result.added} books, ${result.skipped} already on shelf"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                BackupUiState.Error(e.message ?: "Import failed")
            }
        }
    }

    fun consumeResult() {
        if (_uiState.value !is BackupUiState.Working) {
            _uiState.value = BackupUiState.Idle
        }
    }
}
