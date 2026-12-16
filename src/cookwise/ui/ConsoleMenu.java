package cookwise.ui;

import cookwise.model.MatchResult;
import cookwise.model.Recipe;
import cookwise.service.IngredientCleaner;
import cookwise.service.RecipeManager;
import cookwise.service.RecipeMatcher;
import java.util.ArrayList;
import java.util.Scanner;

public class ConsoleMenu {
    private RecipeManager recipeManager;
    private RecipeMatcher matcher;
    private IngredientCleaner cleaner;
    private Scanner input;

    public ConsoleMenu(RecipeManager recipeManager, RecipeMatcher matcher, IngredientCleaner cleaner) {
        this.recipeManager = recipeManager;
        this.matcher = matcher;
        this.cleaner = cleaner;
        this.input = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=========================================");
        System.out.println("   CookWise - Recipe Matching System");
        System.out.println("   Storage: " + recipeManager.getStorageName());
        System.out.println("=========================================");

        int choice;
        do {
            displayMenu();
            choice = readMenuChoice();

            switch (choice) {
                case 1:
                    viewAllRecipes();
                    break;
                case 2:
                    viewRecipeDetails();
                    break;
                case 3:
                    searchByIngredients();
                    break;
                case 4:
                    addNewRecipe();
                    break;
                case 5:
                    System.out.println("\nUpdate recipe will be completed in the next phase.");
                    break;
                case 6:
                    System.out.println("\nDelete recipe will be completed in the next phase.");
                    break;
                case 0:
                    System.out.println("\nGoodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please choose between 0 and 6.");
            }
        } while (choice != 0);
    }

    public void displayMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. View all recipes (" + recipeManager.getRecipeCount() + ")");
        System.out.println("2. View recipe details");
        System.out.println("3. Search by available ingredients");
        System.out.println("4. Add a new recipe");
        System.out.println("5. Update a recipe [next phase]");
        System.out.println("6. Delete a recipe [next phase]");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private void viewAllRecipes() {
        ArrayList<Recipe> recipes = recipeManager.getAllRecipes();
        System.out.println("\n--- Saved Recipes ---");
        if (recipes.size() == 0) {
            System.out.println("No recipes saved yet.");
            return;
        }
        for (int i = 0; i < recipes.size(); i++) {
            System.out.println((i + 1) + ". " + recipes.get(i));
        }
    }

    private void viewRecipeDetails() {
        if (recipeManager.getRecipeCount() == 0) {
            System.out.println("\nNo recipes saved yet.");
            return;
        }
        System.out.print("\nEnter recipe ID or title: ");
        String query = input.nextLine();
        if (isBlank(query)) {
            System.out.println("Search value cannot be empty.");
            return;
        }

        Recipe recipe = recipeManager.findById(query);
        if (recipe == null) {
            recipe = recipeManager.findByTitle(query);
        }

        if (recipe == null) {
            System.out.println("Recipe not found.");
        } else {
            System.out.println();
            System.out.println(recipe.getDetails());
        }
    }

    private void addNewRecipe() {
        System.out.println("\n--- Add New Recipe ---");
        String title = readNonBlankLine("Title: ");
        if (recipeManager.findByTitle(title) != null) {
            System.out.println("A recipe with that title already exists.");
            return;
        }

        ArrayList<String> ingredients = readIngredientTokens("Ingredients (comma-separated): ");
        int prepTime = readPositiveInt("Preparation time (minutes): ");
        int servings = readPositiveInt("Servings: ");
        ArrayList<String> steps = readSteps();

        Recipe recipe = new Recipe(title, ingredients, prepTime, servings, steps);
        if (recipeManager.addRecipe(recipe)) {
            System.out.println("Added: " + recipe);
        } else {
            System.out.println("Could not add recipe. Please check your inputs.");
        }
    }

    private void searchByIngredients() {
        if (recipeManager.getRecipeCount() == 0) {
            System.out.println("\nNo recipes available to match.");
            return;
        }

        ArrayList<String> available = readIngredientTokens("\nEnter available ingredients (comma-separated): ");
        ArrayList<MatchResult> results = matcher.match(available, recipeManager.getAllRecipes());
        displayResults(results);

        if (results.size() > 0) {
            inspectMatchedRecipe(results);
        }
    }

    public void displayResults(ArrayList<MatchResult> results) {
        System.out.println("\n--- Ranked Matches ---");
        if (results.size() == 0) {
            System.out.println("No recipes matched the ingredients you entered.");
            return;
        }
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i + 1) + ". " + results.get(i));
        }
    }

    private void inspectMatchedRecipe(ArrayList<MatchResult> results) {
        System.out.print("\nEnter result number to view full recipe (or 0 to go back): ");
        while (true) {
            String raw = trimSpaces(input.nextLine());
            if (raw.equals("0") || raw.length() == 0) {
                return;
            }
            if (isDigits(raw) && raw.length() <= 9) {
                int index = Integer.parseInt(raw);
                if (index >= 1 && index <= results.size()) {
                    System.out.println();
                    System.out.println(results.get(index - 1).getRecipe().getDetails());
                    return;
                }
            }
            System.out.print("Enter a number between 1 and " + results.size() + " (or 0 to go back): ");
        }
    }

    private int readMenuChoice() {
        String raw = trimSpaces(input.nextLine());
        if (isDigits(raw) && raw.length() <= 2) {
            return Integer.parseInt(raw);
        }
        return -1;
    }

    private String readNonBlankLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine();
            if (!isBlank(value)) {
                return trimSpaces(value);
            }
            System.out.println("Input cannot be blank.");
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = trimSpaces(input.nextLine());
            if (isDigits(raw) && raw.length() <= 9) {
                int number = Integer.parseInt(raw);
                if (number >= 1) {
                    return number;
                }
            }
            System.out.println("Please enter a positive whole number.");
        }
    }

    private ArrayList<String> readIngredientTokens(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = input.nextLine();
            if (isBlank(raw)) {
                System.out.println("Please enter at least one ingredient.");
                continue;
            }

            ArrayList<String> tokens = cleaner.splitCommaInput(raw);
            boolean hasEmptyToken = false;
            for (String token : tokens) {
                if (token.length() == 0) {
                    hasEmptyToken = true;
                    break;
                }
            }

            if (hasEmptyToken || tokens.size() == 0) {
                System.out.println("Ingredient list cannot contain empty items (e.g. 'eggs, , salt').");
            } else {
                return tokens;
            }
        }
    }

    private ArrayList<String> readSteps() {
        ArrayList<String> steps = new ArrayList<>();
        System.out.println("Preparation steps (enter one per line, type 'done' to finish):");

        while (true) {
            System.out.print("  Step " + (steps.size() + 1) + ": ");
            String line = trimSpaces(input.nextLine());

            if (line.toLowerCase().equals("done")) {
                if (steps.size() > 0) {
                    return steps;
                }
                System.out.println("Please enter at least one step before finishing.");
            } else if (line.length() == 0) {
                System.out.println("Step cannot be blank.");
            } else {
                steps.add(line);
            }
        }
    }

    private boolean isDigits(String value) {
        if (value == null || value.length() == 0) {
            return false;
        }
        return value.matches("[0-9]+");
    }

    private boolean isBlank(String text) {
        if (text == null || text.length() == 0) {
            return true;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
                return false;
            }
        }
        return true;
    }

    private String trimSpaces(String text) {
        if (text == null) {
            return "";
        }
        int start = 0;
        int end = text.length() - 1;
        while (start <= end && isWhitespace(text.charAt(start))) {
            start++;
        }
        while (end >= start && isWhitespace(text.charAt(end))) {
            end--;
        }
        if (start > end) {
            return "";
        }
        return text.substring(start, end + 1);
    }

    private boolean isWhitespace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }
}
