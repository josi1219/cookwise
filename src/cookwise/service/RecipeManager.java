package cookwise.service;

import cookwise.model.MatchResult;
import cookwise.model.Recipe;
import cookwise.repository.RecipeRepository;
import java.util.ArrayList;

public class RecipeManager {
    private final RecipeRepository repository;
    private final IngredientMatcher matcher;
    private ArrayList<Recipe> recipes;

    public RecipeManager(RecipeRepository repository) {
        this(repository, new IngredientMatcher());
    }

    public RecipeManager(RecipeRepository repository, IngredientMatcher matcher) {
        this.repository = repository;
        this.matcher = matcher;
        this.recipes = repository.loadAll();
    }

    public ArrayList<Recipe> getAllRecipes() {
        return copyList(recipes);
    }

    public int getRecipeCount() {
        return recipes.size();
    }

    public String getStorageName() {
        return repository.getStorageName();
    }

    public Recipe findById(String id) {
        if (id == null) {
            return null;
        }
        String target = id.trim();
        for (Recipe recipe : recipes) {
            if (recipe.getId().equalsIgnoreCase(target)) {
                return recipe;
            }
        }
        return null;
    }

    public ArrayList<Recipe> searchByTitle(String keyword) {
        ArrayList<Recipe> found = new ArrayList<>();
        if (keyword == null) {
            return found;
        }
        String target = keyword.trim().toLowerCase();
        for (Recipe recipe : recipes) {
            if (recipe.getTitle().toLowerCase().contains(target)) {
                found.add(recipe);
            }
        }
        return found;
    }

    public ArrayList<MatchResult> searchByIngredients(String rawIngredients) {
        return matcher.match(recipes, rawIngredients);
    }

    public ArrayList<MatchResult> searchByIngredients(ArrayList<String> availableIngredients) {
        return matcher.match(recipes, availableIngredients);
    }

    public MatchResult getBestMatch(ArrayList<String> availableIngredients) {
        return matcher.getBestMatch(recipes, availableIngredients);
    }

    public boolean addRecipe(Recipe recipe) {
        if (recipe == null || findById(recipe.getId()) != null) {
            return false;
        }
        recipes.add(recipe);
        save();
        return true;
    }

    public boolean updateRecipe(String id, String title, ArrayList<String> ingredients, int preparationTime, int servings, ArrayList<String> steps) {
        Recipe recipe = findById(id);
        if (recipe == null) {
            return false;
        }
        if (!recipe.updateDetails(title, ingredients, preparationTime, servings, steps)) {
            return false;
        }
        save();
        return true;
    }

    public boolean deleteRecipe(String id) {
        Recipe recipe = findById(id);
        if (recipe == null) {
            return false;
        }
        recipes.remove(recipe);
        save();
        return true;
    }

    public void refresh() {
        this.recipes = repository.loadAll();
    }

    private void save() {
        repository.saveAll(recipes);
    }

    private ArrayList<Recipe> copyList(ArrayList<Recipe> source) {
        ArrayList<Recipe> copy = new ArrayList<>();
        if (source != null) {
            for (Recipe recipe : source) {
                copy.add(recipe);
            }
        }
        return copy;
    }
}
