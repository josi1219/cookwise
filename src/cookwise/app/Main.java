package cookwise.app;

import cookwise.model.Recipe;
import cookwise.repository.MemoryRepository;
import cookwise.repository.RecipeRepository;
import cookwise.service.IngredientCleaner;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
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

        IngredientCleaner cleaner = new IngredientCleaner();
        String rawInput = "  ONIONS ,   Tomatoes,  Red  Berries  ";
        ArrayList<String> tokens = cleaner.splitCommaInput(rawInput);
        ArrayList<String> normalized = cleaner.cleanAll(tokens);

        System.out.println("--- Ingredient Cleaning Test ---");
        System.out.println("Input:  " + rawInput);
        System.out.println("Output: " + normalized);
    }
}
