package cookwise.app;

import cookwise.repository.MemoryRepository;
import cookwise.repository.RecipeRepository;
import cookwise.service.IngredientCleaner;
import cookwise.service.RecipeManager;
import cookwise.service.RecipeMatcher;
import cookwise.ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        RecipeRepository repository = new MemoryRepository(true);
        IngredientCleaner cleaner = new IngredientCleaner();
        RecipeManager manager = new RecipeManager(repository, cleaner);
        RecipeMatcher matcher = new RecipeMatcher(cleaner);

        ConsoleMenu menu = new ConsoleMenu(manager, matcher, cleaner);
        menu.start();
    }
}
