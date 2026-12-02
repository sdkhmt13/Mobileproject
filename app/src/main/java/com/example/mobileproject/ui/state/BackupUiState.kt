package com.example.mobileproject.ui.state

sealed interface BackupUiState {
    object Idle : BackupUiState
    object Working : BackupUiState
    data class Done(val message: String) : BackupUiState
    data class Error(val message: String) : BackupUiState
}
