# Design Document

## Overview

The Leftover Recipe App is a full-stack web application consisting of a modern React frontend, a Java Spring Boot API middleware, and a recipe data service. The architecture follows a three-tier pattern with clear separation of concerns: presentation layer (React UI), business logic layer (Java API), and data layer (recipe database/external APIs).

The Java API serves as the core component for this mini project, implementing RESTful endpoints, business logic for recipe matching algorithms, and data management. The frontend provides an intuitive, responsive interface with modern UI components and smooth user interactions.

## Architecture

```mermaid
graph TB
    A[React Frontend] --> B[Java Spring Boot API]
    B --> C[Recipe Database]
    B --> D[External Recipe APIs]
    B --> E[User Preferences Storage]
    
    subgraph "Frontend Layer"
        A
    end
    
    subgraph "API Layer (Java)"
        B
        F[Recipe Matching Service]
        G[User Service]
        H[Ingredient Service]
    end
    
    subgraph "Data Layer"
        C
        D
        E
    end
```

### Technology Stack

**Frontend:**
- React 18 with JavaScript
- Tailwind CSS for styling
- Axios for HTTP requests
- React Router for navigation
- React Query for state management

**Backend (Java API):**
- Spring Boot 3.x
- Spring Web for REST endpoints
- Spring Data JPA for data persistence
- H2 Database (for development)
- Maven for dependency management

**Additional Tools:**
- Vite for frontend build tooling
- Postman collection for API testing

## Components and Interfaces

### Frontend Components

#### 1. IngredientInput Component
- Auto-complete ingredient search
- Tag-based ingredient display
- Add/remove ingredient functionality
- Form validation and submission

#### 2. RecipeCard Component
- Recipe image, title, and metadata display
- Favorite button integration
- Click-to-view-details functionality
- Responsive card layout

#### 3. RecipeDetail Component
- Full recipe information display
- Step-by-step instructions with checkboxes
- Ingredient list with quantities
- Nutritional information panel

#### 4. RecipeGrid Component
- Responsive grid layout for recipe cards
- Loading states and pagination
- Filter and sort functionality

### Java API Endpoints

#### Recipe Controller (`/api/recipes`)
```java
GET /api/recipes/search?ingredients={ingredients}
- Returns recipe suggestions based on ingredients
- Query parameters: ingredients (comma-separated), limit, offset

GET /api/recipes/{id}
- Returns detailed recipe information
- Path parameter: recipe ID

POST /api/recipes/{id}/favorite
- Adds recipe to user favorites
- Requires user authentication context
```

#### Ingredient Controller (`/api/ingredients`)
```java
GET /api/ingredients/autocomplete?query={query}
- Returns ingredient suggestions for autocomplete
- Query parameter: partial ingredient name

GET /api/ingredients/popular
- Returns list of commonly used ingredients
```

#### User Controller (`/api/users`)
```java
GET /api/users/{userId}/favorites
- Returns user's favorite recipes
- Path parameter: user ID

DELETE /api/users/{userId}/favorites/{recipeId}
- Removes recipe from favorites
```

## Data Models

### Recipe Model
```java
public class Recipe {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Integer cookingTimeMinutes;
    private String difficultyLevel;
    private List<RecipeIngredient> ingredients;
    private List<String> instructions;
    private NutritionInfo nutritionInfo;
    private List<String> dietaryTags;
    private Double relevanceScore;
}
```

### Ingredient Model
```java
public class Ingredient {
    private Long id;
    private String name;
    private String category;
    private String unit;
    private Boolean isCommon;
}
```

### User Preference Model
```java
public class UserPreference {
    private Long id;
    private String userId;
    private Long recipeId;
    private LocalDateTime createdAt;
}
```

## Error Handling

### Frontend Error Handling
- Global error boundary for React component errors
- Toast notifications for API errors
- Loading states with skeleton components
- Graceful fallbacks for missing images or data

### Java API Error Handling
- Global exception handler using `@ControllerAdvice`
- Custom exception classes for business logic errors
- Standardized error response format
- HTTP status code mapping for different error types

```java
public class ErrorResponse {
    private String message;
    private String errorCode;
    private LocalDateTime timestamp;
    private String path;
}
```

### Error Response Codes
- 400: Invalid ingredient input or malformed requests
- 404: Recipe or ingredient not found
- 500: Internal server error during recipe processing
- 503: External recipe API unavailable

## Testing Strategy

### Frontend Testing
- Unit tests for utility functions using Jest
- Component testing with React Testing Library
- Integration tests for API communication
- E2E tests for critical user flows using Cypress

### Java API Testing
- Unit tests for service layer business logic using JUnit 5
- Integration tests for REST endpoints using MockMvc
- Repository layer tests with @DataJpaTest
- Mock external API dependencies for consistent testing

### Test Coverage Goals
- Minimum 80% code coverage for Java API
- 70% coverage for frontend components
- 100% coverage for critical business logic (recipe matching algorithm)

### Testing Scenarios
1. Recipe search with various ingredient combinations
2. Auto-complete functionality with partial matches
3. Favorite recipe management (add/remove)
4. Error handling for invalid inputs
5. Responsive design across different screen sizes
6. Performance testing for recipe search with large datasets