# Implementation Plan

- [x] 1. Set up project structure and dependencies






  - Create Android project with Kotlin and Jetpack Compose
  - Configure build.gradle.kts with all required dependencies (Compose, Hilt, Retrofit, Coil, Kotest)
  - Set up API key management using local.properties and BuildConfig
  - Configure Hilt for dependency injection
  - Create package structure (ui, data, di)
  - _Requirements: 1.1, 10.5, 10.6, 11.1_







- [x] 2. Implement data layer foundation





  - Define API response DTOs (GamesResponse, GameDto, GameDetailsResponse)
  - Create RawgApiService interface with Retrofit annotations
  - Implement GamesRepository interface and implementation
  - Set up Retrofit instance with Hilt module
  - Add error handling with Result wrapper in repository




  - _Requirements: 2.4, 8.5, 11.2, 11.3, 11.4_




- [x] 2.1 Write property test for API authentication



  - **Property 12: API requests include authentication**
  - **Validates: Requirements 11.2**

- [x] 3. Create UI models and mapping functions






  - Define GameUiModel data class




  - Define GameDetailsUiModel data class
  - Implement GameDto.toUiModel() mapping function










  - Implement GameDetailsResponse.toUiModel() mapping function
  - Create HTML stripping utility function


  - _Requirements: 2.1, 8.2, 8.3, 8.4_




- [ ] 3.1 Write property test for game UI model completeness
  - **Property 1: Game UI models contain all required display fields**


  - **Validates: Requirements 2.1**

- [ ] 3.2 Write property test for game details UI model completeness
  - **Property 10: Game details UI model contains all required fields**
  - **Validates: Requirements 8.2**




- [x] 3.3 Write property test for HTML stripping


  - **Property 11: HTML stripping removes all tags**


  - **Validates: Requirements 8.3**



- [x] 4. Implement Games List UI state and ViewModel


  - Define GamesListUiState sealed class hierarchy
  - Create GamesListViewModel with StateFlow


  - Implement loadGames() function with error handling



  - Implement loadNextPage() function with pagination logic


  - Implement onSearchQueryChanged() for local filtering
  - Implement retry() function



  - Add proper coroutine scoping and cancellation


  - _Requirements: 2.1, 3.1, 3.2, 3.3, 3.4, 3.5, 4.1, 4.3, 4.5, 5.1, 5.4, 6.1, 6.3, 6.4_

- [ ] 4.1 Write property test for pagination appends
  - **Property 2: Pagination appends without replacement**
  - **Validates: Requirements 3.5**

- [ ] 4.2 Write property test for pagination boundaries
  - **Property 3: Pagination respects API boundaries**
  - **Validates: Requirements 3.4**



- [ ] 4.3 Write property test for pagination loading state
  - **Property 4: Pagination loading state is reflected**
  - **Validates: Requirements 3.2, 5.2**

- [ ] 4.4 Write property test for search filtering
  - **Property 5: Search filters case-insensitively by name**


  - **Validates: Requirements 4.1, 4.5**

- [ ] 4.5 Write property test for search clear round-trip
  - **Property 6: Search clear restores full list**
  - **Validates: Requirements 4.3**

- [-] 4.6 Write property test for pagination error preservation

  - **Property 7: Pagination errors preserve existing data**
  - **Validates: Requirements 6.4**




- [ ] 4.7 Write property test for error state with message


  - **Property 8: Network errors produce error state with message**
  - **Validates: Requirements 6.1**






- [ ] 4.8 Write property test for retry behavior
  - **Property 9: Retry from error resets to loading**
  - **Validates: Requirements 6.3**

- [x] 5. Build Games List Screen UI



  - Create GamesListScreen composable
  - Implement game item composable with name, image, and rating
  - Add LazyColumn for scrollable list
  - Implement pagination trigger (detect near-end scroll)
  - Add search TextField at top of screen
  - Display loading state (full-screen and pagination indicators)
  - Display error state with retry button
  - Display empty state with appropriate message
  - Integrate Coil for image loading with placeholders
  - _Requirements: 2.1, 2.2, 2.3, 2.5, 3.1, 3.2, 4.1, 5.1, 5.2, 6.1, 6.2, 7.1, 7.2_

- [ ] 6. Implement Game Details UI state and ViewModel
  - Define GameDetailsUiState sealed class hierarchy
  - Create GameDetailsViewModel with StateFlow and SavedStateHandle
  - Implement loadGameDetails() function with error handling
  - Implement retry() function
  - Extract gameId from navigation arguments
  - _Requirements: 5.3, 6.1, 6.3, 8.2, 8.5_

- [ ] 7. Build Game Details Screen UI
  - Create GameDetailsScreen composable
  - Display game name, image, release date, rating, and description
  - Handle loading state with progress indicator
  - Handle error state with retry button
  - Format and display game information clearly
  - Use Coil for image loading
  - _Requirements: 8.2, 8.3, 8.4_

- [x] 8. Set up navigation

  - Define Screen sealed class for routes
  - Create NavHost with GamesListScreen and GameDetailsScreen
  - Implement navigation from game item click to details screen
  - Pass gameId as navigation argument
  - Ensure back navigation works correctly
  - _Requirements: 9.1, 9.2, 9.4_

- [x] 9. Final integration and polish


  - Test end-to-end flow: list → details → back
  - Verify all loading, error, and empty states display correctly
  - Test pagination with multiple pages
  - Test local search functionality
  - Verify error handling and retry actions
  - Test with missing/null data from API
  - Ensure API key configuration works
  - _Requirements: All_

- [x] 10. Create documentation


  - Write README with setup instructions
  - Document API key configuration steps
  - Explain architecture decisions and trade-offs
  - List assumptions and shortcuts
  - Provide build instructions
  - _Requirements: 1.4_

- [x] 11. Final checkpoint - Ensure all tests pass



  - Ensure all tests pass, ask the user if questions arise.
