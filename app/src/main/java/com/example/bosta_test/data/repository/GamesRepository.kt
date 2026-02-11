package com.example.bosta_test.data.repository

import com.example.bosta_test.data.api.RawgApiService
import com.example.bosta_test.data.dto.GamesResponse
import com.example.bosta_test.data.dto.GameDetailsResponse
import javax.inject.Inject
import javax.inject.Singleton

interface GamesRepository {
    suspend fun getGames(genre: String?, page: Int): Result<GamesResponse>
    suspend fun getGameDetails(gameId: Int): Result<GameDetailsResponse>
}

@Singleton
class GamesRepositoryImpl @Inject constructor(
    private val apiService: RawgApiService,
    private val apiKey: String
) : GamesRepository {
    
    override suspend fun getGames(genre: String?, page: Int): Result<GamesResponse> {
        return try {
            println("DEBUG: Making API call with key: '$apiKey'")
            val response = apiService.getGames(
                apiKey = apiKey,
                genre = genre,
                page = page,
                pageSize = 20
            )
            println("DEBUG: API call successful")
            Result.success(response)
        } catch (e: Exception) {
            println("DEBUG: API call failed: ${e.message}")
            Result.failure(e)
        }
    }
    
    override suspend fun getGameDetails(gameId: Int): Result<GameDetailsResponse> {
        return try {
            val response = apiService.getGameDetails(
                gameId = gameId,
                apiKey = apiKey
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}