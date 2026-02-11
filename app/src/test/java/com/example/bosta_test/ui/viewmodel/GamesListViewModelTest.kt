package com.example.bosta_test.ui.viewmodel

import com.example.bosta_test.data.dto.GameDto
import com.example.bosta_test.data.dto.GamesResponse
import com.example.bosta_test.data.repository.GamesRepository
import com.example.bosta_test.ui.state.GamesListUiState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
    fun `initial state should be Loading`() = runTest {
        // Given
        coEvery { mockRepository.getGames(any(), any()) } returns Result.success(
            GamesResponse(
                count = 0,
                next = null,
                previous = null,
                results = emptyList()
            )
        )

        // When
        viewModel = GamesListViewModel(mockRepository)

        // Then
        val initialState = viewModel.uiState.first()
        assertTrue(initialState is GamesListUiState.Loading)
    }

    @Test
    fun `loadGames should emit Success state when repository returns games`() = runTest {
        // Given
        val mockGames = listOf(
            GameDto(
                id = 1,
                name = "Test Game 1",
                backgroundImage = "https://example.com/image1.jpg",
                rating = 4.5
            ),
            GameDto(
                id = 2,
                name = "Test Game 2",
                backgroundImage = "https://example.com/image2.jpg",
                rating = 3.8
            )
        )
        val mockResponse = GamesResponse(
            count = 2,
            next = "https://api.rawg.io/api/games?page=2",
            previous = null,
            results = mockGames
        )

        coEvery { mockRepository.getGames("action", 1) } returns Result.success(mockResponse)

        // When
        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is GamesListUiState.Success)
        val successState = state as GamesListUiState.Success
        assertEquals(2, successState.games.size)
        assertEquals("Test Game 1", successState.games[0].name)
        assertEquals("4.5", successState.games[0].rating)
        assertTrue(successState.hasMorePages)
    }

    @Test
    fun `loadGames should emit Empty state when repository returns empty list`() = runTest {
        // Given
        val mockResponse = GamesResponse(
            count = 0,
            next = null,
            previous = null,
            results = emptyList()
        )

        coEvery { mockRepository.getGames("action", 1) } returns Result.success(mockResponse)

        // When
        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is GamesListUiState.Empty)
    }

    @Test
    fun `loadGames should emit Error state when repository returns failure`() = runTest {
        // Given
        val errorMessage = "Network error"
        coEvery { mockRepository.getGames("action", 1) } returns Result.failure(
            Exception(errorMessage)
        )

        // When
        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is GamesListUiState.Error)
        val errorState = state as GamesListUiState.Error
        assertEquals(errorMessage, errorState.message)
    }

    @Test
    fun `onSearchQueryChanged should filter games case-insensitively`() = runTest {
        // Given
        val mockGames = listOf(
            GameDto(1, "Grand Theft Auto", "image1.jpg", 4.5),
            GameDto(2, "Call of Duty", "image2.jpg", 4.0),
            GameDto(3, "Minecraft", "image3.jpg", 4.8)
        )
        val mockResponse = GamesResponse(3, null, null, mockGames)

        coEvery { mockRepository.getGames("action", 1) } returns Result.success(mockResponse)

        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onSearchQueryChanged("grand")

        // Then
        val state = viewModel.uiState.value as GamesListUiState.Success
        assertEquals(1, state.games.size)
        assertEquals("Grand Theft Auto", state.games[0].name)
        assertEquals("grand", state.searchQuery)
    }

    @Test
    fun `onSearchQueryChanged with empty query should show all games`() = runTest {
        // Given
        val mockGames = listOf(
            GameDto(1, "Game 1", "image1.jpg", 4.5),
            GameDto(2, "Game 2", "image2.jpg", 4.0)
        )
        val mockResponse = GamesResponse(2, null, null, mockGames)

        coEvery { mockRepository.getGames("action", 1) } returns Result.success(mockResponse)

        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Apply search first
        viewModel.onSearchQueryChanged("Game 1")
        
        // When - clear search
        viewModel.onSearchQueryChanged("")

        // Then
        val state = viewModel.uiState.value as GamesListUiState.Success
        assertEquals(2, state.games.size)
        assertEquals("", state.searchQuery)
    }

    @Test
    fun `onSearchQueryChanged with no matches should emit Empty state`() = runTest {
        // Given
        val mockGames = listOf(
            GameDto(1, "Game 1", "image1.jpg", 4.5),
            GameDto(2, "Game 2", "image2.jpg", 4.0)
        )
        val mockResponse = GamesResponse(2, null, null, mockGames)

        coEvery { mockRepository.getGames("action", 1) } returns Result.success(mockResponse)

        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onSearchQueryChanged("NonExistentGame")

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is GamesListUiState.Empty)
    }

    @Test
    fun `retry should reload games after error`() = runTest {
        // Given
        coEvery { mockRepository.getGames("action", 1) } returns Result.failure(
            Exception("Network error")
        ) andThen Result.success(
            GamesResponse(
                count = 1,
                next = null,
                previous = null,
                results = listOf(GameDto(1, "Test Game", "image.jpg", 4.5))
            )
        )

        viewModel = GamesListViewModel(mockRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        // Verify error state
        assertTrue(viewModel.uiState.value is GamesListUiState.Error)

        // When
        viewModel.retry()
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state is GamesListUiState.Success)
        assertEquals(1, (state as GamesListUiState.Success).games.size)
    }
}