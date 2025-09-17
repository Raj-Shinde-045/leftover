package com.leftoverrecipe.api.repository;

import com.leftoverrecipe.api.model.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Recipe entity operations.
 * Provides CRUD operations and custom queries for recipe management and search.
 */
@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    /**
     * Find recipe by name (case-insensitive).
     * 
     * @param name the recipe name
     * @return Optional containing the recipe if found
     */
    Optional<Recipe> findByNameIgnoreCase(String name);

    /**
     * Find recipes by difficulty level.
     * 
     * @param difficultyLevel the difficulty level
     * @param pageable pagination information
     * @return page of recipes with the specified difficulty
     */
    Page<Recipe> findByDifficultyLevelIgnoreCase(String difficultyLevel, Pageable pageable);

    /**
     * Find recipes by cooking time range.
     * 
     * @param minTime minimum cooking time in minutes
     * @param maxTime maximum cooking time in minutes
     * @param pageable pagination information
     * @return page of recipes within the time range
     */
    Page<Recipe> findByCookingTimeMinutesBetween(Integer minTime, Integer maxTime, Pageable pageable);

    /**
     * Find recipes that contain specific ingredients.
     * Returns recipes that have at least one of the specified ingredients.
     * 
     * @param ingredientNames list of ingredient names
     * @param pageable pagination information
     * @return page of matching recipes
     */
    @Query("SELECT DISTINCT r FROM Recipe r " +
           "JOIN r.ingredients ri " +
           "JOIN ri.ingredient i " +
           "WHERE LOWER(i.name) IN :ingredientNames " +
           "ORDER BY r.name")
    Page<Recipe> findRecipesByIngredientNames(@Param("ingredientNames") List<String> ingredientNames, 
                                            Pageable pageable);

    /**
     * Find recipes that contain all specified ingredients.
     * Returns recipes that have all of the specified ingredients.
     * 
     * @param ingredientNames list of ingredient names
     * @param ingredientCount number of ingredients to match
     * @param pageable pagination information
     * @return page of matching recipes
     */
    @Query("SELECT r FROM Recipe r " +
           "JOIN r.ingredients ri " +
           "JOIN ri.ingredient i " +
           "WHERE LOWER(i.name) IN :ingredientNames " +
           "GROUP BY r.id " +
           "HAVING COUNT(DISTINCT i.id) = :ingredientCount " +
           "ORDER BY r.name")
    Page<Recipe> findRecipesByAllIngredients(@Param("ingredientNames") List<String> ingredientNames,
                                           @Param("ingredientCount") long ingredientCount,
                                           Pageable pageable);

    /**
     * Find recipes with ingredient match scoring.
     * Returns recipes ordered by the number of matching ingredients (relevance score).
     * 
     * @param ingredientNames list of ingredient names
     * @param pageable pagination information
     * @return page of recipes ordered by relevance
     */
    @Query("SELECT r, COUNT(DISTINCT i.id) as matchCount FROM Recipe r " +
           "JOIN r.ingredients ri " +
           "JOIN ri.ingredient i " +
           "WHERE LOWER(i.name) IN :ingredientNames " +
           "GROUP BY r.id " +
           "ORDER BY matchCount DESC, r.name ASC")
    Page<Object[]> findRecipesWithIngredientMatchCount(@Param("ingredientNames") List<String> ingredientNames,
                                                      Pageable pageable);

    /**
     * Find recipes by dietary tags.
     * 
     * @param dietaryTags list of dietary tags
     * @param pageable pagination information
     * @return page of recipes with matching dietary tags
     */
    @Query("SELECT DISTINCT r FROM Recipe r " +
           "JOIN r.dietaryTags dt " +
           "WHERE LOWER(dt) IN :dietaryTags " +
           "ORDER BY r.name")
    Page<Recipe> findRecipesByDietaryTags(@Param("dietaryTags") List<String> dietaryTags,
                                        Pageable pageable);

    /**
     * Search recipes by name or description containing the query string.
     * 
     * @param query search query
     * @param pageable pagination information
     * @return page of matching recipes
     */
    @Query("SELECT r FROM Recipe r WHERE " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY " +
           "CASE WHEN LOWER(r.name) LIKE LOWER(CONCAT(:query, '%')) THEN 1 " +
           "     WHEN LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) THEN 2 " +
           "     ELSE 3 END, r.name ASC")
    Page<Recipe> searchRecipesByNameOrDescription(@Param("query") String query, Pageable pageable);

    /**
     * Find recipes with complete ingredient information.
     * Fetches recipes with their ingredients eagerly loaded.
     * 
     * @param recipeIds list of recipe IDs
     * @return list of recipes with ingredients
     */
    @Query("SELECT DISTINCT r FROM Recipe r " +
           "LEFT JOIN FETCH r.ingredients ri " +
           "LEFT JOIN FETCH ri.ingredient " +
           "WHERE r.id IN :recipeIds")
    List<Recipe> findRecipesWithIngredients(@Param("recipeIds") List<Long> recipeIds);

    /**
     * Count recipes that contain any of the specified ingredients.
     * 
     * @param ingredientNames list of ingredient names
     * @return count of matching recipes
     */
    @Query("SELECT COUNT(DISTINCT r.id) FROM Recipe r " +
           "JOIN r.ingredients ri " +
           "JOIN ri.ingredient i " +
           "WHERE LOWER(i.name) IN :ingredientNames")
    long countRecipesByIngredientNames(@Param("ingredientNames") List<String> ingredientNames);
}