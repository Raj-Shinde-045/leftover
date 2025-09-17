package com.leftoverrecipe.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;

class UserPreferenceTest {

    private UserPreference userPreference;
    private Recipe recipe;

    @BeforeEach
    void setUp() {
        recipe = new Recipe("Test Recipe", "Test Description");
        recipe.setId(1L);
        userPreference = new UserPreference();
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(userPreference);
        assertNull(userPreference.getId());
        assertNull(userPreference.getUserId());
        assertNull(userPreference.getRecipe());
        assertNotNull(userPreference.getCreatedAt());
        assertTrue(userPreference.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void testConstructorWithRequiredFields() {
        UserPreference up = new UserPreference("user123", recipe);
        
        assertEquals("user123", up.getUserId());
        assertEquals(recipe, up.getRecipe());
        assertNotNull(up.getCreatedAt());
        assertTrue(up.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void testSettersAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        
        userPreference.setId(1L);
        userPreference.setUserId("user456");
        userPreference.setRecipe(recipe);
        userPreference.setCreatedAt(now);

        assertEquals(1L, userPreference.getId());
        assertEquals("user456", userPreference.getUserId());
        assertEquals(recipe, userPreference.getRecipe());
        assertEquals(now, userPreference.getCreatedAt());
    }

    @Test
    void testEqualsAndHashCode() {
        UserPreference up1 = new UserPreference();
        up1.setId(1L);
        UserPreference up2 = new UserPreference();
        up2.setId(1L);
        UserPreference up3 = new UserPreference();
        up3.setId(2L);

        assertEquals(up1, up2);
        assertNotEquals(up1, up3);
        assertEquals(up1.hashCode(), up2.hashCode());
    }

    @Test
    void testToString() {
        userPreference.setId(1L);
        userPreference.setUserId("user123");
        userPreference.setRecipe(recipe);
        LocalDateTime createdAt = LocalDateTime.of(2023, 12, 1, 10, 30);
        userPreference.setCreatedAt(createdAt);

        String expected = "UserPreference{id=1, userId='user123', recipeId=1, createdAt=2023-12-01T10:30}";
        assertEquals(expected, userPreference.toString());
    }

    @Test
    void testToStringWithNullRecipe() {
        userPreference.setId(1L);
        userPreference.setUserId("user123");
        LocalDateTime createdAt = LocalDateTime.of(2023, 12, 1, 10, 30);
        userPreference.setCreatedAt(createdAt);

        String expected = "UserPreference{id=1, userId='user123', recipeId=null, createdAt=2023-12-01T10:30}";
        assertEquals(expected, userPreference.toString());
    }

    @Test
    void testCreatedAtAutoSet() {
        LocalDateTime before = LocalDateTime.now();
        UserPreference up = new UserPreference("user123", recipe);
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(up.getCreatedAt());
        assertTrue(up.getCreatedAt().isAfter(before.minusSeconds(1)));
        assertTrue(up.getCreatedAt().isBefore(after.plusSeconds(1)));
    }

    @Test
    void testRelationshipWithRecipe() {
        userPreference.setRecipe(recipe);
        
        assertNotNull(userPreference.getRecipe());
        assertEquals("Test Recipe", userPreference.getRecipe().getName());
        assertEquals(1L, userPreference.getRecipe().getId());
    }
}