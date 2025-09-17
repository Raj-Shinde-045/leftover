package com.leftoverrecipe.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Min;

/**
 * Embeddable class representing nutritional information for a recipe.
 */
@Embeddable
public class NutritionInfo {

    @Min(value = 0, message = "Calories must be non-negative")
    @Column(name = "calories")
    private Integer calories;

    @Min(value = 0, message = "Protein must be non-negative")
    @Column(name = "protein_grams")
    private Double proteinGrams;

    @Min(value = 0, message = "Carbohydrates must be non-negative")
    @Column(name = "carbohydrates_grams")
    private Double carbohydratesGrams;

    @Min(value = 0, message = "Fat must be non-negative")
    @Column(name = "fat_grams")
    private Double fatGrams;

    @Min(value = 0, message = "Fiber must be non-negative")
    @Column(name = "fiber_grams")
    private Double fiberGrams;

    @Min(value = 0, message = "Sugar must be non-negative")
    @Column(name = "sugar_grams")
    private Double sugarGrams;

    @Min(value = 0, message = "Sodium must be non-negative")
    @Column(name = "sodium_mg")
    private Double sodiumMg;

    // Default constructor
    public NutritionInfo() {}

    // Constructor with basic macros
    public NutritionInfo(Integer calories, Double proteinGrams, Double carbohydratesGrams, Double fatGrams) {
        this.calories = calories;
        this.proteinGrams = proteinGrams;
        this.carbohydratesGrams = carbohydratesGrams;
        this.fatGrams = fatGrams;
    }

    // Getters and Setters
    public Integer getCalories() {
        return calories;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    public Double getProteinGrams() {
        return proteinGrams;
    }

    public void setProteinGrams(Double proteinGrams) {
        this.proteinGrams = proteinGrams;
    }

    public Double getCarbohydratesGrams() {
        return carbohydratesGrams;
    }

    public void setCarbohydratesGrams(Double carbohydratesGrams) {
        this.carbohydratesGrams = carbohydratesGrams;
    }

    public Double getFatGrams() {
        return fatGrams;
    }

    public void setFatGrams(Double fatGrams) {
        this.fatGrams = fatGrams;
    }

    public Double getFiberGrams() {
        return fiberGrams;
    }

    public void setFiberGrams(Double fiberGrams) {
        this.fiberGrams = fiberGrams;
    }

    public Double getSugarGrams() {
        return sugarGrams;
    }

    public void setSugarGrams(Double sugarGrams) {
        this.sugarGrams = sugarGrams;
    }

    public Double getSodiumMg() {
        return sodiumMg;
    }

    public void setSodiumMg(Double sodiumMg) {
        this.sodiumMg = sodiumMg;
    }

    @Override
    public String toString() {
        return "NutritionInfo{" +
                "calories=" + calories +
                ", proteinGrams=" + proteinGrams +
                ", carbohydratesGrams=" + carbohydratesGrams +
                ", fatGrams=" + fatGrams +
                ", fiberGrams=" + fiberGrams +
                ", sugarGrams=" + sugarGrams +
                ", sodiumMg=" + sodiumMg +
                '}';
    }
}