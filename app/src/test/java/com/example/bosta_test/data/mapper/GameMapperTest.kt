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
    fun `GameDto toUiModel should handle null image`() {
        // Given
        val gameDto = GameDto(
            id = 123,
            name = "Test Game",
            backgroundImage = null,
            rating = 4.5
        )

        // When
        val uiModel = gameDto.toUiModel()

        // Then
        assertEquals(null, uiModel.imageUrl)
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
    fun `GameDto toUiModel should format rating to one decimal place`() {
        // Given
        val gameDto = GameDto(
            id = 123,
            name = "Test Game",
            backgroundImage = "image.jpg",
            rating = 3.0
        )

        // When
        val uiModel = gameDto.toUiModel()

        // Then
        assertEquals("3.0", uiModel.rating)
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
    fun `GameDetailsResponse toUiModel should handle null description`() {
        // Given
        val gameDetails = GameDetailsResponse(
            id = 456,
            name = "Game",
            description = null,
            backgroundImage = "image.jpg",
            rating = 4.0,
            released = "2023-01-01"
        )

        // When
        val uiModel = gameDetails.toUiModel()

        // Then
        assertEquals("No description available", uiModel.description)
    }

    @Test
    fun `GameDetailsResponse toUiModel should handle null release date`() {
        // Given
        val gameDetails = GameDetailsResponse(
            id = 456,
            name = "Game",
            description = "Description",
            backgroundImage = "image.jpg",
            rating = 4.0,
            released = null
        )

        // When
        val uiModel = gameDetails.toUiModel()

        // Then
        assertEquals("Unknown", uiModel.releaseDate)
    }

    @Test
    fun `GameDetailsResponse toUiModel should handle null rating`() {
        // Given
        val gameDetails = GameDetailsResponse(
            id = 456,
            name = "Game",
            description = "Description",
            backgroundImage = "image.jpg",
            rating = null,
            released = "2023-01-01"
        )

        // When
        val uiModel = gameDetails.toUiModel()

        // Then
        assertEquals("N/A", uiModel.rating)
    }

    @Test
    fun `GameDetailsResponse toUiModel should strip HTML from description`() {
        // Given
        val gameDetails = GameDetailsResponse(
            id = 456,
            name = "Game",
            description = "<p>This is a <strong>great</strong> game with <em>amazing</em> graphics.</p>",
            backgroundImage = "image.jpg",
            rating = 4.5,
            released = "2023-01-01"
        )

        // When
        val uiModel = gameDetails.toUiModel()

        // Then
        assertEquals("This is a great game with amazing graphics.", uiModel.description)
    }

    @Test
    fun `GameDetailsResponse toUiModel should handle empty description after HTML stripping`() {
        // Given
        val gameDetails = GameDetailsResponse(
            id = 456,
            name = "Game",
            description = "<div></div><p></p>",
            backgroundImage = "image.jpg",
            rating = 4.5,
            released = "2023-01-01"
        )

        // When
        val uiModel = gameDetails.toUiModel()

        // Then
        assertEquals("", uiModel.description)
    }
}