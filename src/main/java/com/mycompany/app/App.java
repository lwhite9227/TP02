/*----------------------------------------------------------------------------------------
 * Copyright (c) Microsoft Corporation. All rights reserved.
 * Licensed under the MIT License. See LICENSE in the project root for license information.
 *---------------------------------------------------------------------------------------*/

package com.mycompany.app;

import java.awt.GraphicsEnvironment;
import java.util.Scanner;

import javax.swing.SwingUtilities;

/**
 * Smart Meal Selector - A dinner randomizer app for families.
 * Helps decide what to cook by selecting recipes randomly from categorized cuisines.
 */
public class App {
    private static RecipeManager recipeManager;
    private static Scanner scanner;
    private static Recipe currentRecipe;
    private static boolean ignoreRules = false;

    public static void main(String[] args) {
        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> new MealSelectorFrame(new RecipeManager()).setVisible(true));
            return;
        }

        runConsoleMode();
    }

    private static void runConsoleMode() {
        recipeManager = new RecipeManager();
        scanner = new Scanner(System.in);

        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║     Welcome to Smart Meal Selector     ║");
        System.out.println("║   Your Dinner Randomizer for Tonight   ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        boolean running = true;
        while (running) {
            displayMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice.toLowerCase()) {
                case "1":
                case "randomize":
                    randomizeDinner();
                    break;
                case "2":
                case "cuisines":
                    displayAvailableCuisines();
                    break;
                case "3":
                case "exit":
                case "quit":
                    running = false;
                    System.out.println("\nThank you for using Smart Meal Selector. Enjoy your dinner!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.\n");
            }
        }

        scanner.close();
    }

    /**
     * Displays the main menu options.
     */
    private static void displayMainMenu() {
        System.out.println("─────────────────────────────────────");
        System.out.println("What would you like to do?");
        System.out.println("  1. Randomize Dinner");
        System.out.println("  2. View Available Cuisines");
        System.out.println("  3. Exit");
        System.out.println("─────────────────────────────────────");
        System.out.print("Enter your choice (1-3): ");
    }

    /**
     * Main flow for selecting a random dinner.
     */
    private static void randomizeDinner() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║       🎲 Randomizing Your Dinner...    ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        String lastCuisine = recipeManager.getLastCuisine();
        if (lastCuisine != null) {
            System.out.println("📌 Last night's cuisine: " + lastCuisine);
            System.out.println("   (This cuisine will be avoided unless you choose to ignore rules)\n");
        }

        ignoreRules = false;
        currentRecipe = recipeManager.getRandomRecipe(ignoreRules);
        displayRecipe();

        boolean validating = true;
        while (validating) {
            System.out.println("\n─────────────────────────────────────");
            System.out.println("What would you like to do?");
            System.out.println("  1. Accept This Recipe");
            System.out.println("  2. Reroll (Get a different dish)");
            System.out.println("  3. Ignore Rules (Allow any cuisine)");
            System.out.println("  4. Back to Main Menu");
            System.out.println("─────────────────────────────────────");
            System.out.print("Enter your choice (1-4): ");

            String choice = scanner.nextLine().trim();

            switch (choice.toLowerCase()) {
                case "1":
                case "accept":
                    acceptRecipe();
                    validating = false;
                    break;
                case "2":
                case "reroll":
                    System.out.println("\nGetting you a new option...\n");
                    currentRecipe = recipeManager.getRandomRecipe(ignoreRules);
                    displayRecipe();
                    break;
                case "3":
                case "ignore":
                    ignoreRules = true;
                    System.out.println("\n⚠️  Rules disabled! Getting a random recipe from any cuisine...\n");
                    currentRecipe = recipeManager.getRandomRecipe(true);
                    displayRecipe();
                    break;
                case "4":
                case "back":
                    System.out.println("\nReturning to main menu...\n");
                    validating = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Displays the complete recipe details.
     */
    private static void displayRecipe() {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║            🍽️  YOUR DINNER PICK         ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        System.out.println("📍 Cuisine: " + currentRecipe.getCuisine());
        System.out.println("🍴 Dish: " + currentRecipe.getName());
        System.out.println("⏱️  Cook Time: " + currentRecipe.getCookTime() + " minutes");
        System.out.println("\n📝 Description:");
        System.out.println("   " + currentRecipe.getDescription());

        System.out.println("\n🥘 Ingredients:");
        int i = 1;
        for (String ingredient : currentRecipe.getIngredients()) {
            System.out.println("   " + i + ". " + ingredient);
            i++;
        }

        System.out.println("\n📖 Instructions:");
        System.out.println("   " + currentRecipe.getInstructions());
    }

    /**
     * Confirms the recipe selection and saves the cuisine.
     */
    private static void acceptRecipe() {
        System.out.println("\n✅ Recipe selected!");
        recipeManager.saveLastCuisine(currentRecipe.getCuisine());
        System.out.println("💾 Your selection has been saved for next time.\n");
    }

    /**
     * Displays all available cuisines and their recipe counts.
     */
    private static void displayAvailableCuisines() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║        🌍 Available Cuisines           ║");
        System.out.println("╚════════════════════════════════════════╝\n");

        java.util.List<String> cuisines = recipeManager.getAvailableCuisines();
        for (String cuisine : cuisines) {
            int count = recipeManager.getRecipesByCuisine(cuisine).size();
            System.out.println("  • " + cuisine + " (" + count + " recipes)");
        }

        System.out.println();
    }
}
