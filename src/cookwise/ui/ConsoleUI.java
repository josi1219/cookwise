package cookwise.ui;

import cookwise.model.MatchResult;
import cookwise.model.Recipe;
import cookwise.service.RecipeManager;
import java.util.ArrayList;
import java.util.Scanner;

public class ConsoleUI {
    private final RecipeManager manager;
    private final Scanner scanner;

    public ConsoleUI(RecipeManager manager) {
        this(manager, new Scanner(System.in));
    }

    public ConsoleUI(RecipeManager manager, Scanner scanner) {
        this.manager = manager;
        this.scanner = scanner;
    }

    public void run() {
        printWelcome();
        boolean running = true;
        while (running) {
            displayMenu();
            String choice = readLine("Choose an option: ");
            if (choice == null) {
                System.out.println();
                System.out.println("Input closed. Goodbye!");
                return;
            }

            switch (choice) {
                case "1":
                    listRecipes();
                    break;
                case "2":
                    showRecipeDetails();
                    break;
                case "3":
                    addRecipe();
                    break;
                case "4":
                    updateRecipe();
                    break;
                case "5":
                    deleteRecipe();
                    break;
                case "6":
                    searchByIngredients();
                    break;
                case "7":
                    searchByTitle();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Unknown option. Please choose 0-7.");
                    break;
            }
        }
        System.out.println("Goodbye!");
    }

    private void printWelcome() {
        System.out.println("========================================");
        System.out.println("  CookWise - Cook with what you have");
        System.out.println("========================================");
        System.out.println("Storage: " + manager.getStorageName());
        System.out.println("Recipes on file: " + manager.getRecipeCount());
        System.out.println();
    }

    private void displayMenu() {
        System.out.println();
        System.out.println("1) List all recipes");
        System.out.println("2) View recipe details");
        System.out.println("3) Add a recipe");
        System.out.println("4) Update a recipe");
        System.out.println("5) Delete a recipe");
        System.out.println("6) Match my ingredients");
        System.out.println("7) Search recipes by title");
        System.out.println("0) Exit");
    }

    private void listRecipes() {
        ArrayList<Recipe> recipes = manager.getAllRecipes();
        if (recipes.size() == 0) {
            System.out.println("No recipes saved yet.");
            return;
        }
        System.out.println();
        for (Recipe recipe : recipes) {
            System.out.println(recipe);
        }
    }

    private void showRecipeDetails() {
        String id = readLine("Recipe ID (e.g. R1): ");
        if (id == null) {
            return;
        }
        Recipe recipe = manager.findById(id);
        if (recipe == null) {
            System.out.println("No recipe found with ID " + id + ".");
            return;
        }
        System.out.println();
        System.out.println(recipe.getDetails());
    }

    private void addRecipe() {
        System.out.println();
        System.out.println("--- New Recipe ---");

        String title = readRequiredLine("Title: ");
        if (title == null) {
            return;
        }
        ArrayList<String> ingredients = readIngredients("Ingredients (comma separated): ");
        if (ingredients == null) {
            return;
        }
        int preparationTime = readRequiredInt("Preparation time in minutes: ");
        if (preparationTime < 0) {
            return;
        }
        int servings = readRequiredInt("Servings: ");
        if (servings < 0) {
            return;
        }
        ArrayList<String> steps = readRequiredSteps("Steps (separate each step with ';'): ");
        if (steps == null) {
            return;
        }

        Recipe recipe = new Recipe(title, ingredients, preparationTime, servings, steps);
        if (manager.addRecipe(recipe)) {
            System.out.println("Saved " + recipe.getId() + " - " + recipe.getTitle());
        } else {
            System.out.println("Could not save the recipe.");
        }
    }

    private void updateRecipe() {
        String id = readLine("Recipe ID to update: ");
        if (id == null) {
            return;
        }
        Recipe recipe = manager.findById(id);
        if (recipe == null) {
            System.out.println("No recipe found with ID " + id + ".");
            return;
        }

        System.out.println("Press Enter to keep the current value.");
        String title = readLine("Title [" + recipe.getTitle() + "]: ");
        if (title == null) {
            return;
        }
        if (title.length() == 0) {
            title = recipe.getTitle();
        }

        String ingredientInput = readLine("Ingredients [" + joinList(recipe.getIngredients()) + "]: ");
        if (ingredientInput == null) {
            return;
        }
        ArrayList<String> ingredients = recipe.getIngredients();
        if (ingredientInput.length() > 0) {
            ingredients = splitCommaInput(ingredientInput);
        }

        String prepInput = readLine("Preparation time [" + recipe.getPreparationTime() + "]: ");
        if (prepInput == null) {
            return;
        }
        int preparationTime = recipe.getPreparationTime();
        if (prepInput.length() > 0) {
            preparationTime = parsePositiveInt(prepInput);
            if (preparationTime < 0) {
                System.out.println("Preparation time must be a number of at least 1.");
                return;
            }
        }

        String servingsInput = readLine("Servings [" + recipe.getServings() + "]: ");
        if (servingsInput == null) {
            return;
        }
        int servings = recipe.getServings();
        if (servingsInput.length() > 0) {
            servings = parsePositiveInt(servingsInput);
            if (servings < 0) {
                System.out.println("Servings must be a number of at least 1.");
                return;
            }
        }

        String stepsInput = readLine("Steps [" + joinList(recipe.getSteps()) + "]: ");
        if (stepsInput == null) {
            return;
        }
        ArrayList<String> steps = recipe.getSteps();
        if (stepsInput.length() > 0) {
            steps = splitSteps(stepsInput);
        }

        if (manager.updateRecipe(recipe.getId(), title, ingredients, preparationTime, servings, steps)) {
            System.out.println("Updated " + recipe.getId() + ".");
        } else {
            System.out.println("Update failed. Check that all fields are valid.");
        }
    }

    private void deleteRecipe() {
        String id = readLine("Recipe ID to delete: ");
        if (id == null) {
            return;
        }
        Recipe recipe = manager.findById(id);
        if (recipe == null) {
            System.out.println("No recipe found with ID " + id + ".");
            return;
        }
        String confirm = readLine("Delete \"" + recipe.getTitle() + "\"? (y/n): ");
        if (confirm == null) {
            return;
        }
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }
        if (manager.deleteRecipe(recipe.getId())) {
            System.out.println("Deleted " + recipe.getId() + ".");
        } else {
            System.out.println("Could not delete the recipe.");
        }
    }

    private void searchByIngredients() {
        ArrayList<String> ingredients = readIngredients("Your ingredients (comma separated): ");
        if (ingredients == null) {
            return;
        }

        ArrayList<MatchResult> results = manager.searchByIngredients(ingredients);
        if (results.size() == 0) {
            System.out.println();
            if (manager.getRecipeCount() == 0) {
                System.out.println("No recipes saved yet. Add a recipe first.");
            } else {
                System.out.println("No stored recipe contains any of the entered ingredients. Check the spelling or add recipes to your collection.");
            }
            return;
        }
        displayResults(results);
    }

    private void displayResults(ArrayList<MatchResult> results) {
        System.out.println();
        System.out.println("--- Matches (best first) ---");
        for (MatchResult result : results) {
            System.out.println(result.getSummary());
        }

        MatchResult best = results.get(0);
        System.out.println();
        if (best.isComplete()) {
            System.out.println("You can cook \"" + best.getRecipe().getTitle() + "\" right now.");
        } else {
            System.out.println("Closest match: \"" + best.getRecipe().getTitle() + "\" at " + best.getCoverage() + "%.");
        }
    }

    private void searchByTitle() {
        String keyword = readLine("Title keyword: ");
        if (keyword == null) {
            return;
        }
        ArrayList<Recipe> found = manager.searchByTitle(keyword);
        if (found.size() == 0) {
            System.out.println("No recipes matched \"" + keyword + "\".");
            return;
        }
        System.out.println();
        for (Recipe recipe : found) {
            System.out.println(recipe);
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private String readRequiredLine(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            if (value.length() > 0) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private int readRequiredInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return -1;
            }
            int parsed = parsePositiveInt(value);
            if (parsed >= 0) {
                return parsed;
            }
            System.out.println("Enter a whole number of at least 1.");
        }
    }

    private int parsePositiveInt(String value) {
        if (value.length() == 0) {
            return -1;
        }
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                return -1;
            }
        }
        int parsed = Integer.parseInt(value);
        if (parsed < 1) {
            return -1;
        }
        return parsed;
    }

    private ArrayList<String> readIngredients(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            ArrayList<String> ingredients = splitCommaInput(value);
            if (ingredients.size() > 0) {
                return ingredients;
            }
            System.out.println("Enter at least one ingredient.");
        }
    }

    private ArrayList<String> readRequiredSteps(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            ArrayList<String> steps = splitSteps(value);
            if (steps.size() > 0) {
                return steps;
            }
            System.out.println("Enter at least one step.");
        }
    }

    private ArrayList<String> splitCommaInput(String input) {
        ArrayList<String> parts = new ArrayList<>();
        if (input == null) {
            return parts;
        }
        String current = "";
        for (int i = 0; i <= input.length(); i++) {
            if (i == input.length() || input.charAt(i) == ',') {
                String trimmed = current.trim();
                if (trimmed.length() > 0) {
                    parts.add(trimmed);
                }
                current = "";
            } else {
                current += input.charAt(i);
            }
        }
        return parts;
    }

    private ArrayList<String> splitSteps(String input) {
        ArrayList<String> parts = new ArrayList<>();
        if (input == null) {
            return parts;
        }
        String current = "";
        for (int i = 0; i <= input.length(); i++) {
            if (i == input.length() || input.charAt(i) == ';') {
                String trimmed = current.trim();
                if (trimmed.length() > 0) {
                    parts.add(trimmed);
                }
                current = "";
            } else {
                current += input.charAt(i);
            }
        }
        return parts;
    }

    private String joinList(ArrayList<String> items) {
        String text = "";
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                text += ", ";
            }
            text += items.get(i);
        }
        return text;
    }
}
