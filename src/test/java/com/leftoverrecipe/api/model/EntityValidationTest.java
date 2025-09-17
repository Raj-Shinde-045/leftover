package com.leftoverrecipe.api.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for validating JPA entity validation annotations.
 */
class EntityValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testRecipeValidation() {
        // Test valid recipe
        Recipe validRecipe = new Recipe("Valid Recipe", "Valid description");
        validRecipe.setCookingTimeMinutes(30);
        Set<ConstraintViolation<Recipe>> violations = validator.validate(validRecipe);
        assertTrue(violations.isEmpty());

        // Test recipe with blank name
        Recipe invalidRecipe = new Recipe("", "Valid description");
        violations = validator.validate(invalidRecipe);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Recipe name is required")));

        // Test recipe with negative cooking time
        Recipe negativeTimeRecipe = new Recipe("Valid Recipe", "Valid description");
        negativeTimeRecipe.setCookingTimeMinutes(-5);
        violations = validator.validate(negativeTimeRecipe);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Cooking time must be at least 1 minute")));
    }

    @Test
    void testIngredientValidation() {
        // Test valid ingredient
        Ingredient validIngredient = new Ingredient("Tomato", "Vegetable", "piece", true);
        Set<ConstraintViolation<Ingredient>> violations = validator.validate(validIngredient);
        assertTrue(violations.isEmpty());

        // Test ingredient with blank name
        Ingredient invalidIngredient = new Ingredient("", "Vegetable", "piece", true);
        violations = validator.validate(invalidIngredient);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Ingredient name is required")));
    }

    @Test
    void testUserPreferenceValidation() {
        Recipe recipe = new Recipe("Test Recipe", "Test Description");
        
        // Test valid user preference
        UserPreference validPreference = new UserPreference("user123", recipe);
        Set<ConstraintViolation<UserPreference>> violations = validator.validate(validPreference);
        assertTrue(violations.isEmpty());

        // Test user preference with blank user ID
        UserPreference invalidPreference = new UserPreference("", recipe);
        violations = validator.validate(invalidPreference);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("User ID is required")));

        // Test user preference with null recipe
        UserPreference nullRecipePreference = new UserPreference("user123", null);
        violations = validator.validate(nullRecipePreference);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Recipe is required")));
    }

    @Test
    void testRecipeIngredientValidation() {
        Recipe recipe = new Recipe("Test Recipe", "Test Description");
        Ingredient ingredient = new Ingredient("Tomato");

        // Test valid recipe ingredient
        RecipeIngredient validRecipeIngredient = new RecipeIngredient(recipe, ingredient, 2.0, "pieces");
        Set<ConstraintViolation<RecipeIngredient>> violations = validator.validate(validRecipeIngredient);
        assertTrue(violations.isEmpty());

        // Test recipe ingredient with negative quantity
        RecipeIngredient invalidRecipeIngredient = new RecipeIngredient(recipe, ingredient, -1.0, "pieces");
        violations = validator.validate(invalidRecipeIngredient);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Quantity must be positive")));

        // Test recipe ingredient with null recipe
        RecipeIngredient nullRecipeIngredient = new RecipeIngredient(null, ingredient, 2.0, "pieces");
        violations = validator.validate(nullRecipeIngredient);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Recipe is required")));
    }

    @Test
    void testNutritionInfoValidation() {
        // Test valid nutrition info
        NutritionInfo validNutrition = new NutritionInfo(350, 12.0, 45.0, 8.0);
        Set<ConstraintViolation<NutritionInfo>> violations = validator.validate(validNutrition);
        assertTrue(violations.isEmpty());

        // Test nutrition info with negative calories
        NutritionInfo invalidNutrition = new NutritionInfo(-100, 12.0, 45.0, 8.0);
        violations = validator.validate(invalidNutrition);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Calories must be non-negative")));

        // Test nutrition info with negative protein
        NutritionInfo negativeProtein = new NutritionInfo(350, -5.0, 45.0, 8.0);
        violations = validator.validate(negativeProtein);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("Protein must be non-negative")));
    }
}