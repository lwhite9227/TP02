package com.mycompany.app;

import java.io.*;
import java.util.*;

/**
 * Manages recipe data, selection logic, and persistence of last cuisine.
 */
public class RecipeManager {
    private List<Recipe> recipes;
    private String lastCuisine;
    private final String LAST_CUISINE_FILE = "last_cuisine.txt";

    public RecipeManager() {
        this.recipes = new ArrayList<>();
        loadRecipes();
        loadLastCuisine();
    }

    /**
     * Loads all recipes into memory, organized by cuisine.
     */
    private void loadRecipes() {
        // Hispanic cuisine
        recipes.add(new Recipe(
            "Tacos al Pastor",
            "Hispanic",
            Arrays.asList("Pork", "Pineapple", "Chiles", "Tortillas", "Onion", "Cilantro"),
            "Season pork with spices, cook on vertical spit, serve with tortillas",
            30,
            "Delicious Mexican street tacos with marinated pork and pineapple"
        ));

        recipes.add(new Recipe(
            "Chiles Rellenos",
            "Hispanic",
            Arrays.asList("Poblano Peppers", "Cheese", "Eggs", "Tomato Sauce", "Onion"),
            "Roast peppers, stuff with cheese, dip in egg batter, bake with sauce",
            45,
            "Roasted poblano peppers stuffed with melted cheese and served in tomato sauce"
        ));

        recipes.add(new Recipe(
            "Enchiladas Verdes",
            "Hispanic",
            Arrays.asList("Chicken", "Green Salsa", "Tortillas", "Sour Cream", "Cheese"),
            "Roll tortillas with chicken, cover with green salsa, bake until bubbly",
            40,
            "Chicken-filled tortillas smothered in tangy green salsa"
        ));

        // Italian cuisine
        recipes.add(new Recipe(
            "Pasta Carbonara",
            "Italian",
            Arrays.asList("Pasta", "Eggs", "Guanciale", "Pecorino Romano", "Black Pepper"),
            "Cook pasta, mix with egg mixture and crispy guanciale, finish with cheese",
            25,
            "Classic Roman pasta with creamy egg sauce and crispy pork"
        ));

        recipes.add(new Recipe(
            "Risotto Milanese",
            "Italian",
            Arrays.asList("Arborio Rice", "Saffron", "Broth", "Butter", "Parmesan", "Onion"),
            "Toast rice, add warm broth gradually while stirring, finish with butter and cheese",
            35,
            "Creamy saffron-infused rice dish from Milan"
        ));

        recipes.add(new Recipe(
            "Lasagna Bolognese",
            "Italian",
            Arrays.asList("Pasta Sheets", "Ground Beef", "Tomato", "Bechamel", "Parmesan"),
            "Layer pasta sheets with bolognese sauce and béchamel, bake until golden",
            90,
            "Layered pasta with rich meat sauce and creamy béchamel"
        ));

        // American cuisine
        recipes.add(new Recipe(
            "Grilled Hamburger",
            "American",
            Arrays.asList("Ground Beef", "Buns", "Lettuce", "Tomato", "Onion", "Cheese"),
            "Form patties, grill over high heat, toast buns, assemble with toppings",
            20,
            "Classic American cheeseburger with fresh toppings"
        ));

        recipes.add(new Recipe(
            "Mac and Cheese",
            "American",
            Arrays.asList("Pasta", "Cheddar Cheese", "Milk", "Butter", "Flour"),
            "Cook pasta, make cheese sauce, combine and bake until golden",
            35,
            "Creamy pasta with sharp cheddar cheese, comfort food classic"
        ));

        recipes.add(new Recipe(
            "BBQ Ribs",
            "American",
            Arrays.asList("Pork Ribs", "BBQ Sauce", "Brown Sugar", "Paprika", "Garlic"),
            "Rub with spice blend, slow-bake at low heat, finish with sauce",
            180,
            "Tender, smoky ribs glazed with homemade BBQ sauce"
        ));

        // Asian cuisine
        recipes.add(new Recipe(
            "Pad Thai",
            "Asian",
            Arrays.asList("Rice Noodles", "Shrimp", "Eggs", "Bean Sprouts", "Peanuts", "Fish Sauce"),
            "Stir-fry noodles with shrimp, eggs, and vegetables, finish with peanuts",
            25,
            "Thai stir-fried noodles with shrimp and peanuts"
        ));

        recipes.add(new Recipe(
            "Chicken Teriyaki",
            "Asian",
            Arrays.asList("Chicken Breast", "Soy Sauce", "Ginger", "Garlic", "Mirin", "Rice"),
            "Grill chicken, glaze with teriyaki sauce, serve over steamed rice",
            30,
            "Japanese glazed chicken with sweet and savory sauce"
        ));

        recipes.add(new Recipe(
            "Beef and Broccoli",
            "Asian",
            Arrays.asList("Beef", "Broccoli", "Garlic", "Ginger", "Soy Sauce", "Rice"),
            "Stir-fry beef and broccoli in garlic-ginger sauce, serve over rice",
            20,
            "Quick Chinese stir-fry with tender beef and crispy broccoli"
        ));

        // French cuisine
        recipes.add(new Recipe(
            "Coq au Vin",
            "French",
            Arrays.asList("Chicken", "Red Wine", "Pearl Onions", "Mushrooms", "Bacon", "Garlic"),
            "Brown chicken and bacon, braise in wine with vegetables for 90 minutes",
            120,
            "Braised chicken in rich red wine sauce with pearl onions and mushrooms"
        ));

        recipes.add(new Recipe(
            "Beef Bourguignon",
            "French",
            Arrays.asList("Beef Chuck", "Red Wine", "Pearl Onions", "Mushrooms", "Carrots"),
            "Brown beef, braise in wine with vegetables until tender",
            180,
            "Classic French beef stew with wine and root vegetables"
        ));
    }

    /**
     * Gets a random recipe, optionally excluding a specific cuisine.
     * @param ignoreRules If true, any cuisine can be selected
     * @return A randomly selected recipe
     */
    public Recipe getRandomRecipe(boolean ignoreRules) {
        List<Recipe> validRecipes = new ArrayList<>(recipes);

        // If rules apply and there's a last cuisine, exclude it
        if (!ignoreRules && lastCuisine != null && !lastCuisine.isEmpty()) {
            validRecipes.removeIf(recipe -> recipe.getCuisine().equals(lastCuisine));
        }

        if (validRecipes.isEmpty()) {
            return recipes.get(new Random().nextInt(recipes.size()));
        }

        Random random = new Random();
        return validRecipes.get(random.nextInt(validRecipes.size()));
    }

    /**
     * Saves the selected cuisine as the last chosen cuisine.
     * @param cuisine The cuisine to save
     */
    public void saveLastCuisine(String cuisine) {
        this.lastCuisine = cuisine;
        try (PrintWriter writer = new PrintWriter(new FileWriter(LAST_CUISINE_FILE))) {
            writer.println(cuisine);
        } catch (IOException e) {
            System.err.println("Error saving last cuisine: " + e.getMessage());
        }
    }

    /**
     * Loads the last chosen cuisine from file.
     */
    private void loadLastCuisine() {
        try (BufferedReader reader = new BufferedReader(new FileReader(LAST_CUISINE_FILE))) {
            this.lastCuisine = reader.readLine();
        } catch (FileNotFoundException e) {
            this.lastCuisine = null;
        } catch (IOException e) {
            System.err.println("Error loading last cuisine: " + e.getMessage());
        }
    }

    /**
     * Gets the last chosen cuisine.
     * @return The last cuisine, or null if none saved
     */
    public String getLastCuisine() {
        return lastCuisine;
    }

    /**
     * Gets all available cuisines.
     * @return List of unique cuisines
     */
    public List<String> getAvailableCuisines() {
        Set<String> cuisines = new HashSet<>();
        for (Recipe recipe : recipes) {
            cuisines.add(recipe.getCuisine());
        }
        return new ArrayList<>(cuisines);
    }

    /**
     * Gets all recipes from a specific cuisine.
     * @param cuisine The cuisine to filter by
     * @return List of recipes from the specified cuisine
     */
    public List<Recipe> getRecipesByCuisine(String cuisine) {
        List<Recipe> result = new ArrayList<>();
        for (Recipe recipe : recipes) {
            if (recipe.getCuisine().equals(cuisine)) {
                result.add(recipe);
            }
        }
        return result;
    }
}
