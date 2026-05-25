package com.mycompany.app;

import java.util.List;

/**
 * Represents a recipe with all necessary cooking information.
 */
public class Recipe {
    private String name;
    private String cuisine;
    private List<String> ingredients;
    private String instructions;
    private int cookTime;
    private String description;

    public Recipe(String name, String cuisine, List<String> ingredients, 
                  String instructions, int cookTime, String description) {
        this.name = name;
        this.cuisine = cuisine;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.cookTime = cookTime;
        this.description = description;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getCuisine() {
        return cuisine;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getCookTime() {
        return cookTime;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "Recipe{" +
                "name='" + name + '\'' +
                ", cuisine='" + cuisine + '\'' +
                ", cookTime=" + cookTime +
                '}';
    }
}
