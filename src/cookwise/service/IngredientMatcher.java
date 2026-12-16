package cookwise.service;

import cookwise.model.MatchResult;
import cookwise.model.Recipe;
import java.util.ArrayList;
import java.util.Collections;

public class IngredientMatcher {
    private final IngredientNormalizer normalizer;

    public IngredientMatcher() {
        this(new IngredientNormalizer());
    }

    public IngredientMatcher(IngredientNormalizer normalizer) {
        this.normalizer = normalizer;
    }

    public ArrayList<MatchResult> match(ArrayList<Recipe> recipes, String rawIngredients) {
        return match(recipes, normalizer.splitCommaInput(rawIngredients));
    }

    public ArrayList<MatchResult> match(ArrayList<Recipe> recipes, ArrayList<String> availableIngredients) {
        ArrayList<MatchResult> results = new ArrayList<>();
        if (recipes == null) {
            return results;
        }
        ArrayList<String> available = uniqueNormalized(availableIngredients);
        for (Recipe recipe : recipes) {
            MatchResult result = match(recipe, available);
            if (result.getMatchedCount() > 0) {
                results.add(result);
            }
        }
        Collections.sort(results);
        return results;
    }

    public MatchResult match(Recipe recipe, ArrayList<String> availableIngredients) {
        ArrayList<String> needed = uniqueNormalized(recipe.getIngredients());
        ArrayList<String> available = uniqueNormalized(availableIngredients);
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

    public int calculateCoverage(Recipe recipe, ArrayList<String> availableIngredients) {
        return match(recipe, availableIngredients).getCoverage();
    }

    public MatchResult getBestMatch(ArrayList<Recipe> recipes, ArrayList<String> availableIngredients) {
        ArrayList<MatchResult> results = match(recipes, availableIngredients);
        if (results.size() == 0) {
            return null;
        }
        return results.get(0);
    }

    private ArrayList<String> uniqueNormalized(ArrayList<String> names) {
        ArrayList<String> cleaned = new ArrayList<>();
        if (names == null) {
            return cleaned;
        }
        for (String name : names) {
            String value = normalizer.normalize(name);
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
