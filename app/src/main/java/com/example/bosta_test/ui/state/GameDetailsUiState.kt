package com.example.bosta_test.ui.state

import com.example.bosta_test.ui.model.GameDetailsUiModel

sealed class GameDetailsUiState {
    object Loading : GameDetailsUiState()
    data class Success(val game: GameDetailsUiModel) : GameDetailsUiState()
    data class Error(val message: String) : GameDetailsUiState()
}