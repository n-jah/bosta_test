package com.example.bosta_test.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bosta_test.data.repository.GamesRepository
import com.example.bosta_test.data.mapper.toUiModel
import com.example.bosta_test.ui.state.GamesListUiState
import com.example.bosta_test.ui.model.GameUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GamesListViewModel @Inject constructor(
    private val repository: GamesRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<GamesListUiState>(GamesListUiState.Loading)
    val uiState: StateFlow<GamesListUiState> = _uiState.asStateFlow()
    
    private var currentPage = 1
    private var allGames = listOf<GameUiModel>()
    private var filteredGames = listOf<GameUiModel>()
    private var currentSearchQuery = ""
    
    init {
        loadGames()
    }
    
    fun loadGames() {
        viewModelScope.launch {
            _uiState.value = GamesListUiState.Loading
            
            repository.getGames(genre = "action", page = 1)
                .onSuccess { response ->
                    if (response.results.isEmpty()) {
                        _uiState.value = GamesListUiState.Empty
                    } else {
                        allGames = response.results.map { it.toUiModel() }
                        filteredGames = allGames
                        currentPage = 1
                        _uiState.value = GamesListUiState.Success(
                            games = filteredGames,
                            hasMorePages = response.next != null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.value = GamesListUiState.Error(
                        message = error.message ?: "Unknown error occurred"
                    )
                }
        }
    }
    
    fun loadNextPage() {
        val currentState = _uiState.value as? GamesListUiState.Success ?: return
        if (!currentState.hasMorePages || currentState.isLoadingMore) return
        
        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoadingMore = true)
            
            repository.getGames(genre = "action", page = currentPage + 1)
                .onSuccess { response ->
                    currentPage++
                    val newGames = response.results.map { it.toUiModel() }
                    allGames = allGames + newGames
                    
                    // Apply current search filter to new games
                    filteredGames = if (currentSearchQuery.isEmpty()) {
                        allGames
                    } else {
                        allGames.filter { 
                            it.name.contains(currentSearchQuery, ignoreCase = true) 
                        }
                    }
                    
                    _uiState.value = currentState.copy(
                        games = filteredGames,
                        isLoadingMore = false,
                        hasMorePages = response.next != null
                    )
                }
                .onFailure { error ->
                    // Preserve existing games, just update loading state
                    _uiState.value = currentState.copy(isLoadingMore = false)
                }
        }
    }
    
    fun onSearchQueryChanged(query: String) {
        currentSearchQuery = query.trim()
        
        filteredGames = if (currentSearchQuery.isEmpty()) {
            allGames
        } else {
            allGames.filter { game ->
                game.name.contains(currentSearchQuery, ignoreCase = true)
            }
        }
        
        val currentState = _uiState.value
        if (currentState is GamesListUiState.Success) {
            _uiState.value = if (filteredGames.isEmpty() && currentSearchQuery.isNotEmpty()) {
                GamesListUiState.Empty
            } else {
                currentState.copy(
                    games = filteredGames,
                    searchQuery = currentSearchQuery
                )
            }
        }
    }
    
    fun retry() {
        loadGames()
    }
}