package com.example.bosta_test.ui.model

data class GameDetailsUiModel(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val rating: String,
    val releaseDate: String,
    val description: String
)