package cookwise.service;

import cookwise.model.MatchResult;
import cookwise.model.Recipe;
import java.util.ArrayList;
import java.util.Collections;

public class RecipeMatcher {
    private final IngredientCleaner cleaner;

    public RecipeMatcher() {
        this(new IngredientCleaner());
    }

    public RecipeMatcher(IngredientCleaner cleaner) {
        this.cleaner = cleaner;
    }

    public ArrayList<MatchResult> match(ArrayList<Recipe> recipes, ArrayList<String> availableIngredients) {
        ArrayList<MatchResult> results = new ArrayList<>();
        if (recipes == null) {
            return results;
        }
        ArrayList<String> available = uniqueClean(availableIngredients);
        for (Recipe recipe : recipes) {
            results.add(match(recipe, available));
        }
        Collections.sort(results);
        return results;
    }

    public ArrayList<MatchResult> match(ArrayList<Recipe> recipes, String rawIngredients) {
        return match(recipes, cleaner.splitCommaInput(rawIngredients));
    }

    public MatchResult match(Recipe recipe, ArrayList<String> availableIngredients) {
        ArrayList<String> needed = uniqueClean(recipe.getIngredients());
        ArrayList<String> available = uniqueClean(availableIngredients);
        ArrayList<String> missing = new ArrayList<>();
        int matchedCount = 0;

        for (String ingredient : needed) {
            if (contains(available, ingredient)) {
                matchedCount++;
            } else {
                missing.add(ingredient);
            }
        }
        return new MatchResult(recipe, matchedCount, needed.size(), missing);
    }

    public MatchResult getBestMatch(ArrayList<Recipe> recipes, ArrayList<String> availableIngredients) {
        ArrayList<MatchResult> results = match(recipes, availableIngredients);
        if (results.size() == 0) {
            return null;
        }
        return results.get(0);
    }

    private ArrayList<String> uniqueClean(ArrayList<String> names) {
        ArrayList<String> cleaned = new ArrayList<>();
        if (names == null) {
            return cleaned;
        }
        for (String name : names) {
            String value = cleaner.clean(name);
            if (value.length() > 0 && !contains(cleaned, value)) {
                cleaned.add(value);
            }
        }
        return cleaned;
    }

    private boolean contains(ArrayList<String> values, String target) {
        for (String value : values) {
            if (value.equals(target)) {
                return true;
            }
        }
        return false;
    }
}
