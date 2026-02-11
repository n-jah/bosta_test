package com.example.bosta_test.ui.viewmodel

import com.example.bosta_test.data.dto.GameDto
import com.example.bosta_test.data.dto.GamesResponse
import com.example.bosta_test.data.repository.GamesRepository
import com.example.bosta_test.ui.state.GamesListUiState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GamesListViewModelTest {

    private lateinit var viewModel: GamesListViewModel
    private val mockRepository = mockk<GamesRepository>()
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadGames should emit Success state when repository returns games`() = runTest {
        // Given
        val mockGames = listOf(
            GameDto(1, "Test Game", "image.jpg", 4.5)
        )
        val mockResponse = GamesResponse(1, null, null, mockGames)
        coEvery { mockRepository.getGames("action", 1) } returns Result.success(mockResponse)

        // When
        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is GamesListUiState.Success)
        val successState = state as GamesListUiState.Success
        assertEquals(1, successState.games.size)
        assertEquals("Test Game", successState.games[0].name)
    }

    @Test
    fun `loadGames should emit Error state when repository returns failure`() = runTest {
        // Given
        coEvery { mockRepository.getGames("action", 1) } returns Result.failure(
            Exception("Network error")
        )

        // When
        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is GamesListUiState.Error)
        val errorState = state as GamesListUiState.Error
        assertEquals("Network error", errorState.message)
    }

    @Test
    fun `onSearchQueryChanged should filter games case-insensitively`() = runTest {
        // Given
        val mockGames = listOf(
            GameDto(1, "Grand Theft Auto", "image1.jpg", 4.5),
            GameDto(2, "Call of Duty", "image2.jpg", 4.0)
        )
        val mockResponse = GamesResponse(2, null, null, mockGames)
        coEvery { mockRepository.getGames("action", 1) } returns Result.success(mockResponse)

        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onSearchQueryChanged("grand")

        // Then
        val state = viewModel.uiState.value as GamesListUiState.Success
        assertEquals(1, state.games.size)
        assertEquals("Grand Theft Auto", state.games[0].name)
    }
}