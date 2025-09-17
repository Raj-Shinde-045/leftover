package com.leftoverrecipe.api.repository;

import com.leftoverrecipe.api.model.UserPreference;
import com.leftoverrecipe.api.model.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for UserPreference entity operations.
 * Provides CRUD operations and custom queries for user favorite recipe management.
 */
@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {

    /**
     * Find all favorite recipes for a specific user.
     * 
     * @param userId the user ID
     * @param pageable pagination information
     * @return page of user preferences with recipes
     */
    Page<UserPreference> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    /**
     * Find user preference by user ID and recipe ID.
     * 
     * @param userId the user ID
     * @param recipeId the recipe ID
     * @return Optional containing the user preference if found
     */
    Optional<UserPreference> findByUserIdAndRecipeId(String userId, Long recipeId);

    /**
     * Check if a user has favorited a specific recipe.
     * 
     * @param userId the user ID
     * @param recipeId the recipe ID
     * @return true if the recipe is favorited by the user
     */
    boolean existsByUserIdAndRecipeId(String userId, Long recipeId);

    /**
     * Count total favorites for a user.
     * 
     * @param userId the user ID
     * @return count of favorite recipes
     */
    long countByUserId(String userId);

    /**
     * Find favorite recipes for a user with recipe details.
     * Fetches user preferences with recipe information eagerly loaded.
     * 
     * @param userId the user ID
     * @param pageable pagination information
     * @return page of user preferences with recipe details
     */
    @Query("SELECT up FROM UserPreference up " +
           "JOIN FETCH up.recipe r " +
           "WHERE up.userId = :userId " +
           "ORDER BY up.createdAt DESC")
    Page<UserPreference> findUserFavoritesWithRecipes(@Param("userId") String userId, Pageable pageable);

    /**
     * Find recipes favorited by a user.
     * Returns only the recipe entities.
     * 
     * @param userId the user ID
     * @param pageable pagination information
     * @return page of favorite recipes
     */
    @Query("SELECT up.recipe FROM UserPreference up " +
           "WHERE up.userId = :userId " +
           "ORDER BY up.createdAt DESC")
    Page<Recipe> findFavoriteRecipesByUserId(@Param("userId") String userId, Pageable pageable);

    /**
     * Delete user preference by user ID and recipe ID.
     * 
     * @param userId the user ID
     * @param recipeId the recipe ID
     * @return number of deleted records
     */
    long deleteByUserIdAndRecipeId(String userId, Long recipeId);

    /**
     * Find recent favorites for a user within a time period.
     * 
     * @param userId the user ID
     * @param since the start date/time
     * @param pageable pagination information
     * @return page of recent user preferences
     */
    Page<UserPreference> findByUserIdAndCreatedAtAfterOrderByCreatedAtDesc(
            String userId, LocalDateTime since, Pageable pageable);

    /**
     * Find all users who favorited a specific recipe.
     * 
     * @param recipeId the recipe ID
     * @return list of user IDs who favorited the recipe
     */
    @Query("SELECT DISTINCT up.userId FROM UserPreference up WHERE up.recipe.id = :recipeId")
    List<String> findUserIdsByRecipeId(@Param("recipeId") Long recipeId);

    /**
     * Count how many users favorited a specific recipe.
     * 
     * @param recipeId the recipe ID
     * @return count of users who favorited the recipe
     */
    long countByRecipeId(Long recipeId);

    /**
     * Find most popular recipes based on favorite count.
     * 
     * @param pageable pagination information
     * @return page of recipes ordered by popularity
     */
    @Query("SELECT up.recipe, COUNT(up.id) as favoriteCount FROM UserPreference up " +
           "GROUP BY up.recipe.id " +
           "ORDER BY favoriteCount DESC")
    Page<Object[]> findMostPopularRecipes(Pageable pageable);

    /**
     * Delete all preferences for a user.
     * 
     * @param userId the user ID
     * @return number of deleted records
     */
    long deleteByUserId(String userId);
}