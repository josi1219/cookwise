package cookwise.app;

import cookwise.model.Recipe;
import cookwise.repository.FileRecipeRepository;
import cookwise.repository.MemoryRepository;
import cookwise.repository.RecipeRepository;
import cookwise.service.IngredientNormalizer;
import cookwise.service.RecipeManager;
import cookwise.ui.ConsoleUI;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--demo")) {
            runDemo();
            return;
        }

        RecipeRepository repository = new FileRecipeRepository(Path.of("recipes.csv"));
        RecipeManager manager;
        try {
            manager = new RecipeManager(repository);
        } catch (IllegalStateException e) {
            System.out.println("Storage error: " + e.getMessage());
            System.out.println("Fix the data file and start again; it has not been modified.");
            System.exit(1);
            return;
        } catch (UncheckedIOException e) {
            System.out.println("Storage error: " + e.getMessage());
            System.exit(1);
            return;
        }
        ConsoleUI menu = new ConsoleUI(manager);
        menu.run();
    }

    private static void runDemo() {
        RecipeRepository repo = new MemoryRepository(true);
        ArrayList<Recipe> recipes = repo.loadAll();

        System.out.println("Storage: " + repo.getStorageName());
        System.out.println("Loaded recipes: " + recipes.size());
        System.out.println();

        for (Recipe recipe : recipes) {
            System.out.println(recipe);
        }

        if (recipes.size() > 0) {
            System.out.println();
            System.out.println("--- Sample Recipe Details ---");
            System.out.println(recipes.get(0).getDetails());
        }

        IngredientNormalizer normalizer = new IngredientNormalizer();
        String rawInput = "  ONIONS ,   Tomatoes,  Red  Berries  ";
        ArrayList<String> tokens = normalizer.splitCommaInput(rawInput);
        ArrayList<String> normalized = normalizer.normalizeAll(tokens);

        System.out.println("--- Ingredient Cleaning Test ---");
        System.out.println("Input:  " + rawInput);
        System.out.println("Output: " + normalized);
    }
}
