# Design Document

## Overview

The Bosta Games Browser is an Android application built with Jetpack Compose that demonstrates clean architecture principles and modern Android development practices. The application follows MVVM architecture with clear separation between UI, domain, and data layers. It uses Kotlin Coroutines and Flow for reactive state management, Retrofit for networking, and Hilt for dependency injection.

The design prioritizes:
- **Predictable state management** with immutable UI states
- **Robust error handling** at every layer
- **Efficient pagination** with proper loading states
- **Client-side search** without additional network calls
- **Testability** through dependency injection and clear interfaces

## Architecture

### Layer Structure

The application follows a three-layer architecture:

```
┌─────────────────────────────────────┐
│     Presentation Layer (UI)         │
│  - Composables                      │
│  - ViewModels                       │
│  - UI State Models                  │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│       Domain Layer (Optional)       │
│  - Use Cases (if needed)            │
│  - Domain Models                    │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│         Data Layer                  │
│  - Repository                       │
│  - API Service                      │
│  - DTOs / Response Models           │
└─────────────────────────────────────┘
```

### Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM
- **Async**: Kotlin Coroutines + StateFlow
- **Networking**: Retrofit 2 + OkHttp
- **JSON Parsing**: Kotlinx Serialization or Moshi
- **Dependency Injection**: Hilt
- **Navigation**: Compose Navigation
- **Image Loading**: Coil for Compose
- **Minimum SDK**: 24 (Android 7.0)

### Key Architectural Decisions

1. **MVVM over MVI**: MVVM provides simpler state management for this use case. Each screen has a ViewModel that exposes a single StateFlow<UiState>.

2. **Repository Pattern**: A single GamesRepository handles all data operations, providing a clean API to ViewModels.

3. **No Domain Layer Initially**: Given the simplicity of the requirements, use cases would add unnecessary complexity. The repository can be called directly from ViewModels. This can be refactored later if business logic grows.

4. **StateFlow for UI State**: Each screen's state is represented as a sealed class hierarchy, ensuring type-safe state handling.

5. **Coil for Images**: Coil is Compose-native and handles caching automatically.

## Components and Interfaces

### Presentation Layer

#### GamesListScreen
- Composable function that displays the games list
- Observes `GamesListViewModel.uiState`
- Handles user interactions (scroll, search, retry)
- Displays loading, error, and empty states

#### GamesListViewModel
```kotlin
class GamesListViewModel @Inject constructor(
    private val repository: GamesRepository
) : ViewModel() {
    
    val uiState: StateFlow<GamesListUiState>
    
    fun loadGames()
    fun loadNextPage()
    fun onSearchQueryChanged(query: String)
    fun retry()
}
```

#### GamesListUiState
```kotlin
sealed class GamesListUiState {
    object Loading : GamesListUiState()
    data class Success(
        val games: List<GameUiModel>,
        val isLoadingMore: Boolean = false,
        val hasMorePages: Boolean = true,
        val searchQuery: String = ""
    ) : GamesListUiState()
    data class Error(val message: String) : GamesListUiState()
    object Empty : GamesListUiState()
}
```

#### GameDetailsScreen
- Composable function that displays game details
- Observes `GameDetailsViewModel.uiState`
- Handles loading and error states

#### GameDetailsViewModel
```kotlin
class GameDetailsViewModel @Inject constructor(
    private val repository: GamesRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    val uiState: StateFlow<GameDetailsUiState>
    
    fun loadGameDetails(gameId: Int)
    fun retry()
}
```

#### GameDetailsUiState
```kotlin
sealed class GameDetailsUiState {
    object Loading : GameDetailsUiState()
    data class Success(val game: GameDetailsUiModel) : GameDetailsUiState()
    data class Error(val message: String) : GameDetailsUiState()
}
```

### Data Layer

#### GamesRepository
```kotlin
interface GamesRepository {
    suspend fun getGames(genre: String, page: Int): Result<GamesResponse>
    suspend fun getGameDetails(gameId: Int): Result<GameDetails>
}

class GamesRepositoryImpl @Inject constructor(
    private val apiService: RawgApiService
) : GamesRepository {
    // Implementation
}
```

#### RawgApiService
```kotlin
interface RawgApiService {
    @GET("games")
    suspend fun getGames(
        @Query("key") apiKey: String,
        @Query("genres") genre: String,
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int
    ): GamesResponse
    
    @GET("games/{id}")
    suspend fun getGameDetails(
        @Path("id") gameId: Int,
        @Query("key") apiKey: String
    ): GameDetailsResponse
}
```

### Navigation

```kotlin
sealed class Screen(val route: String) {
    object GamesList : Screen("games_list")
    object GameDetails : Screen("game_details/{gameId}") {
        fun createRoute(gameId: Int) = "game_details/$gameId"
    }
}
```

## Data Models

### API Response Models (DTOs)

```kotlin
@Serializable
data class GamesResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<GameDto>
)

@Serializable
data class GameDto(
    val id: Int,
    val name: String,
    val background_image: String?,
    val rating: Double?
)

@Serializable
data class GameDetailsResponse(
    val id: Int,
    val name: String,
    val description: String?,
    val background_image: String?,
    val rating: Double?,
    val released: String?
)
```

### UI Models

```kotlin
data class GameUiModel(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val rating: String
)

data class GameDetailsUiModel(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val rating: String,
    val releaseDate: String,
    val description: String
)
```

### Mapping Functions

```kotlin
fun GameDto.toUiModel(): GameUiModel = GameUiModel(
    id = id,
    name = name,
    imageUrl = background_image,
    rating = rating?.let { "%.1f".format(it) } ?: "N/A"
)

fun GameDetailsResponse.toUiModel(): GameDetailsUiModel = GameDetailsUiModel(
    id = id,
    name = name,
    imageUrl = background_image,
    rating = rating?.let { "%.1f".format(it) } ?: "N/A",
    releaseDate = released ?: "Unknown",
    description = description?.stripHtml() ?: "No description available"
)
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*


### Property 1: Game UI models contain all required display fields
*For any* game returned from the API, the mapped UI model should contain non-null values for id, name, and a rating string (either formatted number or "N/A").
**Validates: Requirements 2.1**

### Property 2: Pagination appends without replacement
*For any* successful pagination operation, the new games list size should equal the previous list size plus the number of new games loaded.
**Validates: Requirements 3.5**

### Property 3: Pagination respects API boundaries
*For any* games response where the `next` field is null, the UI state should set `hasMorePages` to false, preventing further pagination attempts.
**Validates: Requirements 3.4**

### Property 4: Pagination loading state is reflected
*For any* pagination operation in progress, the UI state should have `isLoadingMore` set to true, and when complete, it should be false.
**Validates: Requirements 3.2, 5.2**

### Property 5: Search filters case-insensitively by name
*For any* search query and list of games, all filtered results should contain the search query as a case-insensitive substring of the game name.
**Validates: Requirements 4.1, 4.5**

### Property 6: Search clear restores full list
*For any* games list, applying a search filter and then clearing it (empty string) should result in the original full list being displayed.
**Validates: Requirements 4.3**

### Property 7: Pagination errors preserve existing data
*For any* pagination error, the games list in the UI state should remain unchanged from before the pagination attempt.
**Validates: Requirements 6.4**

### Property 8: Network errors produce error state with message
*For any* failed network request, the resulting UI state should be an Error state containing a non-empty error message.
**Validates: Requirements 6.1**

### Property 9: Retry from error resets to loading
*For any* error state, invoking the retry action should transition the UI state to Loading.
**Validates: Requirements 6.3**

### Property 10: Game details UI model contains all required fields
*For any* game details response, the mapped UI model should contain non-null values for id, name, rating, releaseDate, and description (with placeholder if original is null).
**Validates: Requirements 8.2**

### Property 11: HTML stripping removes all tags
*For any* string containing HTML tags, the stripHtml function should return a string with no angle brackets or HTML entities.
**Validates: Requirements 8.3**

### Property 12: API requests include authentication
*For any* API request made through the repository, the request should include the API key as a query parameter.
**Validates: Requirements 11.2**

## Error Handling

### Error Types

1. **Network Errors**: Connection failures, timeouts, DNS issues
2. **HTTP Errors**: 4xx client errors, 5xx server errors
3. **Parsing Errors**: Malformed JSON, unexpected response structure
4. **Business Logic Errors**: Empty results, invalid pagination

### Error Handling Strategy

#### Repository Layer
```kotlin
suspend fun getGames(genre: String, page: Int): Result<GamesResponse> {
    return try {
        val response = apiService.getGames(
            apiKey = BuildConfig.RAWG_API_KEY,
            genre = genre,
            page = page,
            pageSize = 20
        )
        Result.success(response)
    } catch (e: IOException) {
        Result.failure(NetworkException("Network error. Please check your connection."))
    } catch (e: HttpException) {
        Result.failure(ServerException("Server error: ${e.code()}"))
    } catch (e: Exception) {
        Result.failure(UnknownException("An unexpected error occurred"))
    }
}
```

#### ViewModel Layer
```kotlin
fun loadGames() {
    viewModelScope.launch {
        _uiState.value = GamesListUiState.Loading
        
        repository.getGames(genre = "action", page = 1)
            .onSuccess { response ->
                if (response.results.isEmpty()) {
                    _uiState.value = GamesListUiState.Empty
                } else {
                    _uiState.value = GamesListUiState.Success(
                        games = response.results.map { it.toUiModel() },
                        hasMorePages = response.next != null
                    )
                }
            }
            .onFailure { error ->
                _uiState.value = GamesListUiState.Error(
                    message = error.message ?: "Unknown error"
                )
            }
    }
}
```

### Pagination Error Handling

Pagination errors are handled specially to preserve existing data:

```kotlin
fun loadNextPage() {
    val currentState = _uiState.value as? GamesListUiState.Success ?: return
    if (!currentState.hasMorePages || currentState.isLoadingMore) return
    
    viewModelScope.launch {
        _uiState.value = currentState.copy(isLoadingMore = true)
        
        repository.getGames(genre = "action", page = currentPage + 1)
            .onSuccess { response ->
                currentPage++
                _uiState.value = currentState.copy(
                    games = currentState.games + response.results.map { it.toUiModel() },
                    isLoadingMore = false,
                    hasMorePages = response.next != null
                )
            }
            .onFailure { error ->
                // Preserve existing games, just update loading state
                _uiState.value = currentState.copy(
                    isLoadingMore = false
                )
                // Show error via SnackBar or similar (not part of main state)
            }
    }
}
```

## Testing Strategy

The application will employ a dual testing approach combining unit tests and property-based tests to ensure comprehensive coverage.

### Unit Testing

Unit tests will verify specific examples, edge cases, and integration points:

**ViewModel Tests:**
- Initial state is Loading
- Successful load transitions to Success state
- Error transitions to Error state with message
- Empty results transition to Empty state
- Retry from error state reloads data

**Repository Tests:**
- API service calls are made with correct parameters
- Successful responses are wrapped in Result.success
- Exceptions are caught and wrapped in Result.failure
- API key is included in all requests

**Mapping Function Tests:**
- GameDto with all fields maps correctly
- GameDto with null image uses null in UI model
- GameDto with null rating shows "N/A"
- HTML description is stripped correctly
- Null description shows placeholder

**Search Logic Tests:**
- Empty search shows all games
- Search with no matches returns empty list
- Search is case-insensitive

### Property-Based Testing

Property-based tests will verify universal properties across many generated inputs using **Kotest Property Testing** library.

**Configuration:**
- Each property test will run a minimum of 100 iterations
- Tests will use Kotest's property testing DSL with `checkAll` or `forAll`
- Each test will be tagged with a comment referencing the design document property

**Key Properties to Test:**

1. **Model Completeness** (Property 1, 10)
   - Generate random API responses
   - Verify all UI models have required non-null fields

2. **Pagination Invariants** (Property 2, 3, 4)
   - Generate random page responses
   - Verify list growth, boundary detection, loading states

3. **Search Behavior** (Property 5, 6)
   - Generate random game lists and search queries
   - Verify filtering correctness and round-trip behavior

4. **Error Preservation** (Property 7)
   - Generate random error scenarios during pagination
   - Verify existing data is never lost

5. **Error Handling** (Property 8, 9)
   - Generate random error types
   - Verify error states and retry behavior

6. **HTML Stripping** (Property 11)
   - Generate random HTML strings
   - Verify all tags are removed

**Example Property Test:**
```kotlin
/**
 * Feature: bosta-games-browser, Property 5: Search filters case-insensitively by name
 */
class SearchPropertyTest : StringSpec({
    "search filters case-insensitively by name" {
        checkAll(100, Arb.list(Arb.gameUiModel()), Arb.string()) { games, query ->
            val filtered = games.filter { 
                it.name.contains(query, ignoreCase = true) 
            }
            
            filtered.all { game ->
                game.name.contains(query, ignoreCase = true)
            }
        }
    }
})
```

### Testing Requirements

- Each correctness property MUST be implemented by a SINGLE property-based test
- Each property-based test MUST be tagged with: `Feature: bosta-games-browser, Property {number}: {property_text}`
- Property tests MUST run at least 100 iterations
- Unit tests and property tests are complementary and both are required
- Tests should be written after implementation to verify correctness

## API Integration

### RAWG API Endpoints

**Base URL**: `https://api.rawg.io/api/`

**Games List Endpoint:**
```
GET /games?key={api_key}&genres={genre}&page={page}&page_size={size}
```

**Game Details Endpoint:**
```
GET /games/{id}?key={api_key}
```

### API Key Management

The API key will be stored in `local.properties`:
```properties
RAWG_API_KEY=your_api_key_here
```

And accessed via BuildConfig in `build.gradle.kts`:
```kotlin
android {
    buildTypes {
        all {
            buildConfigField("String", "RAWG_API_KEY", 
                "\"${project.findProperty("RAWG_API_KEY") ?: ""}\"")
        }
    }
}
```

### Rate Limiting

RAWG API has rate limits. The application will:
- Use reasonable page sizes (20 games per page)
- Not implement aggressive prefetching
- Handle 429 (Too Many Requests) errors gracefully

## UI/UX Considerations

### Loading States

- **Initial Load**: Full-screen centered progress indicator
- **Pagination**: Small progress indicator at bottom of list
- **Details Load**: Full-screen centered progress indicator

### Error States

- **Initial Error**: Centered error message with retry button
- **Pagination Error**: SnackBar at bottom with retry option
- **Details Error**: Centered error message with retry button

### Empty States

- **No Games**: "No games found for this genre"
- **No Search Results**: "No games match '{query}'. Try a different search."

### Image Handling

- Use Coil's placeholder and error drawables
- Show loading shimmer while images load
- Gracefully handle missing images

### Search UX

- Search field at top of games list
- Real-time filtering as user types
- Clear button to reset search
- Preserve scroll position when filtering

## Performance Considerations

1. **Image Loading**: Coil handles caching automatically
2. **List Performance**: LazyColumn for efficient scrolling
3. **State Updates**: Use immutable data classes to prevent unnecessary recompositions
4. **Coroutine Scoping**: Properly scope coroutines to ViewModel lifecycle
5. **Memory**: No need for complex caching given the assessment scope

## Future Enhancements

- Genre selection UI (currently hardcoded to "action")
- Offline caching with Room database
- Advanced filtering (platform, release year)
- Favorites functionality
- Material 3 theming and animations
- Comprehensive error analytics
- Accessibility improvements (content descriptions, semantic properties)

## Assumptions and Trade-offs

1. **Genre Hardcoded**: Initially hardcode genre to "action" to focus on core functionality
2. **No Offline Support**: Network-only for MVP, can add Room later
3. **Simple Error Messages**: User-friendly but not overly detailed
4. **No Analytics**: Focus on functionality over telemetry
5. **Minimal UI Polish**: Functional over beautiful for assessment purposes
6. **No Unit Tests Initially**: Focus on property-based tests for core logic, add unit tests as needed
