package com.example.bosta_test.data.repository

import com.example.bosta_test.data.api.RawgApiService
import com.example.bosta_test.data.dto.GameDto
import com.example.bosta_test.data.dto.GamesResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import java.io.IOException

class GamesRepositoryTest {

    private val mockApiService = mockk<RawgApiService>()
    private val apiKey = "test_api_key"
    private val repository = GamesRepositoryImpl(mockApiService, apiKey)

    @Test
    fun `getGames should return success when API call succeeds`() = runTest {
        // Given
        val mockResponse = GamesResponse(
            count = 1,
            next = null,
            previous = null,
            results = listOf(GameDto(1, "Test Game", "image.jpg", 4.5))
        )

        coEvery {
            mockApiService.getGames(apiKey, "action", 1, 20)
        } returns mockResponse

        // When
        val result = repository.getGames("action", 1)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(mockResponse, result.getOrNull())
        
        coVerify {
            mockApiService.getGames(apiKey, "action", 1, 20)
        }
    }

    @Test
    fun `getGames should return failure when API throws exception`() = runTest {
        // Given
        val exception = IOException("Network error")
        coEvery {
            mockApiService.getGames(apiKey, "action", 1, 20)
        } throws exception

        // When
        val result = repository.getGames("action", 1)

        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
}