package com.leftoverrecipe.api.service;

import com.leftoverrecipe.api.model.Recipe;
import com.leftoverrecipe.api.model.Ingredient;
import com.leftoverrecipe.api.model.RecipeIngredient;
import com.leftoverrecipe.api.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RecipeService class.
 * Tests recipe matching algorithm, relevance scoring, and filtering operations.
 */
@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private RecipeService recipeService;

    private List<Recipe> testRecipes;
    private List<Object[]> testRecipesWithCounts;

    @BeforeEach
    void setUp() {
        // Create test recipes
        Recipe tomatoPasta = createRecipe(1L, "Tomato Pasta", "Easy", 20, 
                Arrays.asList("vegetarian"), 
                Arrays.asList("tomato", "pasta", "garlic"));
        
        Recipe chickenStirFry = createRecipe(2L, "Chicken Stir Fry", "Medium", 25,
                Arrays.asList("gluten-free"),
                Arrays.asList("chicken", "onion", "garlic", "soy sauce"));
        
        Recipe vegetableSoup = createRecipe(3L, "Vegetable Soup", "Easy", 30,
                Arrays.asList("vegetarian", "vegan"),
                Arrays.asList("tomato", "onion", "carrot"));

        testRecipes = Arrays.asList(tomatoPasta, chickenStirFry, vegetableSoup);

        // Create test data with match counts for ingredient-based queries
        testRecipesWithCounts = Arrays.asList(
                new Object[]{tomatoPasta, 2L},      // 2 matching ingredients
                new Object[]{chickenStirFry, 1L},   // 1 matching ingredient
                new Object[]{vegetableSoup, 2L}     // 2 matching ingredients
        );
    }

    private Recipe createRecipe(Long id, String name, String difficulty, Integer cookingTime, 
                               List<String> dietaryTags, List<String> ingredientNames) {
        Recipe recipe = new Recipe(name, "Description for " + name);
        recipe.setId(id);
        recipe.setDifficultyLevel(difficulty);
        recipe.setCookingTimeMinutes(cookingTime);
        recipe.setDietaryTags(dietaryTags);

        // Add ingredients
        for (String ingredientName : ingredientNames) {
            Ingredient ingredient = new Ingredient(ingredientName);
            RecipeIngredient recipeIngredient = new RecipeIngredient();
            recipeIngredient.setRecipe(recipe);
            recipeIngredient.setIngredient(ingredient);
            recipeIngredient.setQuantity(1.0);
            recipeIngredient.setUnit("piece");
            recipe.addIngredient(recipeIngredient);
        }

        return recipe;
    }

    @Test
    void testFindRecipesByIngredients_WithValidIngredients() {
        // Given
        List<String> ingredientNames = Arrays.asList("tomato", "garlic");
        int limit = 5;

        Page<Object[]> mockPage = new PageImpl<>(testRecipesWithCounts);
        when(recipeRepository.findRecipesWithIngredientMatchCount(anyList(), any(Pageable.class)))
                .thenReturn(mockPage);
        when(recipeRepository.findRecipesWithIngredients(anyList()))
                .thenReturn(testRecipes);

        // When
        List<Recipe> results = recipeService.findRecipesByIngredients(ingredientNames, limit);

        // Then
        assertNotNull(results);
        assertFalse(results.isEmpty());
        
        // Verify that recipes have relevance scores
        results.forEach(recipe -> {
            assertNotNull(recipe.getRelevanceScore());
            assertTrue(recipe.getRelevanceScore() > 0);
        });

        verify(recipeRepository).findRecipesWithIngredientMatchCount(anyList(), any(Pageable.class));
        verify(recipeRepository).findRecipesWithIngredients(anyList());
    }

    @Test
    void testFindRecipesByIngredients_WithEmptyIngredients_ReturnsPopular() {
        // Given
        List<String> ingredientNames = Arrays.asList();
        int limit = 5;

        Page<Recipe> mockPage = new PageImpl<>(testRecipes);
        when(recipeRepository.findAll(any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.findRecipesByIngredients(ingredientNames, limit);

        // Then
        assertEquals(3, results.size());
        verify(recipeRepository).findAll(any(Pageable.class));
        verify(recipeRepository, never()).findRecipesWithIngredientMatchCount(anyList(), any(Pageable.class));
    }

    @Test
    void testFindRecipesByIngredients_WithNullIngredients_ReturnsPopular() {
        // Given
        List<String> ingredientNames = null;
        int limit = 5;

        Page<Recipe> mockPage = new PageImpl<>(testRecipes);
        when(recipeRepository.findAll(any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.findRecipesByIngredients(ingredientNames, limit);

        // Then
        assertEquals(3, results.size());
        verify(recipeRepository).findAll(any(Pageable.class));
    }

    @Test
    void testFindRecipesWithAllIngredients_WithValidIngredients() {
        // Given
        List<String> ingredientNames = Arrays.asList("tomato", "pasta");
        int limit = 5;

        Page<Recipe> mockPage = new PageImpl<>(Arrays.asList(testRecipes.get(0)));
        when(recipeRepository.findRecipesByAllIngredients(anyList(), eq(2L), any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.findRecipesWithAllIngredients(ingredientNames, limit);

        // Then
        assertEquals(1, results.size());
        assertEquals("Tomato Pasta", results.get(0).getName());
        verify(recipeRepository).findRecipesByAllIngredients(anyList(), eq(2L), any(Pageable.class));
    }

    @Test
    void testFindRecipesWithAllIngredients_WithEmptyIngredients() {
        // Given
        List<String> ingredientNames = Arrays.asList();
        int limit = 5;

        // When
        List<Recipe> results = recipeService.findRecipesWithAllIngredients(ingredientNames, limit);

        // Then
        assertTrue(results.isEmpty());
        verify(recipeRepository, never()).findRecipesByAllIngredients(anyList(), anyLong(), any(Pageable.class));
    }

    @Test
    void testSearchRecipes_WithValidQuery() {
        // Given
        String query = "pasta";
        int limit = 5;

        Page<Recipe> mockPage = new PageImpl<>(Arrays.asList(testRecipes.get(0)));
        when(recipeRepository.searchRecipesByNameOrDescription(eq(query), any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.searchRecipes(query, limit);

        // Then
        assertEquals(1, results.size());
        assertEquals("Tomato Pasta", results.get(0).getName());
        verify(recipeRepository).searchRecipesByNameOrDescription(eq(query), any(Pageable.class));
    }

    @Test
    void testSearchRecipes_WithEmptyQuery_ReturnsPopular() {
        // Given
        String query = "";
        int limit = 5;

        Page<Recipe> mockPage = new PageImpl<>(testRecipes);
        when(recipeRepository.findAll(any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.searchRecipes(query, limit);

        // Then
        assertEquals(3, results.size());
        verify(recipeRepository).findAll(any(Pageable.class));
        verify(recipeRepository, never()).searchRecipesByNameOrDescription(anyString(), any(Pageable.class));
    }

    @Test
    void testFindRecipesByDifficulty_WithValidDifficulty() {
        // Given
        String difficulty = "Easy";
        int limit = 5;

        List<Recipe> easyRecipes = Arrays.asList(testRecipes.get(0), testRecipes.get(2));
        Page<Recipe> mockPage = new PageImpl<>(easyRecipes);
        when(recipeRepository.findByDifficultyLevelIgnoreCase(eq(difficulty), any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.findRecipesByDifficulty(difficulty, limit);

        // Then
        assertEquals(2, results.size());
        results.forEach(recipe -> assertEquals("Easy", recipe.getDifficultyLevel()));
        verify(recipeRepository).findByDifficultyLevelIgnoreCase(eq(difficulty), any(Pageable.class));
    }

    @Test
    void testFindRecipesByTimeRange_WithValidRange() {
        // Given
        Integer minTime = 15;
        Integer maxTime = 25;
        int limit = 5;

        List<Recipe> timeRangeRecipes = Arrays.asList(testRecipes.get(0), testRecipes.get(1));
        Page<Recipe> mockPage = new PageImpl<>(timeRangeRecipes);
        when(recipeRepository.findByCookingTimeMinutesBetween(eq(minTime), eq(maxTime), any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.findRecipesByTimeRange(minTime, maxTime, limit);

        // Then
        assertEquals(2, results.size());
        verify(recipeRepository).findByCookingTimeMinutesBetween(eq(minTime), eq(maxTime), any(Pageable.class));
    }

    @Test
    void testFindRecipesByTimeRange_WithInvalidRange() {
        // Given
        Integer minTime = 25;
        Integer maxTime = 15; // Invalid: max < min
        int limit = 5;

        // When
        List<Recipe> results = recipeService.findRecipesByTimeRange(minTime, maxTime, limit);

        // Then
        assertTrue(results.isEmpty());
        verify(recipeRepository, never()).findByCookingTimeMinutesBetween(anyInt(), anyInt(), any(Pageable.class));
    }

    @Test
    void testFindRecipesByDietaryTags_WithValidTags() {
        // Given
        List<String> dietaryTags = Arrays.asList("vegetarian");
        int limit = 5;

        List<Recipe> vegetarianRecipes = Arrays.asList(testRecipes.get(0), testRecipes.get(2));
        Page<Recipe> mockPage = new PageImpl<>(vegetarianRecipes);
        when(recipeRepository.findRecipesByDietaryTags(anyList(), any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.findRecipesByDietaryTags(dietaryTags, limit);

        // Then
        assertEquals(2, results.size());
        verify(recipeRepository).findRecipesByDietaryTags(anyList(), any(Pageable.class));
    }

    @Test
    void testGetRecipeById_WithValidId() {
        // Given
        Long id = 1L;
        Recipe expectedRecipe = testRecipes.get(0);

        when(recipeRepository.findById(id))
                .thenReturn(Optional.of(expectedRecipe));
        when(recipeRepository.findRecipesWithIngredients(Arrays.asList(id)))
                .thenReturn(Arrays.asList(expectedRecipe));

        // When
        Optional<Recipe> result = recipeService.getRecipeById(id);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Tomato Pasta", result.get().getName());
        verify(recipeRepository).findById(id);
        verify(recipeRepository).findRecipesWithIngredients(Arrays.asList(id));
    }

    @Test
    void testGetRecipeById_WithNullId() {
        // Given
        Long id = null;

        // When
        Optional<Recipe> result = recipeService.getRecipeById(id);

        // Then
        assertFalse(result.isPresent());
        verify(recipeRepository, never()).findById(any());
    }

    @Test
    void testGetRecipeById_WithNonExistentId() {
        // Given
        Long id = 999L;

        when(recipeRepository.findById(id))
                .thenReturn(Optional.empty());

        // When
        Optional<Recipe> result = recipeService.getRecipeById(id);

        // Then
        assertFalse(result.isPresent());
        verify(recipeRepository).findById(id);
        verify(recipeRepository, never()).findRecipesWithIngredients(any());
    }

    @Test
    void testGetPopularRecipes() {
        // Given
        int limit = 5;

        Page<Recipe> mockPage = new PageImpl<>(testRecipes);
        when(recipeRepository.findAll(any(Pageable.class)))
                .thenReturn(mockPage);

        // When
        List<Recipe> results = recipeService.getPopularRecipes(limit);

        // Then
        assertEquals(3, results.size());
        verify(recipeRepository).findAll(any(Pageable.class));
    }

    @Test
    void testCountRecipesByIngredients_WithValidIngredients() {
        // Given
        List<String> ingredientNames = Arrays.asList("tomato", "garlic");
        long expectedCount = 2L;

        when(recipeRepository.countRecipesByIngredientNames(anyList()))
                .thenReturn(expectedCount);

        // When
        long result = recipeService.countRecipesByIngredients(ingredientNames);

        // Then
        assertEquals(expectedCount, result);
        verify(recipeRepository).countRecipesByIngredientNames(anyList());
    }

    @Test
    void testCountRecipesByIngredients_WithEmptyIngredients() {
        // Given
        List<String> ingredientNames = Arrays.asList();

        // When
        long result = recipeService.countRecipesByIngredients(ingredientNames);

        // Then
        assertEquals(0L, result);
        verify(recipeRepository, never()).countRecipesByIngredientNames(any());
    }

    @Test
    void testGetRecipeSuggestions_WithAllFilters() {
        // Given
        List<String> ingredientNames = Arrays.asList("tomato", "garlic");
        String difficultyLevel = "Easy";
        Integer maxCookingTime = 25;
        List<String> dietaryTags = Arrays.asList("vegetarian");
        int limit = 5;

        // Mock the ingredient-based search
        Page<Object[]> mockPage = new PageImpl<>(testRecipesWithCounts);
        when(recipeRepository.findRecipesWithIngredientMatchCount(anyList(), any(Pageable.class)))
                .thenReturn(mockPage);
        when(recipeRepository.findRecipesWithIngredients(anyList()))
                .thenReturn(testRecipes);

        // When
        List<Recipe> results = recipeService.getRecipeSuggestions(
                ingredientNames, difficultyLevel, maxCookingTime, dietaryTags, limit);

        // Then
        assertNotNull(results);
        // Results should be filtered by the criteria
        results.forEach(recipe -> {
            assertEquals("Easy", recipe.getDifficultyLevel());
            assertTrue(recipe.getCookingTimeMinutes() <= maxCookingTime);
            assertTrue(recipe.getDietaryTags().contains("vegetarian"));
        });
    }

    @Test
    void testSaveRecipe() {
        // Given
        Recipe newRecipe = new Recipe("New Recipe", "A new test recipe");

        when(recipeRepository.save(newRecipe))
                .thenReturn(newRecipe);

        // When
        Recipe savedRecipe = recipeService.saveRecipe(newRecipe);

        // Then
        assertEquals("New Recipe", savedRecipe.getName());
        verify(recipeRepository).save(newRecipe);
    }

    @Test
    void testGetAllRecipes() {
        // Given
        when(recipeRepository.findAll())
                .thenReturn(testRecipes);

        // When
        List<Recipe> results = recipeService.getAllRecipes();

        // Then
        assertEquals(3, results.size());
        verify(recipeRepository).findAll();
    }
}