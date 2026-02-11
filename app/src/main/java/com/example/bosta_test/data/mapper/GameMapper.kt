package com.example.bosta_test.data.mapper

import com.example.bosta_test.data.dto.GameDto
import com.example.bosta_test.data.dto.GameDetailsResponse
import com.example.bosta_test.ui.model.GameUiModel
import com.example.bosta_test.ui.model.GameDetailsUiModel
import com.example.bosta_test.util.stripHtml

/**
 * Maps GameDto to GameUiModel for UI display
 */
fun GameDto.toUiModel(): GameUiModel = GameUiModel(
    id = id,
    name = name,
    imageUrl = backgroundImage,
    rating = rating?.let { "%.1f".format(it) } ?: "N/A"
)

/**
 * Maps GameDetailsResponse to GameDetailsUiModel for UI display
 */
fun GameDetailsResponse.toUiModel(): GameDetailsUiModel = GameDetailsUiModel(
    id = id,
    name = name,
    imageUrl = backgroundImage,
    rating = rating?.let { "%.1f".format(it) } ?: "N/A",
    releaseDate = released ?: "Unknown",
    description = description?.stripHtml() ?: "No description available"
)