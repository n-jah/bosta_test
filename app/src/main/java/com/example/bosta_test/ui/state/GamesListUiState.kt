package com.example.bosta_test.ui.state

import com.example.bosta_test.ui.model.GameUiModel

sealed class GamesListUiState {
    object Loading : GamesListUiState()
    
    data class Success(
        val games: List<GameUiModel>,
        val isLoadingMore: Boolean = false,
        val hasMorePages: Boolean = true,
        val searchQuery: String = ""
    ) : GamesListUiState()
    
    data class Error(val message: String) : GamesListUiState()
    
    object Empty : GamesListUiState()
}