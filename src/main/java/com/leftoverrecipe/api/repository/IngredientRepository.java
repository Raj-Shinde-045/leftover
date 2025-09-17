package com.leftoverrecipe.api.repository;

import com.leftoverrecipe.api.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Ingredient entity operations.
 * Provides CRUD operations and custom queries for ingredient management.
 */
@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    /**
     * Find ingredient by name (case-insensitive).
     * 
     * @param name the ingredient name
     * @return Optional containing the ingredient if found
     */
    Optional<Ingredient> findByNameIgnoreCase(String name);

    /**
     * Find ingredients by name containing the given text (case-insensitive).
     * Used for autocomplete functionality.
     * 
     * @param name partial ingredient name
     * @return list of matching ingredients
     */
    List<Ingredient> findByNameContainingIgnoreCaseOrderByName(String name);

    /**
     * Find ingredients by category.
     * 
     * @param category the ingredient category
     * @return list of ingredients in the category
     */
    List<Ingredient> findByCategoryIgnoreCaseOrderByName(String category);

    /**
     * Find all common ingredients ordered by name.
     * 
     * @return list of common ingredients
     */
    List<Ingredient> findByIsCommonTrueOrderByName();

    /**
     * Find ingredients for autocomplete with limit.
     * Returns ingredients that start with or contain the query string.
     * 
     * @param query the search query
     * @return list of matching ingredients
     */
    @Query("SELECT i FROM Ingredient i WHERE " +
           "LOWER(i.name) LIKE LOWER(CONCAT(:query, '%')) OR " +
           "LOWER(i.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY " +
           "CASE WHEN LOWER(i.name) LIKE LOWER(CONCAT(:query, '%')) THEN 1 ELSE 2 END, " +
           "i.isCommon DESC, i.name ASC")
    List<Ingredient> findIngredientsForAutocomplete(@Param("query") String query);

    /**
     * Find popular ingredients (common ingredients) with limit.
     * 
     * @return list of popular ingredients
     */
    @Query("SELECT i FROM Ingredient i WHERE i.isCommon = true ORDER BY i.name ASC")
    List<Ingredient> findPopularIngredients();

    /**
     * Check if ingredient exists by name (case-insensitive).
     * 
     * @param name the ingredient name
     * @return true if ingredient exists
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Find ingredients by multiple names (case-insensitive).
     * 
     * @param names list of ingredient names
     * @return list of matching ingredients
     */
    default List<Ingredient> findByNamesIgnoreCase(List<String> names) {
        return names.stream()
                .map(this::findByNameIgnoreCase)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .distinct()
                .toList();
    }
}