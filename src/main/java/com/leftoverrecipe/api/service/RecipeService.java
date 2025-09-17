package com.leftoverrecipe.api.service;

import com.leftoverrecipe.api.model.Recipe;
import com.leftoverrecipe.api.model.Ingredient;
import com.leftoverrecipe.api.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class for managing recipes and implementing recipe matching algorithms.
 * Handles business logic for recipe operations including ingredient-based matching
 * and relevance scoring.
 */
@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;

    @Autowired
    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    /**
     * Find recipes based on available ingredients with relevance scoring.
     * Implements a matching algorithm that scores recipes based on:
     * 1. Number of matching ingredients
     * 2. Percentage of recipe ingredients that user has
     * 3. Bonus for recipes where user has all ingredients
     * 
     * @param ingredientNames list of available ingredient names
     * @param limit maximum number of results to return
     * @return list of recipes ordered by relevance score (highest first)
     */
    public List<Recipe> findRecipesByIngredients(List<String> ingredientNames, int limit) {
        if (ingredientNames == null || ingredientNames.isEmpty()) {
            return getPopularRecipes(limit);
        }

        // Normalize ingredient names to lowercase for case-insensitive matching
        List<String> normalizedNames = ingredientNames.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());

        if (normalizedNames.isEmpty()) {
            return getPopularRecipes(limit);
        }

        // Get recipes with ingredient match counts
        Pageable pageable = PageRequest.of(0, Math.max(limit * 3, 50)); // Get more results for better scoring
        Page<Object[]> recipesWithCounts = recipeRepository.findRecipesWithIngredientMatchCount(
                normalizedNames, pageable);

        // Convert to recipes with calculated relevance scores
        List<Recipe> scoredRecipes = recipesWithCounts.getContent().stream()
                .map(result -> {
                    Recipe recipe = (Recipe) result[0];
                    Long matchCount = (Long) result[1];
                    
                    // Calculate relevance score
                    double relevanceScore = calculateRelevanceScore(recipe, matchCount, normalizedNames.size());
                    recipe.setRelevanceScore(relevanceScore);
                    
                    return recipe;
                })
                .sorted((r1, r2) -> Double.compare(r2.getRelevanceScore(), r1.getRelevanceScore()))
                .limit(limit)
                .collect(Collectors.toList());

        // Fetch complete recipe information with ingredients
        if (!scoredRecipes.isEmpty()) {
            List<Long> recipeIds = scoredRecipes.stream()
                    .map(Recipe::getId)
                    .collect(Collectors.toList());
            
            List<Recipe> completeRecipes = recipeRepository.findRecipesWithIngredients(recipeIds);
            
            // Preserve the relevance scores and order
            Map<Long, Double> scoreMap = scoredRecipes.stream()
                    .collect(Collectors.toMap(Recipe::getId, Recipe::getRelevanceScore));
            
            return completeRecipes.stream()
                    .peek(recipe -> recipe.setRelevanceScore(scoreMap.get(recipe.getId())))
                    .sorted((r1, r2) -> Double.compare(r2.getRelevanceScore(), r1.getRelevanceScore()))
                    .collect(Collectors.toList());
        }

        return scoredRecipes;
    }

    /**
     * Calculate relevance score for a recipe based on ingredient matching.
     * 
     * @param recipe the recipe to score
     * @param matchCount number of user ingredients that match recipe ingredients
     * @param userIngredientCount total number of user ingredients
     * @return relevance score (0.0 to 100.0)
     */
    private double calculateRelevanceScore(Recipe recipe, Long matchCount, int userIngredientCount) {
        if (matchCount == null || matchCount == 0) {
            return 0.0;
        }

        int recipeIngredientCount = recipe.getIngredients().size();
        if (recipeIngredientCount == 0) {
            return 0.0;
        }

        // Base score: percentage of recipe ingredients that user has
        double ingredientCoverageScore = (matchCount.doubleValue() / recipeIngredientCount) * 60.0;

        // Bonus for number of matching ingredients (more matches = better)
        double matchCountBonus = Math.min(matchCount.doubleValue() * 5.0, 25.0);

        // Bonus if user has all recipe ingredients (perfect match)
        double perfectMatchBonus = (matchCount == recipeIngredientCount) ? 15.0 : 0.0;

        // Penalty for recipes with too many ingredients user doesn't have
        double complexityPenalty = Math.max(0, (recipeIngredientCount - matchCount) * 2.0);

        double totalScore = ingredientCoverageScore + matchCountBonus + perfectMatchBonus - complexityPenalty;
        
        // Ensure score is between 0 and 100
        return Math.max(0.0, Math.min(100.0, totalScore));
    }

    /**
     * Find recipes that require all specified ingredients.
     * 
     * @param ingredientNames list of ingredient names
     * @param limit maximum number of results
     * @return list of recipes that use all specified ingredients
     */
    public List<Recipe> findRecipesWithAllIngredients(List<String> ingredientNames, int limit) {
        if (ingredientNames == null || ingredientNames.isEmpty()) {
            return List.of();
        }

        List<String> normalizedNames = ingredientNames.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());

        if (normalizedNames.isEmpty()) {
            return List.of();
        }

        Pageable pageable = PageRequest.of(0, limit);
        Page<Recipe> recipes = recipeRepository.findRecipesByAllIngredients(
                normalizedNames, normalizedNames.size(), pageable);

        return recipes.getContent();
    }

    /**
     * Search recipes by name or description.
     * 
     * @param query search query
     * @param limit maximum number of results
     * @return list of matching recipes
     */
    public List<Recipe> searchRecipes(String query, int limit) {
        if (!StringUtils.hasText(query)) {
            return getPopularRecipes(limit);
        }

        Pageable pageable = PageRequest.of(0, limit);
        Page<Recipe> recipes = recipeRepository.searchRecipesByNameOrDescription(query.trim(), pageable);
        
        return recipes.getContent();
    }

    /**
     * Find recipes by difficulty level.
     * 
     * @param difficultyLevel the difficulty level (easy, medium, hard)
     * @param limit maximum number of results
     * @return list of recipes with specified difficulty
     */
    public List<Recipe> findRecipesByDifficulty(String difficultyLevel, int limit) {
        if (!StringUtils.hasText(difficultyLevel)) {
            return List.of();
        }

        Pageable pageable = PageRequest.of(0, limit);
        Page<Recipe> recipes = recipeRepository.findByDifficultyLevelIgnoreCase(difficultyLevel.trim(), pageable);
        
        return recipes.getContent();
    }

    /**
     * Find recipes by cooking time range.
     * 
     * @param minTime minimum cooking time in minutes
     * @param maxTime maximum cooking time in minutes
     * @param limit maximum number of results
     * @return list of recipes within the time range
     */
    public List<Recipe> findRecipesByTimeRange(Integer minTime, Integer maxTime, int limit) {
        if (minTime == null || maxTime == null || minTime < 0 || maxTime < minTime) {
            return List.of();
        }

        Pageable pageable = PageRequest.of(0, limit);
        Page<Recipe> recipes = recipeRepository.findByCookingTimeMinutesBetween(minTime, maxTime, pageable);
        
        return recipes.getContent();
    }

    /**
     * Find recipes by dietary tags.
     * 
     * @param dietaryTags list of dietary tags (vegetarian, vegan, gluten-free, etc.)
     * @param limit maximum number of results
     * @return list of recipes matching dietary requirements
     */
    public List<Recipe> findRecipesByDietaryTags(List<String> dietaryTags, int limit) {
        if (dietaryTags == null || dietaryTags.isEmpty()) {
            return List.of();
        }

        List<String> normalizedTags = dietaryTags.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());

        if (normalizedTags.isEmpty()) {
            return List.of();
        }

        Pageable pageable = PageRequest.of(0, limit);
        Page<Recipe> recipes = recipeRepository.findRecipesByDietaryTags(normalizedTags, pageable);
        
        return recipes.getContent();
    }

    /**
     * Get recipe by ID with complete information.
     * 
     * @param id recipe ID
     * @return Optional containing the recipe if found
     */
    public Optional<Recipe> getRecipeById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        Optional<Recipe> recipe = recipeRepository.findById(id);
        if (recipe.isPresent()) {
            // Fetch complete recipe with ingredients
            List<Recipe> completeRecipes = recipeRepository.findRecipesWithIngredients(List.of(id));
            return completeRecipes.isEmpty() ? recipe : Optional.of(completeRecipes.get(0));
        }

        return Optional.empty();
    }

    /**
     * Get popular recipes (fallback when no specific criteria provided).
     * Returns recipes ordered by name for consistent results.
     * 
     * @param limit maximum number of results
     * @return list of popular recipes
     */
    public List<Recipe> getPopularRecipes(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        Page<Recipe> recipes = recipeRepository.findAll(pageable);
        return recipes.getContent();
    }

    /**
     * Get all recipes.
     * 
     * @return list of all recipes
     */
    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll();
    }

    /**
     * Save a recipe.
     * 
     * @param recipe the recipe to save
     * @return the saved recipe
     */
    public Recipe saveRecipe(Recipe recipe) {
        return recipeRepository.save(recipe);
    }

    /**
     * Count recipes that match the given ingredients.
     * 
     * @param ingredientNames list of ingredient names
     * @return count of matching recipes
     */
    public long countRecipesByIngredients(List<String> ingredientNames) {
        if (ingredientNames == null || ingredientNames.isEmpty()) {
            return 0;
        }

        List<String> normalizedNames = ingredientNames.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());

        if (normalizedNames.isEmpty()) {
            return 0;
        }

        return recipeRepository.countRecipesByIngredientNames(normalizedNames);
    }

    /**
     * Get recipe suggestions with advanced filtering.
     * Combines ingredient matching with additional filters.
     * 
     * @param ingredientNames available ingredients
     * @param difficultyLevel preferred difficulty (optional)
     * @param maxCookingTime maximum cooking time in minutes (optional)
     * @param dietaryTags dietary requirements (optional)
     * @param limit maximum number of results
     * @return list of filtered and scored recipes
     */
    public List<Recipe> getRecipeSuggestions(List<String> ingredientNames, 
                                           String difficultyLevel,
                                           Integer maxCookingTime,
                                           List<String> dietaryTags,
                                           int limit) {
        
        // Start with ingredient-based matching
        List<Recipe> baseResults = findRecipesByIngredients(ingredientNames, limit * 2);
        
        // Apply additional filters
        return baseResults.stream()
                .filter(recipe -> {
                    // Filter by difficulty if specified
                    if (StringUtils.hasText(difficultyLevel) && 
                        !difficultyLevel.equalsIgnoreCase(recipe.getDifficultyLevel())) {
                        return false;
                    }
                    
                    // Filter by cooking time if specified
                    if (maxCookingTime != null && recipe.getCookingTimeMinutes() != null &&
                        recipe.getCookingTimeMinutes() > maxCookingTime) {
                        return false;
                    }
                    
                    // Filter by dietary tags if specified
                    if (dietaryTags != null && !dietaryTags.isEmpty()) {
                        List<String> recipeTags = recipe.getDietaryTags().stream()
                                .map(String::toLowerCase)
                                .collect(Collectors.toList());
                        
                        boolean hasRequiredTag = dietaryTags.stream()
                                .anyMatch(tag -> recipeTags.contains(tag.toLowerCase()));
                        
                        if (!hasRequiredTag) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .limit(limit)
                .collect(Collectors.toList());
    }
}