package com.example.bosta_test.di

import com.example.bosta_test.BuildConfig
import com.example.bosta_test.data.api.RawgApiService
import com.example.bosta_test.data.repository.GamesRepository
import com.example.bosta_test.data.repository.GamesRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    @Provides
    @Singleton
    @ApiKey
    fun provideApiKey(): String {
        // Temporary: hardcode for testing
        val apiKey = "9d4ebf5807394cf99479dfe94bfd81dd"
        println("DEBUG: API Key = '$apiKey'")
        return apiKey
    }
    
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
            )
            .build()
    }
    
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.rawg.io/api/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    @Provides
    @Singleton
    fun provideRawgApiService(retrofit: Retrofit): RawgApiService {
        return retrofit.create(RawgApiService::class.java)
    }
    
    @Provides
    @Singleton
    fun provideGamesRepository(
        apiService: RawgApiService,
        @ApiKey apiKey: String
    ): GamesRepository {
        return GamesRepositoryImpl(apiService, apiKey)
    }
}