package com.leftoverrecipe.api.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class NutritionInfoTest {

    private NutritionInfo nutritionInfo;

    @BeforeEach
    void setUp() {
        nutritionInfo = new NutritionInfo();
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(nutritionInfo);
        assertNull(nutritionInfo.getCalories());
        assertNull(nutritionInfo.getProteinGrams());
        assertNull(nutritionInfo.getCarbohydratesGrams());
        assertNull(nutritionInfo.getFatGrams());
        assertNull(nutritionInfo.getFiberGrams());
        assertNull(nutritionInfo.getSugarGrams());
        assertNull(nutritionInfo.getSodiumMg());
    }

    @Test
    void testConstructorWithBasicMacros() {
        NutritionInfo nutrition = new NutritionInfo(350, 12.5, 45.0, 8.2);
        
        assertEquals(350, nutrition.getCalories());
        assertEquals(12.5, nutrition.getProteinGrams());
        assertEquals(45.0, nutrition.getCarbohydratesGrams());
        assertEquals(8.2, nutrition.getFatGrams());
        assertNull(nutrition.getFiberGrams());
        assertNull(nutrition.getSugarGrams());
        assertNull(nutrition.getSodiumMg());
    }

    @Test
    void testSettersAndGetters() {
        nutritionInfo.setCalories(400);
        nutritionInfo.setProteinGrams(15.0);
        nutritionInfo.setCarbohydratesGrams(50.0);
        nutritionInfo.setFatGrams(10.0);
        nutritionInfo.setFiberGrams(5.0);
        nutritionInfo.setSugarGrams(8.0);
        nutritionInfo.setSodiumMg(600.0);

        assertEquals(400, nutritionInfo.getCalories());
        assertEquals(15.0, nutritionInfo.getProteinGrams());
        assertEquals(50.0, nutritionInfo.getCarbohydratesGrams());
        assertEquals(10.0, nutritionInfo.getFatGrams());
        assertEquals(5.0, nutritionInfo.getFiberGrams());
        assertEquals(8.0, nutritionInfo.getSugarGrams());
        assertEquals(600.0, nutritionInfo.getSodiumMg());
    }

    @Test
    void testToString() {
        nutritionInfo.setCalories(300);
        nutritionInfo.setProteinGrams(20.0);
        nutritionInfo.setCarbohydratesGrams(40.0);
        nutritionInfo.setFatGrams(12.0);
        nutritionInfo.setFiberGrams(6.0);
        nutritionInfo.setSugarGrams(10.0);
        nutritionInfo.setSodiumMg(500.0);

        String expected = "NutritionInfo{calories=300, proteinGrams=20.0, carbohydratesGrams=40.0, " +
                         "fatGrams=12.0, fiberGrams=6.0, sugarGrams=10.0, sodiumMg=500.0}";
        assertEquals(expected, nutritionInfo.toString());
    }

    @Test
    void testPartialNutritionInfo() {
        nutritionInfo.setCalories(250);
        nutritionInfo.setProteinGrams(18.0);
        // Leave other fields null

        assertEquals(250, nutritionInfo.getCalories());
        assertEquals(18.0, nutritionInfo.getProteinGrams());
        assertNull(nutritionInfo.getCarbohydratesGrams());
        assertNull(nutritionInfo.getFatGrams());
        assertNull(nutritionInfo.getFiberGrams());
        assertNull(nutritionInfo.getSugarGrams());
        assertNull(nutritionInfo.getSodiumMg());
    }

    @Test
    void testZeroValues() {
        nutritionInfo.setCalories(0);
        nutritionInfo.setProteinGrams(0.0);
        nutritionInfo.setCarbohydratesGrams(0.0);
        nutritionInfo.setFatGrams(0.0);
        nutritionInfo.setFiberGrams(0.0);
        nutritionInfo.setSugarGrams(0.0);
        nutritionInfo.setSodiumMg(0.0);

        assertEquals(0, nutritionInfo.getCalories());
        assertEquals(0.0, nutritionInfo.getProteinGrams());
        assertEquals(0.0, nutritionInfo.getCarbohydratesGrams());
        assertEquals(0.0, nutritionInfo.getFatGrams());
        assertEquals(0.0, nutritionInfo.getFiberGrams());
        assertEquals(0.0, nutritionInfo.getSugarGrams());
        assertEquals(0.0, nutritionInfo.getSodiumMg());
    }
}