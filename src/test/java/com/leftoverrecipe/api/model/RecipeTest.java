package com.leftoverrecipe.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class RecipeTest {

    private Recipe recipe;
    private Ingredient ingredient;
    private RecipeIngredient recipeIngredient;

    @BeforeEach
    void setUp() {
        recipe = new Recipe();
        ingredient = new Ingredient("Tomato");
        recipeIngredient = new RecipeIngredient(recipe, ingredient, 2.0, "pieces");
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(recipe);
        assertNull(recipe.getId());
        assertNull(recipe.getName());
        assertNull(recipe.getDescription());
        assertNotNull(recipe.getIngredients());
        assertNotNull(recipe.getInstructions());
        assertNotNull(recipe.getDietaryTags());
        assertTrue(recipe.getIngredients().isEmpty());
        assertTrue(recipe.getInstructions().isEmpty());
        assertTrue(recipe.getDietaryTags().isEmpty());
    }

    @Test
    void testConstructorWithRequiredFields() {
        Recipe recipe = new Recipe("Pasta", "Delicious pasta dish");
        assertEquals("Pasta", recipe.getName());
        assertEquals("Delicious pasta dish", recipe.getDescription());
    }

    @Test
    void testSettersAndGetters() {
        recipe.setId(1L);
        recipe.setName("Spaghetti");
        recipe.setDescription("Italian pasta");
        recipe.setImageUrl("http://example.com/image.jpg");
        recipe.setCookingTimeMinutes(30);
        recipe.setDifficultyLevel("Medium");
        recipe.setRelevanceScore(0.85);

        assertEquals(1L, recipe.getId());
        assertEquals("Spaghetti", recipe.getName());
        assertEquals("Italian pasta", recipe.getDescription());
        assertEquals("http://example.com/image.jpg", recipe.getImageUrl());
        assertEquals(30, recipe.getCookingTimeMinutes());
        assertEquals("Medium", recipe.getDifficultyLevel());
        assertEquals(0.85, recipe.getRelevanceScore());
    }

    @Test
    void testAddIngredient() {
        recipe.addIngredient(recipeIngredient);
        
        assertEquals(1, recipe.getIngredients().size());
        assertTrue(recipe.getIngredients().contains(recipeIngredient));
        assertEquals(recipe, recipeIngredient.getRecipe());
    }

    @Test
    void testRemoveIngredient() {
        recipe.addIngredient(recipeIngredient);
        recipe.removeIngredient(recipeIngredient);
        
        assertEquals(0, recipe.getIngredients().size());
        assertFalse(recipe.getIngredients().contains(recipeIngredient));
        assertNull(recipeIngredient.getRecipe());
    }

    @Test
    void testAddInstruction() {
        recipe.addInstruction("Boil water");
        recipe.addInstruction("Add pasta");
        
        assertEquals(2, recipe.getInstructions().size());
        assertEquals("Boil water", recipe.getInstructions().get(0));
        assertEquals("Add pasta", recipe.getInstructions().get(1));
    }

    @Test
    void testAddDietaryTag() {
        recipe.addDietaryTag("Vegetarian");
        recipe.addDietaryTag("Gluten-Free");
        recipe.addDietaryTag("Vegetarian"); // Duplicate should not be added
        
        assertEquals(2, recipe.getDietaryTags().size());
        assertTrue(recipe.getDietaryTags().contains("Vegetarian"));
        assertTrue(recipe.getDietaryTags().contains("Gluten-Free"));
    }

    @Test
    void testNutritionInfo() {
        NutritionInfo nutrition = new NutritionInfo(350, 12.0, 45.0, 8.0);
        recipe.setNutritionInfo(nutrition);
        
        assertNotNull(recipe.getNutritionInfo());
        assertEquals(350, recipe.getNutritionInfo().getCalories());
        assertEquals(12.0, recipe.getNutritionInfo().getProteinGrams());
    }

    @Test
    void testEqualsAndHashCode() {
        Recipe recipe1 = new Recipe();
        recipe1.setId(1L);
        Recipe recipe2 = new Recipe();
        recipe2.setId(1L);
        Recipe recipe3 = new Recipe();
        recipe3.setId(2L);

        assertEquals(recipe1, recipe2);
        assertNotEquals(recipe1, recipe3);
        assertEquals(recipe1.hashCode(), recipe2.hashCode());
    }

    @Test
    void testToString() {
        recipe.setId(1L);
        recipe.setName("Pasta");
        recipe.setCookingTimeMinutes(30);
        recipe.setDifficultyLevel("Easy");

        String expected = "Recipe{id=1, name='Pasta', cookingTimeMinutes=30, difficultyLevel='Easy'}";
        assertEquals(expected, recipe.toString());
    }
}