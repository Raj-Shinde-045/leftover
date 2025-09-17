package com.leftoverrecipe.api.repository;

import com.leftoverrecipe.api.model.Ingredient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class IngredientRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private IngredientRepository ingredientRepository;

    private Ingredient tomato;
    private Ingredient onion;
    private Ingredient garlic;

    @BeforeEach
    void setUp() {
        tomato = new Ingredient("Tomato", "Vegetable", "piece", true);
        onion = new Ingredient("Onion", "Vegetable", "piece", true);
        garlic = new Ingredient("Garlic", "Vegetable", "clove", false);

        entityManager.persistAndFlush(tomato);
        entityManager.persistAndFlush(onion);
        entityManager.persistAndFlush(garlic);
    }

    @Test
    void testFindByNameIgnoreCase() {
        Optional<Ingredient> found = ingredientRepository.findByNameIgnoreCase("TOMATO");
        assertTrue(found.isPresent());
        assertEquals("Tomato", found.get().getName());

        Optional<Ingredient> notFound = ingredientRepository.findByNameIgnoreCase("Potato");
        assertFalse(notFound.isPresent());
    }

    @Test
    void testFindByNameContainingIgnoreCaseOrderByName() {
        List<Ingredient> results = ingredientRepository.findByNameContainingIgnoreCaseOrderByName("on");
        assertEquals(1, results.size());
        assertEquals("Onion", results.get(0).getName());

        List<Ingredient> multipleResults = ingredientRepository.findByNameContainingIgnoreCaseOrderByName("a");
        assertEquals(2, multipleResults.size());
        assertEquals("Garlic", multipleResults.get(0).getName());
        assertEquals("Tomato", multipleResults.get(1).getName());
    }

    @Test
    void testFindByCategoryIgnoreCaseOrderByName() {
        List<Ingredient> vegetables = ingredientRepository.findByCategoryIgnoreCaseOrderByName("VEGETABLE");
        assertEquals(3, vegetables.size());
        assertEquals("Garlic", vegetables.get(0).getName());
        assertEquals("Onion", vegetables.get(1).getName());
        assertEquals("Tomato", vegetables.get(2).getName());
    }

    @Test
    void testFindByIsCommonTrueOrderByName() {
        List<Ingredient> commonIngredients = ingredientRepository.findByIsCommonTrueOrderByName();
        assertEquals(2, commonIngredients.size());
        assertEquals("Onion", commonIngredients.get(0).getName());
        assertEquals("Tomato", commonIngredients.get(1).getName());
    }

    @Test
    void testExistsByNameIgnoreCase() {
        assertTrue(ingredientRepository.existsByNameIgnoreCase("TOMATO"));
        assertFalse(ingredientRepository.existsByNameIgnoreCase("Potato"));
    }

    @Test
    void testFindByNamesIgnoreCase() {
        List<String> names = Arrays.asList("tomato", "ONION", "potato");
        List<Ingredient> found = ingredientRepository.findByNamesIgnoreCase(names);
        assertEquals(2, found.size());
        
        List<String> foundNames = found.stream()
                .map(Ingredient::getName)
                .sorted()
                .toList();
        assertEquals(Arrays.asList("Onion", "Tomato"), foundNames);
    }

    @Test
    void testFindIngredientsForAutocomplete() {
        // Test exact match at beginning
        List<Ingredient> results = ingredientRepository.findIngredientsForAutocomplete("Tom");
        assertEquals(1, results.size());
        assertEquals("Tomato", results.get(0).getName());

        // Test partial match
        List<Ingredient> partialResults = ingredientRepository.findIngredientsForAutocomplete("ar");
        assertEquals(1, partialResults.size());
        assertEquals("Garlic", partialResults.get(0).getName());
    }

    @Test
    void testFindPopularIngredients() {
        List<Ingredient> popular = ingredientRepository.findPopularIngredients();
        assertEquals(2, popular.size());
        assertTrue(popular.stream().allMatch(Ingredient::getIsCommon));
    }

    @Test
    void testSaveAndFindById() {
        Ingredient newIngredient = new Ingredient("Carrot", "Vegetable", "piece", false);
        Ingredient saved = ingredientRepository.save(newIngredient);
        
        assertNotNull(saved.getId());
        
        Optional<Ingredient> found = ingredientRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Carrot", found.get().getName());
    }

    @Test
    void testDeleteIngredient() {
        Long tomatoId = tomato.getId();
        ingredientRepository.deleteById(tomatoId);
        
        Optional<Ingredient> deleted = ingredientRepository.findById(tomatoId);
        assertFalse(deleted.isPresent());
    }

    @Test
    void testUpdateIngredient() {
        tomato.setIsCommon(false);
        tomato.setCategory("Fruit");
        Ingredient updated = ingredientRepository.save(tomato);
        
        assertEquals("Fruit", updated.getCategory());
        assertFalse(updated.getIsCommon());
    }
}