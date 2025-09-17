package com.leftoverrecipe.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class RecipeIngredientTest {

    private RecipeIngredient recipeIngredient;
    private Recipe recipe;
    private Ingredient ingredient;

    @BeforeEach
    void setUp() {
        recipe = new Recipe("Test Recipe", "Test Description");
        ingredient = new Ingredient("Tomato");
        recipeIngredient = new RecipeIngredient();
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(recipeIngredient);
        assertNull(recipeIngredient.getId());
        assertNull(recipeIngredient.getRecipe());
        assertNull(recipeIngredient.getIngredient());
        assertNull(recipeIngredient.getQuantity());
        assertNull(recipeIngredient.getUnit());
        assertFalse(recipeIngredient.getIsOptional());
    }

    @Test
    void testConstructorWithRequiredFields() {
        RecipeIngredient ri = new RecipeIngredient(recipe, ingredient, 2.0, "pieces");
        
        assertEquals(recipe, ri.getRecipe());
        assertEquals(ingredient, ri.getIngredient());
        assertEquals(2.0, ri.getQuantity());
        assertEquals("pieces", ri.getUnit());
        assertFalse(ri.getIsOptional());
    }

    @Test
    void testSettersAndGetters() {
        recipeIngredient.setId(1L);
        recipeIngredient.setRecipe(recipe);
        recipeIngredient.setIngredient(ingredient);
        recipeIngredient.setQuantity(3.5);
        recipeIngredient.setUnit("cups");
        recipeIngredient.setIsOptional(true);

        assertEquals(1L, recipeIngredient.getId());
        assertEquals(recipe, recipeIngredient.getRecipe());
        assertEquals(ingredient, recipeIngredient.getIngredient());
        assertEquals(3.5, recipeIngredient.getQuantity());
        assertEquals("cups", recipeIngredient.getUnit());
        assertTrue(recipeIngredient.getIsOptional());
    }

    @Test
    void testEqualsAndHashCode() {
        RecipeIngredient ri1 = new RecipeIngredient();
        ri1.setId(1L);
        RecipeIngredient ri2 = new RecipeIngredient();
        ri2.setId(1L);
        RecipeIngredient ri3 = new RecipeIngredient();
        ri3.setId(2L);

        assertEquals(ri1, ri2);
        assertNotEquals(ri1, ri3);
        assertEquals(ri1.hashCode(), ri2.hashCode());
    }

    @Test
    void testToString() {
        recipeIngredient.setId(1L);
        recipeIngredient.setQuantity(2.0);
        recipeIngredient.setUnit("pieces");
        recipeIngredient.setIsOptional(false);

        String expected = "RecipeIngredient{id=1, quantity=2.0, unit='pieces', isOptional=false}";
        assertEquals(expected, recipeIngredient.toString());
    }

    @Test
    void testRelationshipWithRecipeAndIngredient() {
        recipeIngredient.setRecipe(recipe);
        recipeIngredient.setIngredient(ingredient);
        recipeIngredient.setQuantity(1.5);
        recipeIngredient.setUnit("tablespoons");

        assertNotNull(recipeIngredient.getRecipe());
        assertNotNull(recipeIngredient.getIngredient());
        assertEquals("Test Recipe", recipeIngredient.getRecipe().getName());
        assertEquals("Tomato", recipeIngredient.getIngredient().getName());
    }

    @Test
    void testOptionalIngredient() {
        recipeIngredient.setIsOptional(true);
        assertTrue(recipeIngredient.getIsOptional());

        recipeIngredient.setIsOptional(false);
        assertFalse(recipeIngredient.getIsOptional());
    }
}