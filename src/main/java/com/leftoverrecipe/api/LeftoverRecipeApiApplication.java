package com.leftoverrecipe.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for the Leftover Recipe API.
 * This class serves as the entry point for the application and enables
 * auto-configuration, component scanning, and configuration properties.
 */
@SpringBootApplication
public class LeftoverRecipeApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeftoverRecipeApiApplication.class, args);
    }
}