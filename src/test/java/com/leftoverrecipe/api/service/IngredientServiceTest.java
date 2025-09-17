package com.leftoverrecipe.api.service;

import com.leftoverrecipe.api.model.Ingredient;
import com.leftoverrecipe.api.repository.IngredientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for IngredientService class.
 * Tests autocomplete functionality, ingredient search, and filtering operations.
 */
@ExtendWith(MockitoExtension.class)
class IngredientServiceTest {

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private IngredientService ingredientService;

    private List<Ingredient> testIngredients;
    private List<Ingredient> popularIngredients;

    @BeforeEach
    void setUp() {
        // Create test ingredients
        testIngredients = Arrays.asList(
            new Ingredient("Tomato", "Vegetable", "piece", true),
            new Ingredient("Tomato Sauce", "Condiment", "cup", false),
            new Ingredient("Cherry Tomato", "Vegetable", "piece", false),
            new Ingredient("Onion", "Vegetable", "piece", true),
            new Ingredient("Garlic", "Vegetable", "clove", true)
        );

        popularIngredients = Arrays.asList(
            new Ingredient("Tomato", "Vegetable", "piece", true),
            new Ingredient("Onion", "Vegetable", "piece", true),
            new Ingredient("Garlic", "Vegetable", "clove", true)
        );
    }

    @Test
    void testGetAutocompleteIngredients_WithValidQuery() {
        // Given
        String query = "tom";
        int limit = 5;
        List<Ingredient> expectedResults = Arrays.asList(
            testIngredients.get(0), // Tomato
            testIngredients.get(1), // Tomato Sauce
            testIngredients.get(2)  // Cherry Tomato
        );

        when(ingredientRepository.findIngredientsForAutocomplete(query))
            .thenReturn(expectedResults);

        // When
        List<Ingredient> results = ingredientService.getAutocompleteIngredients(query, limit);

        // Then
        assertEquals(3, results.size());
        assertEquals("Tomato", results.get(0).getName());
        verify(ingredientRepository).findIngredientsForAutocomplete(query);
    }

    @Test
    void testGetAutocompleteIngredients_WithEmptyQuery_ReturnsPopular() {
        // Given
        String query = "";
        int limit = 3;

        when(ingredientRepository.findPopularIngredients())
            .thenReturn(popularIngredients);

        // When
        List<Ingredient> results = ingredientService.getAutocompleteIngredients(query, limit);

        // Then
        assertEquals(3, results.size());
        verify(ingredientRepository).findPopularIngredients();
        verify(ingredientRepository, never()).findIngredientsForAutocomplete(anyString());
    }

    @Test
    void testGetAutocompleteIngredients_WithShortQuery_ReturnsPopular() {
        // Given
        String query = "t";
        int limit = 3;

        when(ingredientRepository.findPopularIngredients())
            .thenReturn(popularIngredients);

        // When
        List<Ingredient> results = ingredientService.getAutocompleteIngredients(query, limit);

        // Then
        assertEquals(3, results.size());
        verify(ingredientRepository).findPopularIngredients();
        verify(ingredientRepository, never()).findIngredientsForAutocomplete(anyString());
    }

    @Test
    void testGetAutocompleteIngredients_WithLimit() {
        // Given
        String query = "tom";
        int limit = 2;
        List<Ingredient> allResults = Arrays.asList(
            testIngredients.get(0), // Tomato
            testIngredients.get(1), // Tomato Sauce
            testIngredients.get(2)  // Cherry Tomato
        );

        when(ingredientRepository.findIngredientsForAutocomplete(query))
            .thenReturn(allResults);

        // When
        List<Ingredient> results = ingredientService.getAutocompleteIngredients(query, limit);

        // Then
        assertEquals(2, results.size());
        assertEquals("Tomato", results.get(0).getName());
        assertEquals("Tomato Sauce", results.get(1).getName());
    }

    @Test
    void testGetPopularIngredients_WithLimit() {
        // Given
        int limit = 2;

        when(ingredientRepository.findPopularIngredients())
            .thenReturn(popularIngredients);

        // When
        List<Ingredient> results = ingredientService.getPopularIngredients(limit);

        // Then
        assertEquals(2, results.size());
        verify(ingredientRepository).findPopularIngredients();
    }

    @Test
    void testGetPopularIngredients_WithoutLimit() {
        // Given
        when(ingredientRepository.findPopularIngredients())
            .thenReturn(popularIngredients);

        // When
        List<Ingredient> results = ingredientService.getPopularIngredients();

        // Then
        assertEquals(3, results.size());
        verify(ingredientRepository).findPopularIngredients();
    }

    @Test
    void testFindByName_WithValidName() {
        // Given
        String name = "Tomato";
        Ingredient expectedIngredient = testIngredients.get(0);

        when(ingredientRepository.findByNameIgnoreCase(name))
            .thenReturn(Optional.of(expectedIngredient));

        // When
        Optional<Ingredient> result = ingredientService.findByName(name);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Tomato", result.get().getName());
        verify(ingredientRepository).findByNameIgnoreCase(name);
    }

    @Test
    void testFindByName_WithEmptyName() {
        // Given
        String name = "";

        // When
        Optional<Ingredient> result = ingredientService.findByName(name);

        // Then
        assertFalse(result.isPresent());
        verify(ingredientRepository, never()).findByNameIgnoreCase(anyString());
    }

    @Test
    void testFindByName_WithWhitespaceOnlyName() {
        // Given
        String name = "   ";

        // When
        Optional<Ingredient> result = ingredientService.findByName(name);

        // Then
        assertFalse(result.isPresent());
        verify(ingredientRepository, never()).findByNameIgnoreCase(anyString());
    }

    @Test
    void testFindByCategory_WithValidCategory() {
        // Given
        String category = "Vegetable";
        List<Ingredient> expectedIngredients = Arrays.asList(
            testIngredients.get(0), // Tomato
            testIngredients.get(3), // Onion
            testIngredients.get(4)  // Garlic
        );

        when(ingredientRepository.findByCategoryIgnoreCaseOrderByName(category))
            .thenReturn(expectedIngredients);

        // When
        List<Ingredient> results = ingredientService.findByCategory(category);

        // Then
        assertEquals(3, results.size());
        verify(ingredientRepository).findByCategoryIgnoreCaseOrderByName(category);
    }

    @Test
    void testFindByCategory_WithEmptyCategory() {
        // Given
        String category = "";

        // When
        List<Ingredient> results = ingredientService.findByCategory(category);

        // Then
        assertTrue(results.isEmpty());
        verify(ingredientRepository, never()).findByCategoryIgnoreCaseOrderByName(anyString());
    }

    @Test
    void testSearchIngredients_WithValidSearchTerm() {
        // Given
        String searchTerm = "tom";
        List<Ingredient> expectedResults = Arrays.asList(
            testIngredients.get(0), // Tomato
            testIngredients.get(1)  // Tomato Sauce
        );

        when(ingredientRepository.findByNameContainingIgnoreCaseOrderByName(searchTerm))
            .thenReturn(expectedResults);

        // When
        List<Ingredient> results = ingredientService.searchIngredients(searchTerm);

        // Then
        assertEquals(2, results.size());
        verify(ingredientRepository).findByNameContainingIgnoreCaseOrderByName(searchTerm);
    }

    @Test
    void testSearchIngredients_WithEmptySearchTerm() {
        // Given
        String searchTerm = "";

        // When
        List<Ingredient> results = ingredientService.searchIngredients(searchTerm);

        // Then
        assertTrue(results.isEmpty());
        verify(ingredientRepository, never()).findByNameContainingIgnoreCaseOrderByName(anyString());
    }

    @Test
    void testFindIngredientsByNames_WithValidNames() {
        // Given
        List<String> ingredientNames = Arrays.asList("Tomato", "Onion", "Garlic");
        List<Ingredient> expectedIngredients = Arrays.asList(
            testIngredients.get(0), // Tomato
            testIngredients.get(3), // Onion
            testIngredients.get(4)  // Garlic
        );

        when(ingredientRepository.findByNamesIgnoreCase(ingredientNames))
            .thenReturn(expectedIngredients);

        // When
        List<Ingredient> results = ingredientService.findIngredientsByNames(ingredientNames);

        // Then
        assertEquals(3, results.size());
        verify(ingredientRepository).findByNamesIgnoreCase(ingredientNames);
    }

    @Test
    void testFindIngredientsByNames_WithEmptyList() {
        // Given
        List<String> ingredientNames = Arrays.asList();

        // When
        List<Ingredient> results = ingredientService.findIngredientsByNames(ingredientNames);

        // Then
        assertTrue(results.isEmpty());
        verify(ingredientRepository, never()).findByNamesIgnoreCase(any());
    }

    @Test
    void testFindIngredientsByNames_WithNullList() {
        // Given
        List<String> ingredientNames = null;

        // When
        List<Ingredient> results = ingredientService.findIngredientsByNames(ingredientNames);

        // Then
        assertTrue(results.isEmpty());
        verify(ingredientRepository, never()).findByNamesIgnoreCase(any());
    }

    @Test
    void testIngredientExists_WithExistingIngredient() {
        // Given
        String name = "Tomato";

        when(ingredientRepository.existsByNameIgnoreCase(name))
            .thenReturn(true);

        // When
        boolean exists = ingredientService.ingredientExists(name);

        // Then
        assertTrue(exists);
        verify(ingredientRepository).existsByNameIgnoreCase(name);
    }

    @Test
    void testIngredientExists_WithNonExistingIngredient() {
        // Given
        String name = "NonExistent";

        when(ingredientRepository.existsByNameIgnoreCase(name))
            .thenReturn(false);

        // When
        boolean exists = ingredientService.ingredientExists(name);

        // Then
        assertFalse(exists);
        verify(ingredientRepository).existsByNameIgnoreCase(name);
    }

    @Test
    void testIngredientExists_WithEmptyName() {
        // Given
        String name = "";

        // When
        boolean exists = ingredientService.ingredientExists(name);

        // Then
        assertFalse(exists);
        verify(ingredientRepository, never()).existsByNameIgnoreCase(anyString());
    }

    @Test
    void testGetAllIngredients() {
        // Given
        when(ingredientRepository.findAll())
            .thenReturn(testIngredients);

        // When
        List<Ingredient> results = ingredientService.getAllIngredients();

        // Then
        assertEquals(5, results.size());
        verify(ingredientRepository).findAll();
    }

    @Test
    void testSaveIngredient() {
        // Given
        Ingredient newIngredient = new Ingredient("Basil", "Herb", "leaf", false);

        when(ingredientRepository.save(newIngredient))
            .thenReturn(newIngredient);

        // When
        Ingredient savedIngredient = ingredientService.saveIngredient(newIngredient);

        // Then
        assertEquals("Basil", savedIngredient.getName());
        verify(ingredientRepository).save(newIngredient);
    }

    @Test
    void testGetIngredientById_WithValidId() {
        // Given
        Long id = 1L;
        Ingredient expectedIngredient = testIngredients.get(0);

        when(ingredientRepository.findById(id))
            .thenReturn(Optional.of(expectedIngredient));

        // When
        Optional<Ingredient> result = ingredientService.getIngredientById(id);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Tomato", result.get().getName());
        verify(ingredientRepository).findById(id);
    }

    @Test
    void testGetIngredientById_WithNullId() {
        // Given
        Long id = null;

        // When
        Optional<Ingredient> result = ingredientService.getIngredientById(id);

        // Then
        assertFalse(result.isPresent());
        verify(ingredientRepository, never()).findById(any());
    }
}