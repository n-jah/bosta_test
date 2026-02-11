package com.example.bosta_test.data.mapper

import com.example.bosta_test.data.dto.GameDto
import com.example.bosta_test.data.dto.GameDetailsResponse
import org.junit.Test
import org.junit.Assert.assertEquals

class GameMapperTest {

    @Test
    fun `GameDto toUiModel should map all fields correctly`() {
        // Given
        val gameDto = GameDto(
            id = 123,
            name = "Test Game",
            backgroundImage = "https://example.com/image.jpg",
            rating = 4.567
        )

        // When
        val uiModel = gameDto.toUiModel()

        // Then
        assertEquals(123, uiModel.id)
        assertEquals("Test Game", uiModel.name)
        assertEquals("https://example.com/image.jpg", uiModel.imageUrl)
        assertEquals("4.6", uiModel.rating)
    }

    @Test
    fun `GameDto toUiModel should handle null rating`() {
        // Given
        val gameDto = GameDto(
            id = 123,
            name = "Test Game",
            backgroundImage = "image.jpg",
            rating = null
        )

        // When
        val uiModel = gameDto.toUiModel()

        // Then
        assertEquals("N/A", uiModel.rating)
    }

    @Test
    fun `GameDetailsResponse toUiModel should map all fields correctly`() {
        // Given
        val gameDetails = GameDetailsResponse(
            id = 456,
            name = "Detailed Game",
            description = "A great game with <b>bold</b> text",
            backgroundImage = "https://example.com/detail.jpg",
            rating = 4.8,
            released = "2023-05-15"
        )

        // When
        val uiModel = gameDetails.toUiModel()

        // Then
        assertEquals(456, uiModel.id)
        assertEquals("Detailed Game", uiModel.name)
        assertEquals("https://example.com/detail.jpg", uiModel.imageUrl)
        assertEquals("4.8", uiModel.rating)
        assertEquals("2023-05-15", uiModel.releaseDate)
        assertEquals("A great game with bold text", uiModel.description)
    }

    @Test
    fun `GameDetailsResponse toUiModel should handle null values`() {
        // Given
        val gameDetails = GameDetailsResponse(
            id = 456,
            name = "Game",
            description = null,
            backgroundImage = null,
            rating = null,
            released = null
        )

        // When
        val uiModel = gameDetails.toUiModel()

        // Then
        assertEquals("N/A", uiModel.rating)
        assertEquals("Unknown", uiModel.releaseDate)
        assertEquals("No description available", uiModel.description)
    }
}