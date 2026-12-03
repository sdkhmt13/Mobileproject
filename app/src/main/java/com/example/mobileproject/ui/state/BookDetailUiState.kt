package com.example.mobileproject.ui.state

import com.example.mobileproject.data.Book

sealed interface BookDetailUiState {
    data object Loading : BookDetailUiState
    data class Found(val book: Book) : BookDetailUiState
    data object NotFound : BookDetailUiState
}