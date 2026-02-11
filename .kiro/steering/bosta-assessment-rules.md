# Bosta Games Browser - AI Collaboration Rules

## Project Context

This is a **technical assessment project**, NOT a demo, tutorial, or experimental playground.

**Primary Goal**: Demonstrate clean architecture, clear thinking, and maintainable code over feature completeness.

**Assessment Focus**:
- Code quality and architectural decisions
- Predictable state handling
- Modern Android development practices
- Explainability in technical interviews

## Core Principles

### 1. Ownership
- All architectural decisions belong to the developer
- AI is an assistant, not an author
- Every piece of code must be explainable and defensible in an interview

### 2. Clarity Over Cleverness
- Simple, readable solutions are preferred
- Avoid complex abstractions unless clearly justified
- If it can't be confidently explained, it doesn't belong

### 3. Requirements-First Mindset
- Do NOT implement features that are not explicitly required
- Optional features must remain optional
- Stick to the spec

## Technical Constraints

### Architecture
- **Pattern**: MVVM (preferred) or MVI only
- **Layers**: Clear separation of UI, domain (optional), and data layers
- **State**: Single source of truth per screen, immutable UI state objects
- **Async**: Kotlin Coroutines + Flow/StateFlow

### Technology Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Networking**: Retrofit 2 + OkHttp
- **DI**: Hilt
- **Navigation**: Compose Navigation
- **Images**: Coil for Compose
- **Testing**: Kotest for property-based tests
- **Min SDK**: 24

### Critical Requirements

#### State Management
- Explicit handling of Loading, Error, and Empty states
- Loading and pagination loading must be distinguishable
- Errors must not break existing data (especially pagination)

#### Pagination
- Must be correct and resilient to errors
- Pagination errors must preserve existing games list
- Must respect API boundaries (no requests when no more pages)

#### Search
- **MUST be local (in-memory) only**
- **NO API calls triggered by search**
- Case-insensitive filtering
- Clear search restores full list

#### Security
- API keys NEVER hardcoded
- Use BuildConfig or local.properties
- API keys excluded from version control

## Code Quality Standards

### Naming and Style
- Consistent naming conventions throughout
- No unused code or TODOs
- No commented-out code
- Functions should be small and focused
- Avoid magic numbers and strings

### Error Handling
- Network errors handled gracefully
- User-friendly error messages
- API errors mapped to UI-friendly states
- No business logic in networking layer

## AI Usage Guidelines

### Allowed
- Boilerplate and skeleton generation
- ViewModel and Repository templates
- Jetpack Compose UI snippets
- DTO and domain model mapping examples
- Pagination logic references
- Error and loading state patterns
- Code review and refactoring suggestions

### Forbidden
- Generating full features end-to-end without review
- Introducing new libraries without approval
- Writing large blocks of code blindly
- Making architectural decisions autonomously
- Copy-pasting solutions without understanding

## Collaboration Protocol

### Before Suggesting Code
1. Explain reasoning behind the approach
2. Ask before adding new dependencies
3. Ensure suggestions align with MVVM architecture
4. Verify it doesn't violate any constraints

### When Writing Code
1. Keep it minimal and focused
2. Ensure it's immediately explainable
3. Follow existing patterns in the codebase
4. Add comments only where necessary for clarity

### After Writing Code
1. Code must be reviewed and adjusted
2. Generated code should be edited and personalized
3. Verify it can be defended in an interview

## Property-Based Testing Requirements

- Use **Kotest Property Testing** library
- Each property test runs minimum **100 iterations**
- Tag each test with: `Feature: bosta-games-browser, Property {number}: {property_text}`
- Each correctness property has ONE property-based test
- Tests written after implementation to verify correctness

## Common Pitfalls to Avoid

❌ Over-engineering the solution
❌ Adding features not in requirements
❌ Complex abstractions without justification
❌ Search triggering API calls
❌ Pagination errors clearing existing data
❌ Hardcoded values (API keys, magic numbers)
❌ Inconsistent naming or style
❌ Code that can't be explained simply

## Decision-Making Framework

When faced with a choice, ask:
1. Is this explicitly required?
2. Is this the simplest solution?
3. Can I explain this in an interview?
4. Does this follow MVVM principles?
5. Is this consistent with existing code?

If any answer is "no", reconsider the approach.

## Final Rule

**If a piece of code cannot be confidently explained and defended in a technical interview, it does not belong in this project.**
