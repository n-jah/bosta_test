package com.example.bosta_test.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bosta_test.data.repository.GamesRepository
import com.example.bosta_test.data.mapper.toUiModel
import com.example.bosta_test.ui.state.GameDetailsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameDetailsViewModel @Inject constructor(
    private val repository: GamesRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<GameDetailsUiState>(GameDetailsUiState.Loading)
    val uiState: StateFlow<GameDetailsUiState> = _uiState.asStateFlow()
    
    private val gameId: Int = savedStateHandle.get<String>("gameId")?.toIntOrNull() ?: 0
    
    init {
        if (gameId != 0) {
            loadGameDetails()
        } else {
            _uiState.value = GameDetailsUiState.Error("Invalid game ID")
        }
    }
    
    fun loadGameDetails() {
        viewModelScope.launch {
            _uiState.value = GameDetailsUiState.Loading
            
            repository.getGameDetails(gameId)
                .onSuccess { response ->
                    _uiState.value = GameDetailsUiState.Success(
                        game = response.toUiModel()
                    )
                }
                .onFailure { error ->
                    _uiState.value = GameDetailsUiState.Error(
                        message = error.message ?: "Failed to load game details"
                    )
                }
        }
    }
    
    fun retry() {
        loadGameDetails()
    }
}