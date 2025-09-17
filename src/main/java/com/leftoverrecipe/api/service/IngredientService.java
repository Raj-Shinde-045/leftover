package com.leftoverrecipe.api.service;

import com.leftoverrecipe.api.model.Ingredient;
import com.leftoverrecipe.api.repository.IngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing ingredients and providing autocomplete functionality.
 * Handles business logic for ingredient operations including search and filtering.
 */
@Service
public class IngredientService {

    private final IngredientRepository ingredientRepository;

    @Autowired
    public IngredientService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    /**
     * Get autocomplete suggestions for ingredient names.
     * Returns ingredients that match the query string, prioritizing exact matches
     * and common ingredients.
     * 
     * @param query the search query (partial ingredient name)
     * @param limit maximum number of results to return
     * @return list of matching ingredients for autocomplete
     */
    public List<Ingredient> getAutocompleteIngredients(String query, int limit) {
        if (!StringUtils.hasText(query)) {
            return getPopularIngredients(limit);
        }

        String trimmedQuery = query.trim();
        if (trimmedQuery.length() < 2) {
            return getPopularIngredients(limit);
        }

        List<Ingredient> results = ingredientRepository.findIngredientsForAutocomplete(trimmedQuery);
        
        // Limit results to prevent overwhelming the UI
        return results.size() > limit ? results.subList(0, limit) : results;
    }

    /**
     * Get popular ingredients (commonly used ingredients).
     * Returns ingredients marked as common, useful for initial suggestions.
     * 
     * @param limit maximum number of results to return
     * @return list of popular ingredients
     */
    public List<Ingredient> getPopularIngredients(int limit) {
        List<Ingredient> popularIngredients = ingredientRepository.findPopularIngredients();
        return popularIngredients.size() > limit ? popularIngredients.subList(0, limit) : popularIngredients;
    }

    /**
     * Get all popular ingredients without limit.
     * 
     * @return list of all popular ingredients
     */
    public List<Ingredient> getPopularIngredients() {
        return ingredientRepository.findPopularIngredients();
    }

    /**
     * Find ingredient by exact name (case-insensitive).
     * 
     * @param name the ingredient name
     * @return Optional containing the ingredient if found
     */
    public Optional<Ingredient> findByName(String name) {
        if (!StringUtils.hasText(name)) {
            return Optional.empty();
        }
        return ingredientRepository.findByNameIgnoreCase(name.trim());
    }

    /**
     * Find ingredients by category.
     * 
     * @param category the ingredient category
     * @return list of ingredients in the specified category
     */
    public List<Ingredient> findByCategory(String category) {
        if (!StringUtils.hasText(category)) {
            return List.of();
        }
        return ingredientRepository.findByCategoryIgnoreCaseOrderByName(category.trim());
    }

    /**
     * Search ingredients by partial name match.
     * 
     * @param searchTerm the search term
     * @return list of ingredients matching the search term
     */
    public List<Ingredient> searchIngredients(String searchTerm) {
        if (!StringUtils.hasText(searchTerm)) {
            return List.of();
        }
        return ingredientRepository.findByNameContainingIgnoreCaseOrderByName(searchTerm.trim());
    }

    /**
     * Find ingredients by multiple names.
     * Useful for validating ingredient lists from user input.
     * 
     * @param ingredientNames list of ingredient names
     * @return list of found ingredients
     */
    public List<Ingredient> findIngredientsByNames(List<String> ingredientNames) {
        if (ingredientNames == null || ingredientNames.isEmpty()) {
            return List.of();
        }

        List<String> validNames = ingredientNames.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();

        return ingredientRepository.findByNamesIgnoreCase(validNames);
    }

    /**
     * Check if an ingredient exists by name.
     * 
     * @param name the ingredient name
     * @return true if ingredient exists
     */
    public boolean ingredientExists(String name) {
        if (!StringUtils.hasText(name)) {
            return false;
        }
        return ingredientRepository.existsByNameIgnoreCase(name.trim());
    }

    /**
     * Get all ingredients.
     * 
     * @return list of all ingredients
     */
    public List<Ingredient> getAllIngredients() {
        return ingredientRepository.findAll();
    }

    /**
     * Save a new ingredient.
     * 
     * @param ingredient the ingredient to save
     * @return the saved ingredient
     */
    public Ingredient saveIngredient(Ingredient ingredient) {
        return ingredientRepository.save(ingredient);
    }

    /**
     * Get ingredient by ID.
     * 
     * @param id the ingredient ID
     * @return Optional containing the ingredient if found
     */
    public Optional<Ingredient> getIngredientById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return ingredientRepository.findById(id);
    }
}