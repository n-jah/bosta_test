package com.example.bosta_test.data.repository

import com.example.bosta_test.data.api.RawgApiService
import com.example.bosta_test.data.dto.GameDetailsResponse
import com.example.bosta_test.data.dto.GameDto
import com.example.bosta_test.data.dto.GamesResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class GamesRepositoryTest {

    private val mockApiService = mockk<RawgApiService>()
    private val apiKey = "test_api_key"
    private val repository = GamesRepositoryImpl(mockApiService, apiKey)

    @Test
    fun `getGames should return success when API call succeeds`() = runTest {
        // Given
        val mockResponse = GamesResponse(
            count = 2,
            next = "https://api.rawg.io/api/games?page=2",
            previous = null,
            results = listOf(
                GameDto(1, "Game 1", "image1.jpg", 4.5),
                GameDto(2, "Game 2", "image2.jpg", 4.0)
            )
        )

        coEvery {
            mockApiService.getGames(
                apiKey = apiKey,
                genre = "action",
                page = 1,
                pageSize = 20
            )
        } returns mockResponse

        // When
        val result = repository.getGames("action", 1)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(mockResponse, result.getOrNull())
        
        coVerify {
            mockApiService.getGames(
                apiKey = apiKey,
                genre = "action",
                page = 1,
                pageSize = 20
            )
        }
    }

    @Test
    fun `getGames should return failure when API throws IOException`() = runTest {
        // Given
        val exception = IOException("Network error")
        coEvery {
            mockApiService.getGames(
                apiKey = apiKey,
                genre = "action",
                page = 1,
                pageSize = 20
            )
        } throws exception

        // When
        val result = repository.getGames("action", 1)

        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }

    @Test
    fun `getGames should return failure when API throws HttpException`() = runTest {
        // Given
        val httpException = HttpException(
            Response.error<Any>(404, mockk(relaxed = true))
        )
        coEvery {
            mockApiService.getGames(
                apiKey = apiKey,
                genre = "action",
                page = 1,
                pageSize = 20
            )
        } throws httpException

        // When
        val result = repository.getGames("action", 1)

        // Then
        assertTrue(result.isFailure)
        assertEquals(httpException, result.exceptionOrNull())
    }

    @Test
    fun `getGames should include API key in request`() = runTest {
        // Given
        val mockResponse = GamesResponse(0, null, null, emptyList())
        coEvery {
            mockApiService.getGames(any(), any(), any(), any())
        } returns mockResponse

        // When
        repository.getGames("action", 1)

        // Then
        coVerify {
            mockApiService.getGames(
                apiKey = apiKey,
                genre = "action",
                page = 1,
                pageSize = 20
            )
        }
    }

    @Test
    fun `getGameDetails should return success when API call succeeds`() = runTest {
        // Given
        val gameId = 123
        val mockResponse = GameDetailsResponse(
            id = gameId,
            name = "Test Game",
            description = "A great game",
            backgroundImage = "image.jpg",
            rating = 4.5,
            released = "2023-01-01"
        )

        coEvery {
            mockApiService.getGameDetails(
                gameId = gameId,
                apiKey = apiKey
            )
        } returns mockResponse

        // When
        val result = repository.getGameDetails(gameId)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(mockResponse, result.getOrNull())
        
        coVerify {
            mockApiService.getGameDetails(
                gameId = gameId,
                apiKey = apiKey
            )
        }
    }

    @Test
    fun `getGameDetails should return failure when API throws exception`() = runTest {
        // Given
        val gameId = 123
        val exception = IOException("Network error")
        coEvery {
            mockApiService.getGameDetails(
                gameId = gameId,
                apiKey = apiKey
            )
        } throws exception

        // When
        val result = repository.getGameDetails(gameId)

        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }

    @Test
    fun `getGameDetails should include API key in request`() = runTest {
        // Given
        val gameId = 123
        val mockResponse = GameDetailsResponse(
            id = gameId,
            name = "Test Game",
            description = null,
            backgroundImage = null,
            rating = null,
            released = null
        )
        coEvery {
            mockApiService.getGameDetails(any(), any())
        } returns mockResponse

        // When
        repository.getGameDetails(gameId)

        // Then
        coVerify {
            mockApiService.getGameDetails(
                gameId = gameId,
                apiKey = apiKey
            )
        }
    }
}