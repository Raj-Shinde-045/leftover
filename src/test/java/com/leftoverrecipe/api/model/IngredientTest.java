package com.leftoverrecipe.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class IngredientTest {

    private Ingredient ingredient;

    @BeforeEach
    void setUp() {
        ingredient = new Ingredient();
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(ingredient);
        assertNull(ingredient.getId());
        assertNull(ingredient.getName());
        assertNull(ingredient.getCategory());
        assertNull(ingredient.getUnit());
        assertFalse(ingredient.getIsCommon());
    }

    @Test
    void testConstructorWithName() {
        Ingredient ingredient = new Ingredient("Tomato");
        assertEquals("Tomato", ingredient.getName());
        assertFalse(ingredient.getIsCommon());
    }

    @Test
    void testConstructorWithAllFields() {
        Ingredient ingredient = new Ingredient("Tomato", "Vegetable", "piece", true);
        assertEquals("Tomato", ingredient.getName());
        assertEquals("Vegetable", ingredient.getCategory());
        assertEquals("piece", ingredient.getUnit());
        assertTrue(ingredient.getIsCommon());
    }

    @Test
    void testSettersAndGetters() {
        ingredient.setId(1L);
        ingredient.setName("Onion");
        ingredient.setCategory("Vegetable");
        ingredient.setUnit("piece");
        ingredient.setIsCommon(true);

        assertEquals(1L, ingredient.getId());
        assertEquals("Onion", ingredient.getName());
        assertEquals("Vegetable", ingredient.getCategory());
        assertEquals("piece", ingredient.getUnit());
        assertTrue(ingredient.getIsCommon());
    }

    @Test
    void testEqualsAndHashCode() {
        Ingredient ingredient1 = new Ingredient("Tomato");
        Ingredient ingredient2 = new Ingredient("Tomato");
        Ingredient ingredient3 = new Ingredient("Onion");

        assertEquals(ingredient1, ingredient2);
        assertNotEquals(ingredient1, ingredient3);
        assertEquals(ingredient1.hashCode(), ingredient2.hashCode());
    }

    @Test
    void testToString() {
        ingredient.setId(1L);
        ingredient.setName("Tomato");
        ingredient.setCategory("Vegetable");
        ingredient.setUnit("piece");
        ingredient.setIsCommon(true);

        String expected = "Ingredient{id=1, name='Tomato', category='Vegetable', unit='piece', isCommon=true}";
        assertEquals(expected, ingredient.toString());
    }

    @Test
    void testEqualsWithNull() {
        Ingredient ingredient1 = new Ingredient("Tomato");
        Ingredient ingredient2 = new Ingredient();

        assertNotEquals(ingredient1, ingredient2);
        assertNotEquals(ingredient2, ingredient1);
    }

    @Test
    void testEqualsSameObject() {
        Ingredient ingredient1 = new Ingredient("Tomato");
        assertEquals(ingredient1, ingredient1);
    }
}