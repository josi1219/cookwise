package cookwise.repository;

import cookwise.model.Recipe;
import java.util.ArrayList;

public interface RecipeRepository {
    ArrayList<Recipe> loadAll();
    void saveAll(ArrayList<Recipe> recipes);
    String getStorageName();
}
