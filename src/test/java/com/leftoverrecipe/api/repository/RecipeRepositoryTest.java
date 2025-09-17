package com.leftoverrecipe.api.repository;

import com.leftoverrecipe.api.model.Recipe;
import com.leftoverrecipe.api.model.Ingredient;
import com.leftoverrecipe.api.model.RecipeIngredient;
import com.leftoverrecipe.api.model.NutritionInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class RecipeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RecipeRepository recipeRepository;

    private Recipe pastaRecipe;
    private Recipe saladRecipe;
    private Ingredient tomato;
    private Ingredient onion;
    private Ingredient pasta;

    @BeforeEach
    void setUp() {
        // Create ingredients
        tomato = new Ingredient("Tomato", "Vegetable", "piece", true);
        onion = new Ingredient("Onion", "Vegetable", "piece", true);
        pasta = new Ingredient("Pasta", "Grain", "gram", false);

        entityManager.persistAndFlush(tomato);
        entityManager.persistAndFlush(onion);
        entityManager.persistAndFlush(pasta);

        // Create recipes
        pastaRecipe = new Recipe("Tomato Pasta", "Delicious pasta with tomatoes");
        pastaRecipe.setCookingTimeMinutes(30);
        pastaRecipe.setDifficultyLevel("Easy");
        pastaRecipe.setNutritionInfo(new NutritionInfo(350, 12.0, 45.0, 8.0));
        pastaRecipe.addDietaryTag("Vegetarian");

        saladRecipe = new Recipe("Garden Salad", "Fresh vegetable salad");
        saladRecipe.setCookingTimeMinutes(10);
        saladRecipe.setDifficultyLevel("Easy");
        saladRecipe.setNutritionInfo(new NutritionInfo(150, 5.0, 15.0, 3.0));
        saladRecipe.addDietaryTag("Vegetarian");
        saladRecipe.addDietaryTag("Vegan");

        entityManager.persistAndFlush(pastaRecipe);
        entityManager.persistAndFlush(saladRecipe);

        // Create recipe ingredients
        RecipeIngredient pastaIngredient1 = new RecipeIngredient(pastaRecipe, tomato, 2.0, "pieces");
        RecipeIngredient pastaIngredient2 = new RecipeIngredient(pastaRecipe, pasta, 200.0, "grams");

        RecipeIngredient saladIngredient1 = new RecipeIngredient(saladRecipe, tomato, 1.0, "piece");
        RecipeIngredient saladIngredient2 = new RecipeIngredient(saladRecipe, onion, 0.5, "piece");

        entityManager.persistAndFlush(pastaIngredient1);
        entityManager.persistAndFlush(pastaIngredient2);
        entityManager.persistAndFlush(saladIngredient1);
        entityManager.persistAndFlush(saladIngredient2);

        // Clear the persistence context to ensure fresh queries
        entityManager.clear();
    }

    @Test
    void testFindByNameIgnoreCase() {
        Optional<Recipe> found = recipeRepository.findByNameIgnoreCase("TOMATO PASTA");
        assertTrue(found.isPresent());
        assertEquals("Tomato Pasta", found.get().getName());

        Optional<Recipe> notFound = recipeRepository.findByNameIgnoreCase("Pizza");
        assertFalse(notFound.isPresent());
    }

    @Test
    void testFindByDifficultyLevelIgnoreCase() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Recipe> easyRecipes = recipeRepository.findByDifficultyLevelIgnoreCase("EASY", pageable);
        
        assertEquals(2, easyRecipes.getTotalElements());
        assertTrue(easyRecipes.getContent().stream()
                .allMatch(recipe -> "Easy".equalsIgnoreCase(recipe.getDifficultyLevel())));
    }

    @Test
    void testFindByCookingTimeMinutesBetween() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Recipe> quickRecipes = recipeRepository.findByCookingTimeMinutesBetween(5, 15, pageable);
        
        assertEquals(1, quickRecipes.getTotalElements());
        assertEquals("Garden Salad", quickRecipes.getContent().get(0).getName());
    }

    @Test
    void testFindRecipesByIngredientNames() {
        List<String> ingredientNames = Arrays.asList("tomato");
        Pageable pageable = PageRequest.of(0, 10);
        
        Page<Recipe> recipes = recipeRepository.findRecipesByIngredientNames(ingredientNames, pageable);
        
        assertEquals(2, recipes.getTotalElements());
        assertTrue(recipes.getContent().stream()
                .anyMatch(recipe -> recipe.getName().equals("Tomato Pasta")));
        assertTrue(recipes.getContent().stream()
                .anyMatch(recipe -> recipe.getName().equals("Garden Salad")));
    }

    @Test
    void testFindRecipesByAllIngredients() {
        List<String> ingredientNames = Arrays.asList("tomato", "onion");
        Pageable pageable = PageRequest.of(0, 10);
        
        Page<Recipe> recipes = recipeRepository.findRecipesByAllIngredients(ingredientNames, 2L, pageable);
        
        assertEquals(1, recipes.getTotalElements());
        assertEquals("Garden Salad", recipes.getContent().get(0).getName());
    }

    @Test
    void testFindRecipesWithIngredientMatchCount() {
        List<String> ingredientNames = Arrays.asList("tomato", "pasta");
        Pageable pageable = PageRequest.of(0, 10);
        
        Page<Object[]> results = recipeRepository.findRecipesWithIngredientMatchCount(ingredientNames, pageable);
        
        assertEquals(2, results.getTotalElements());
        
        // First result should be pasta recipe with 2 matches
        Object[] firstResult = results.getContent().get(0);
        Recipe firstRecipe = (Recipe) firstResult[0];
        Long firstMatchCount = (Long) firstResult[1];
        
        assertEquals("Tomato Pasta", firstRecipe.getName());
        assertEquals(2L, firstMatchCount);
    }

    @Test
    void testFindRecipesByDietaryTags() {
        List<String> dietaryTags = Arrays.asList("vegan");
        Pageable pageable = PageRequest.of(0, 10);
        
        Page<Recipe> veganRecipes = recipeRepository.findRecipesByDietaryTags(dietaryTags, pageable);
        
        assertEquals(1, veganRecipes.getTotalElements());
        assertEquals("Garden Salad", veganRecipes.getContent().get(0).getName());
    }

    @Test
    void testSearchRecipesByNameOrDescription() {
        Pageable pageable = PageRequest.of(0, 10);
        
        // Search by name
        Page<Recipe> nameResults = recipeRepository.searchRecipesByNameOrDescription("pasta", pageable);
        assertEquals(1, nameResults.getTotalElements());
        assertEquals("Tomato Pasta", nameResults.getContent().get(0).getName());
        
        // Search by description
        Page<Recipe> descResults = recipeRepository.searchRecipesByNameOrDescription("fresh", pageable);
        assertEquals(1, descResults.getTotalElements());
        assertEquals("Garden Salad", descResults.getContent().get(0).getName());
    }

    @Test
    void testFindRecipesWithIngredients() {
        List<Long> recipeIds = Arrays.asList(pastaRecipe.getId(), saladRecipe.getId());
        
        List<Recipe> recipes = recipeRepository.findRecipesWithIngredients(recipeIds);
        
        assertEquals(2, recipes.size());
        
        // Verify ingredients are loaded
        Recipe foundPastaRecipe = recipes.stream()
                .filter(r -> r.getName().equals("Tomato Pasta"))
                .findFirst()
                .orElse(null);
        
        assertNotNull(foundPastaRecipe);
        assertFalse(foundPastaRecipe.getIngredients().isEmpty());
    }

    @Test
    void testCountRecipesByIngredientNames() {
        List<String> ingredientNames = Arrays.asList("tomato");
        
        long count = recipeRepository.countRecipesByIngredientNames(ingredientNames);
        
        assertEquals(2L, count);
    }

    @Test
    void testSaveAndFindById() {
        Recipe newRecipe = new Recipe("Test Recipe", "Test description");
        newRecipe.setCookingTimeMinutes(20);
        newRecipe.setDifficultyLevel("Medium");
        
        Recipe saved = recipeRepository.save(newRecipe);
        assertNotNull(saved.getId());
        
        Optional<Recipe> found = recipeRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Test Recipe", found.get().getName());
    }

    @Test
    void testDeleteRecipe() {
        Long recipeId = pastaRecipe.getId();
        recipeRepository.deleteById(recipeId);
        
        Optional<Recipe> deleted = recipeRepository.findById(recipeId);
        assertFalse(deleted.isPresent());
    }
}