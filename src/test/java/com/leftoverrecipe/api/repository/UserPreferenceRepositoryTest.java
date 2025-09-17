package com.leftoverrecipe.api.repository;

import com.leftoverrecipe.api.model.UserPreference;
import com.leftoverrecipe.api.model.Recipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserPreferenceRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserPreferenceRepository userPreferenceRepository;

    private Recipe recipe1;
    private Recipe recipe2;
    private Recipe recipe3;
    private UserPreference userPref1;
    private UserPreference userPref2;
    private UserPreference userPref3;

    @BeforeEach
    void setUp() {
        // Create recipes
        recipe1 = new Recipe("Pasta Recipe", "Delicious pasta");
        recipe1.setCookingTimeMinutes(30);
        recipe1.setDifficultyLevel("Easy");

        recipe2 = new Recipe("Salad Recipe", "Fresh salad");
        recipe2.setCookingTimeMinutes(10);
        recipe2.setDifficultyLevel("Easy");

        recipe3 = new Recipe("Soup Recipe", "Warm soup");
        recipe3.setCookingTimeMinutes(45);
        recipe3.setDifficultyLevel("Medium");

        entityManager.persistAndFlush(recipe1);
        entityManager.persistAndFlush(recipe2);
        entityManager.persistAndFlush(recipe3);

        // Create user preferences
        userPref1 = new UserPreference("user1", recipe1);
        userPref2 = new UserPreference("user1", recipe2);
        userPref3 = new UserPreference("user2", recipe1);

        entityManager.persistAndFlush(userPref1);
        entityManager.persistAndFlush(userPref2);
        entityManager.persistAndFlush(userPref3);

        entityManager.clear();
    }

    @Test
    void testFindByUserIdOrderByCreatedAtDesc() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<UserPreference> userPreferences = userPreferenceRepository
                .findByUserIdOrderByCreatedAtDesc("user1", pageable);

        assertEquals(2, userPreferences.getTotalElements());
        assertEquals("user1", userPreferences.getContent().get(0).getUserId());
        assertEquals("user1", userPreferences.getContent().get(1).getUserId());
    }

    @Test
    void testFindByUserIdAndRecipeId() {
        Optional<UserPreference> found = userPreferenceRepository
                .findByUserIdAndRecipeId("user1", recipe1.getId());

        assertTrue(found.isPresent());
        assertEquals("user1", found.get().getUserId());
        assertEquals(recipe1.getId(), found.get().getRecipe().getId());

        Optional<UserPreference> notFound = userPreferenceRepository
                .findByUserIdAndRecipeId("user1", recipe3.getId());
        assertFalse(notFound.isPresent());
    }

    @Test
    void testExistsByUserIdAndRecipeId() {
        assertTrue(userPreferenceRepository.existsByUserIdAndRecipeId("user1", recipe1.getId()));
        assertFalse(userPreferenceRepository.existsByUserIdAndRecipeId("user1", recipe3.getId()));
    }

    @Test
    void testCountByUserId() {
        long count = userPreferenceRepository.countByUserId("user1");
        assertEquals(2L, count);

        long countUser2 = userPreferenceRepository.countByUserId("user2");
        assertEquals(1L, countUser2);

        long countNonExistent = userPreferenceRepository.countByUserId("user3");
        assertEquals(0L, countNonExistent);
    }

    @Test
    void testFindUserFavoritesWithRecipes() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<UserPreference> favorites = userPreferenceRepository
                .findUserFavoritesWithRecipes("user1", pageable);

        assertEquals(2, favorites.getTotalElements());
        
        // Verify recipes are loaded
        UserPreference firstFavorite = favorites.getContent().get(0);
        assertNotNull(firstFavorite.getRecipe());
        assertNotNull(firstFavorite.getRecipe().getName());
    }

    @Test
    void testFindFavoriteRecipesByUserId() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Recipe> favoriteRecipes = userPreferenceRepository
                .findFavoriteRecipesByUserId("user1", pageable);

        assertEquals(2, favoriteRecipes.getTotalElements());
        
        List<String> recipeNames = favoriteRecipes.getContent().stream()
                .map(Recipe::getName)
                .sorted()
                .toList();
        
        assertTrue(recipeNames.contains("Pasta Recipe"));
        assertTrue(recipeNames.contains("Salad Recipe"));
    }

    @Test
    void testDeleteByUserIdAndRecipeId() {
        long deletedCount = userPreferenceRepository
                .deleteByUserIdAndRecipeId("user1", recipe1.getId());

        assertEquals(1L, deletedCount);
        
        // Verify deletion
        assertFalse(userPreferenceRepository.existsByUserIdAndRecipeId("user1", recipe1.getId()));
        
        // Verify other preferences are not affected
        assertTrue(userPreferenceRepository.existsByUserIdAndRecipeId("user1", recipe2.getId()));
        assertTrue(userPreferenceRepository.existsByUserIdAndRecipeId("user2", recipe1.getId()));
    }

    @Test
    void testFindByUserIdAndCreatedAtAfterOrderByCreatedAtDesc() {
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        Pageable pageable = PageRequest.of(0, 10);
        
        Page<UserPreference> recentPreferences = userPreferenceRepository
                .findByUserIdAndCreatedAtAfterOrderByCreatedAtDesc("user1", yesterday, pageable);

        assertEquals(2, recentPreferences.getTotalElements());
    }

    @Test
    void testFindUserIdsByRecipeId() {
        List<String> userIds = userPreferenceRepository.findUserIdsByRecipeId(recipe1.getId());
        
        assertEquals(2, userIds.size());
        assertTrue(userIds.contains("user1"));
        assertTrue(userIds.contains("user2"));
    }

    @Test
    void testCountByRecipeId() {
        long count = userPreferenceRepository.countByRecipeId(recipe1.getId());
        assertEquals(2L, count);

        long countRecipe2 = userPreferenceRepository.countByRecipeId(recipe2.getId());
        assertEquals(1L, countRecipe2);

        long countRecipe3 = userPreferenceRepository.countByRecipeId(recipe3.getId());
        assertEquals(0L, countRecipe3);
    }

    @Test
    void testFindMostPopularRecipes() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Object[]> popularRecipes = userPreferenceRepository.findMostPopularRecipes(pageable);

        assertEquals(2, popularRecipes.getTotalElements());
        
        // First result should be recipe1 with 2 favorites
        Object[] firstResult = popularRecipes.getContent().get(0);
        Recipe mostPopular = (Recipe) firstResult[0];
        Long favoriteCount = (Long) firstResult[1];
        
        assertEquals("Pasta Recipe", mostPopular.getName());
        assertEquals(2L, favoriteCount);
    }

    @Test
    void testDeleteByUserId() {
        long deletedCount = userPreferenceRepository.deleteByUserId("user1");
        assertEquals(2L, deletedCount);
        
        // Verify all user1 preferences are deleted
        assertEquals(0L, userPreferenceRepository.countByUserId("user1"));
        
        // Verify user2 preferences are not affected
        assertEquals(1L, userPreferenceRepository.countByUserId("user2"));
    }

    @Test
    void testSaveUserPreference() {
        UserPreference newPreference = new UserPreference("user3", recipe3);
        UserPreference saved = userPreferenceRepository.save(newPreference);
        
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals("user3", saved.getUserId());
        assertEquals(recipe3.getId(), saved.getRecipe().getId());
    }

    @Test
    void testFindById() {
        Optional<UserPreference> found = userPreferenceRepository.findById(userPref1.getId());
        
        assertTrue(found.isPresent());
        assertEquals("user1", found.get().getUserId());
        assertEquals(recipe1.getId(), found.get().getRecipe().getId());
    }

    @Test
    void testCreatedAtIsSetAutomatically() {
        UserPreference newPreference = new UserPreference("user4", recipe2);
        LocalDateTime beforeSave = LocalDateTime.now();
        
        UserPreference saved = userPreferenceRepository.save(newPreference);
        
        LocalDateTime afterSave = LocalDateTime.now();
        
        assertNotNull(saved.getCreatedAt());
        assertTrue(saved.getCreatedAt().isAfter(beforeSave.minusSeconds(1)));
        assertTrue(saved.getCreatedAt().isBefore(afterSave.plusSeconds(1)));
    }
}