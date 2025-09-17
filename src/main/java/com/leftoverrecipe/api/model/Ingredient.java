package com.leftoverrecipe.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JPA Entity representing an ingredient that can be used in recipes.
 */
@Entity
@Table(name = "ingredients")
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ingredient name is required")
    @Size(max = 100, message = "Ingredient name must not exceed 100 characters")
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Size(max = 50, message = "Category must not exceed 50 characters")
    @Column(name = "category")
    private String category;

    @Size(max = 20, message = "Unit must not exceed 20 characters")
    @Column(name = "unit")
    private String unit;

    @Column(name = "is_common")
    private Boolean isCommon = false;

    // Default constructor
    public Ingredient() {}

    // Constructor with name
    public Ingredient(String name) {
        this.name = name;
    }

    // Constructor with all fields
    public Ingredient(String name, String category, String unit, Boolean isCommon) {
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.isCommon = isCommon;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Boolean getIsCommon() {
        return isCommon;
    }

    public void setIsCommon(Boolean isCommon) {
        this.isCommon = isCommon;
    }

    @Override
    public String toString() {
        return "Ingredient{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", unit='" + unit + '\'' +
                ", isCommon=" + isCommon +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ingredient)) return false;
        Ingredient that = (Ingredient) o;
        return name != null && name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }
}