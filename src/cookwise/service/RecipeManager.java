package cookwise.service;

import cookwise.model.Recipe;
import cookwise.repository.RecipeRepository;
import java.util.ArrayList;

public class RecipeManager {
    private RecipeRepository repository;
    private ArrayList<Recipe> recipes;
    private IngredientCleaner cleaner;

    public RecipeManager(RecipeRepository repository) {
        this(repository, new IngredientCleaner());
    }

    public RecipeManager(RecipeRepository repository, IngredientCleaner cleaner) {
        this.repository = repository;
        if (cleaner != null) {
            this.cleaner = cleaner;
        } else {
            this.cleaner = new IngredientCleaner();
        }
        this.recipes = repository.loadAll();
    }

    public ArrayList<Recipe> getAllRecipes() {
        ArrayList<Recipe> copy = new ArrayList<>();
        for (Recipe recipe : recipes) {
            copy.add(recipe);
        }
        return copy;
    }

    public int getRecipeCount() {
        return recipes.size();
    }

    public String getStorageName() {
        return repository.getStorageName();
    }

    public Recipe findById(String id) {
        if (cleaner.isBlank(id)) {
            return null;
        }
        String target = cleaner.collapseSpaces(id).toLowerCase();
        for (Recipe recipe : recipes) {
            if (recipe.getId().toLowerCase().equals(target)) {
                return recipe;
            }
        }
        return null;
    }

    public Recipe findByTitle(String title) {
        if (cleaner.isBlank(title)) {
            return null;
        }
        String target = cleaner.collapseSpaces(title).toLowerCase();
        for (Recipe recipe : recipes) {
            String existingTitle = cleaner.collapseSpaces(recipe.getTitle()).toLowerCase();
            if (existingTitle.equals(target)) {
                return recipe;
            }
        }
        return null;
    }

    public boolean addRecipe(Recipe recipe) {
        if (recipe == null || cleaner.isBlank(recipe.getTitle())) {
            return false;
        }
        String normalizedTitle = cleaner.collapseSpaces(recipe.getTitle());
        if (findByTitle(normalizedTitle) != null) {
            return false;
        }
        recipe.setTitle(normalizedTitle);
        recipes.add(recipe);
        repository.saveAll(recipes);
        return true;
    }

    public boolean updateRecipe(String id, String title, ArrayList<String> ingredients, int preparationTime, int servings, ArrayList<String> steps) {
        Recipe existing = findById(id);
        if (existing == null || cleaner.isBlank(title)) {
            return false;
        }

        String normalizedTitle = cleaner.collapseSpaces(title);
        Recipe conflict = findByTitle(normalizedTitle);
        if (conflict != null && !conflict.getId().equals(existing.getId())) {
            return false;
        }

        if (!existing.updateDetails(normalizedTitle, ingredients, preparationTime, servings, steps)) {
            return false;
        }
        repository.saveAll(recipes);
        return true;
    }

    public boolean deleteRecipe(String id) {
        Recipe existing = findById(id);
        if (existing == null) {
            return false;
        }

        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId().equals(existing.getId())) {
                recipes.remove(i);
                break;
            }
        }
        repository.saveAll(recipes);
        return true;
    }
}
