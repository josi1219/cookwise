package cookwise.repository;

import cookwise.model.Recipe;
import java.util.ArrayList;

public class MemoryRepository implements RecipeRepository {
    private final String sourceName;
    private ArrayList<Recipe> recipes;

    public MemoryRepository() {
        this(true);
    }

    public MemoryRepository(boolean loadSamples) {
        this.sourceName = "In-Memory Recipe Store";
        this.recipes = new ArrayList<>();
        if (loadSamples) {
            seedRecipes();
        }
    }

    private void seedRecipes() {
        ArrayList<String> ing1 = new ArrayList<>();
        ing1.add("eggs");
        ing1.add("tomatoes");
        ing1.add("onions");
        ing1.add("salt");
        ArrayList<String> steps1 = new ArrayList<>();
        steps1.add("Chop the onions and tomatoes.");
        steps1.add("Saute onions and tomatoes, then scramble in beaten eggs.");
        recipes.add(new Recipe("Tomato Egg Scramble", ing1, 10, 2, steps1));

        ArrayList<String> ing2 = new ArrayList<>();
        ing2.add("pasta");
        ing2.add("garlic");
        ing2.add("butter");
        ing2.add("salt");
        ArrayList<String> steps2 = new ArrayList<>();
        steps2.add("Boil pasta in salted water until tender.");
        steps2.add("Melt butter with minced garlic and toss with pasta.");
        recipes.add(new Recipe("Garlic Butter Pasta", ing2, 15, 2, steps2));

        ArrayList<String> ing3 = new ArrayList<>();
        ing3.add("bananas");
        ing3.add("oats");
        ing3.add("eggs");
        ing3.add("milk");
        ArrayList<String> steps3 = new ArrayList<>();
        steps3.add("Mash bananas and mix with oats, eggs, and milk.");
        steps3.add("Cook spoonfuls on a warm pan until golden on both sides.");
        recipes.add(new Recipe("Banana Oat Pancakes", ing3, 15, 2, steps3));
    }

    public ArrayList<Recipe> loadAll() {
        return copyRecipes(recipes);
    }

    public void saveAll(ArrayList<Recipe> updatedRecipes) {
        this.recipes = copyRecipes(updatedRecipes);
    }

    public String getStorageName() {
        return sourceName;
    }

    private ArrayList<Recipe> copyRecipes(ArrayList<Recipe> source) {
        ArrayList<Recipe> copy = new ArrayList<>();
        if (source != null) {
            for (Recipe recipe : source) {
                copy.add(recipe);
            }
        }
        return copy;
    }
}
