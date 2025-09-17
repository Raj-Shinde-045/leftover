package com.leftoverrecipe.api.service;

import com.leftoverrecipe.api.model.Recipe;
import com.leftoverrecipe.api.model.UserPreference;
import com.leftoverrecipe.api.repository.UserPreferenceRepository;
import com.leftoverrecipe.api.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing user preferences and favorite recipes.
 * Handles business logic for user operations including adding and removing favorites.
 */
@Service
@Transactional
public class UserService {

    private final UserPreferenceRepository userPreferenceRepository;
    private final RecipeRepository recipeRepository;

    @Autowired
    public UserService(UserPreferenceRepository userPreferenceRepository, RecipeRepository recipeRepository) {
        this.userPreferenceRepository = userPreferenceRepository;
        this.recipeRepository = recipeRepository;
    }

    /**
     * Add a recipe to user's favorites.
     * 
     * @param userId the user ID
     * @param recipeId the recipe ID to favorite
     * @return the created user preference
     * @throws IllegalArgumentException if user ID is blank or recipe doesn't exist
     * @throws IllegalStateException if recipe is already favorited
     */
    public UserPreference addFavoriteRecipe(String userId, Long recipeId) {
        validateUserId(userId);
        validateRecipeId(recipeId);

        // Check if recipe exists
        Optional<Recipe> recipe = recipeRepository.findById(recipeId);
        if (recipe.isEmpty()) {
            throw new IllegalArgumentException("Recipe with ID " + recipeId + " not found");
        }

        // Check if already favorited
        if (userPreferenceRepository.existsByUserIdAndRecipeId(userId, recipeId)) {
            throw new IllegalStateException("Recipe is already in user's favorites");
        }

        // Create and save user preference
        UserPreference userPreference = new UserPreference(userId, recipe.get());
        return userPreferenceRepository.save(userPreference);
    }

    /**
     * Remove a recipe from user's favorites.
     * 
     * @param userId the user ID
     * @param recipeId the recipe ID to unfavorite
     * @return true if the recipe was removed, false if it wasn't favorited
     * @throws IllegalArgumentException if user ID is blank or recipe ID is null
     */
    public boolean removeFavoriteRecipe(String userId, Long recipeId) {
        validateUserId(userId);
        validateRecipeId(recipeId);

        long deletedCount = userPreferenceRepository.deleteByUserIdAndRecipeId(userId, recipeId);
        return deletedCount > 0;
    }

    /**
     * Check if a user has favorited a specific recipe.
     * 
     * @param userId the user ID
     * @param recipeId the recipe ID
     * @return true if the recipe is favorited by the user
     */
    @Transactional(readOnly = true)
    public boolean isRecipeFavorited(String userId, Long recipeId) {
        if (!StringUtils.hasText(userId) || recipeId == null) {
            return false;
        }
        return userPreferenceRepository.existsByUserIdAndRecipeId(userId, recipeId);
    }

    /**
     * Get user's favorite recipes with pagination.
     * 
     * @param userId the user ID
     * @param page page number (0-based)
     * @param size page size
     * @return page of favorite recipes
     */
    @Transactional(readOnly = true)
    public Page<Recipe> getUserFavoriteRecipes(String userId, int page, int size) {
        validateUserId(userId);
        
        Pageable pageable = PageRequest.of(page, size);
        return userPreferenceRepository.findFavoriteRecipesByUserId(userId, pageable);
    }

    /**
     * Get user's favorite recipes without pagination.
     * 
     * @param userId the user ID
     * @param limit maximum number of results (0 for no limit)
     * @return list of favorite recipes
     */
    @Transactional(readOnly = true)
    public List<Recipe> getUserFavoriteRecipes(String userId, int limit) {
        validateUserId(userId);
        
        if (limit <= 0) {
            limit = Integer.MAX_VALUE;
        }
        
        Pageable pageable = PageRequest.of(0, limit);
        Page<Recipe> recipePage = userPreferenceRepository.findFavoriteRecipesByUserId(userId, pageable);
        return recipePage.getContent();
    }

    /**
     * Get user's favorite recipes with full preference details.
     * 
     * @param userId the user ID
     * @param page page number (0-based)
     * @param size page size
     * @return page of user preferences with recipe details
     */
    @Transactional(readOnly = true)
    public Page<UserPreference> getUserFavoritesWithDetails(String userId, int page, int size) {
        validateUserId(userId);
        
        Pageable pageable = PageRequest.of(page, size);
        return userPreferenceRepository.findUserFavoritesWithRecipes(userId, pageable);
    }

    /**
     * Get count of user's favorite recipes.
     * 
     * @param userId the user ID
     * @return count of favorite recipes
     */
    @Transactional(readOnly = true)
    public long getUserFavoriteCount(String userId) {
        if (!StringUtils.hasText(userId)) {
            return 0;
        }
        return userPreferenceRepository.countByUserId(userId);
    }

    /**
     * Get recent favorite recipes for a user.
     * 
     * @param userId the user ID
     * @param days number of days to look back
     * @param limit maximum number of results
     * @return list of recent favorite recipes
     */
    @Transactional(readOnly = true)
    public List<UserPreference> getRecentFavorites(String userId, int days, int limit) {
        validateUserId(userId);
        
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        Pageable pageable = PageRequest.of(0, limit);
        
        Page<UserPreference> recentFavorites = userPreferenceRepository
                .findByUserIdAndCreatedAtAfterOrderByCreatedAtDesc(userId, since, pageable);
        
        return recentFavorites.getContent();
    }

    /**
     * Toggle favorite status of a recipe for a user.
     * If the recipe is favorited, it will be removed. If not favorited, it will be added.
     * 
     * @param userId the user ID
     * @param recipeId the recipe ID
     * @return true if recipe was added to favorites, false if removed
     */
    public boolean toggleFavoriteRecipe(String userId, Long recipeId) {
        validateUserId(userId);
        validateRecipeId(recipeId);

        if (isRecipeFavorited(userId, recipeId)) {
            removeFavoriteRecipe(userId, recipeId);
            return false;
        } else {
            addFavoriteRecipe(userId, recipeId);
            return true;
        }
    }

    /**
     * Get users who favorited a specific recipe.
     * 
     * @param recipeId the recipe ID
     * @return list of user IDs who favorited the recipe
     */
    @Transactional(readOnly = true)
    public List<String> getUsersWhoFavoritedRecipe(Long recipeId) {
        if (recipeId == null) {
            return List.of();
        }
        return userPreferenceRepository.findUserIdsByRecipeId(recipeId);
    }

    /**
     * Get popularity count for a recipe (number of users who favorited it).
     * 
     * @param recipeId the recipe ID
     * @return count of users who favorited the recipe
     */
    @Transactional(readOnly = true)
    public long getRecipePopularityCount(Long recipeId) {
        if (recipeId == null) {
            return 0;
        }
        return userPreferenceRepository.countByRecipeId(recipeId);
    }

    /**
     * Get most popular recipes based on favorite count.
     * 
     * @param limit maximum number of results
     * @return list of popular recipes with their favorite counts
     */
    @Transactional(readOnly = true)
    public List<Object[]> getMostPopularRecipes(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<Object[]> popularRecipes = userPreferenceRepository.findMostPopularRecipes(pageable);
        return popularRecipes.getContent();
    }

    /**
     * Remove all favorites for a user.
     * 
     * @param userId the user ID
     * @return count of removed favorites
     */
    public long removeAllUserFavorites(String userId) {
        validateUserId(userId);
        return userPreferenceRepository.deleteByUserId(userId);
    }

    /**
     * Get a specific user preference by user ID and recipe ID.
     * 
     * @param userId the user ID
     * @param recipeId the recipe ID
     * @return Optional containing the user preference if found
     */
    @Transactional(readOnly = true)
    public Optional<UserPreference> getUserPreference(String userId, Long recipeId) {
        if (!StringUtils.hasText(userId) || recipeId == null) {
            return Optional.empty();
        }
        return userPreferenceRepository.findByUserIdAndRecipeId(userId, recipeId);
    }

    /**
     * Validate user ID parameter.
     * 
     * @param userId the user ID to validate
     * @throws IllegalArgumentException if user ID is blank
     */
    private void validateUserId(String userId) {
        if (!StringUtils.hasText(userId)) {
            throw new IllegalArgumentException("User ID cannot be blank");
        }
    }

    /**
     * Validate recipe ID parameter.
     * 
     * @param recipeId the recipe ID to validate
     * @throws IllegalArgumentException if recipe ID is null
     */
    private void validateRecipeId(Long recipeId) {
        if (recipeId == null) {
            throw new IllegalArgumentException("Recipe ID cannot be null");
        }
    }
}