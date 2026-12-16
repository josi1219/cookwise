package cookwise.repository;

import cookwise.model.Recipe;
import java.util.ArrayList;

public abstract class BaseRepository implements RecipeRepository {
    private int saveCount;
    protected String sourceName;
    protected ArrayList<Recipe> recipes;

    public BaseRepository(String sourceName) {
        this.sourceName = sourceName;
        this.recipes = new ArrayList<>();
        this.saveCount = 0;
    }

    protected abstract void seedRecipes();

    protected final ArrayList<Recipe> copyRecipes(ArrayList<Recipe> source) {
        ArrayList<Recipe> copy = new ArrayList<>();
        if (source != null) {
            for (Recipe recipe : source) {
                copy.add(recipe);
            }
        }
        return copy;
    }

    protected void recordSave() {
        saveCount++;
    }

    int getSaveCount() {
        return saveCount;
    }

    public String getStorageName() {
        return sourceName;
    }
}
