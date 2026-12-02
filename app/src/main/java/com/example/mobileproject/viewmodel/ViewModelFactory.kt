package com.example.mobileproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mobileproject.AppContainer

class ViewModelFactory(
    private val container: AppContainer,
    private val bookId: String? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(ShelfViewModel::class.java) ->
            ShelfViewModel(container.bookRepository)
        modelClass.isAssignableFrom(SearchViewModel::class.java) ->
            SearchViewModel(container.searchRepository, container.bookRepository)
        modelClass.isAssignableFrom(BookDetailViewModel::class.java) ->
            BookDetailViewModel(container.bookRepository, requireNotNull(bookId))
        modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
            SettingsViewModel(container.settingsRepository)
        modelClass.isAssignableFrom(StatsViewModel::class.java) ->
            StatsViewModel(container.bookRepository)
        modelClass.isAssignableFrom(AddBookViewModel::class.java) ->
            AddBookViewModel(container.bookRepository)
        modelClass.isAssignableFrom(BackupViewModel::class.java) ->
            BackupViewModel(container.backupRepository)
        else -> throw IllegalArgumentException("Unknown ViewModel: $modelClass")
    } as T
}