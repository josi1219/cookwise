package cookwise.service;

import cookwise.model.MatchResult;
import cookwise.model.Recipe;
import java.util.ArrayList;
import static java.lang.Math.*;

public class RecipeMatcher {
    private IngredientCleaner cleaner;

    public RecipeMatcher() {
        this(new IngredientCleaner());
    }

    public RecipeMatcher(IngredientCleaner cleaner) {
        if (cleaner != null) {
            this.cleaner = cleaner;
        } else {
            this.cleaner = new IngredientCleaner();
        }
    }

    public ArrayList<MatchResult> match(String commaSeparatedIngredients, ArrayList<Recipe> recipes) {
        ArrayList<String> tokens = cleaner.splitCommaInput(commaSeparatedIngredients);
        return match(tokens, recipes);
    }

    public ArrayList<MatchResult> match(ArrayList<String> availableIngredients, ArrayList<Recipe> recipes) {
        ArrayList<MatchResult> results = new ArrayList<>();
        if (availableIngredients == null || recipes == null) {
            return results;
        }

        ArrayList<String> availableSet = buildUniqueNormalized(availableIngredients);
        if (availableSet.size() == 0) {
            return results;
        }

        for (Recipe recipe : recipes) {
            ArrayList<String> requiredIngredients = recipe.getIngredients();
            ArrayList<String> seenRequired = new ArrayList<>();
            ArrayList<String> missing = new ArrayList<>();
            int matchedCount = 0;

            for (String rawIngredient : requiredIngredients) {
                String normalized = cleaner.clean(rawIngredient);
                if (normalized.length() > 0 && !containsItem(seenRequired, normalized)) {
                    seenRequired.add(normalized);
                    if (containsItem(availableSet, normalized)) {
                        matchedCount++;
                    } else {
                        missing.add(cleaner.collapseSpaces(rawIngredient));
                    }
                }
            }

            if (matchedCount > 0 && seenRequired.size() > 0) {
                double coverage = calculateCoverage(matchedCount, seenRequired.size());
                results.add(new MatchResult(recipe, coverage, missing));
            }
        }

        sortDescending(results);
        return results;
    }

    public double calculateCoverage(int matchedCount, int totalRequired) {
        if (totalRequired <= 0 || matchedCount <= 0) {
            return 0.0;
        }
        double percentage = ((double) matchedCount / totalRequired) * 100.0;
        return round(percentage * 10.0) / 10.0;
    }

    private ArrayList<String> buildUniqueNormalized(ArrayList<String> items) {
        ArrayList<String> unique = new ArrayList<>();
        for (String item : items) {
            String normalized = cleaner.clean(item);
            if (normalized.length() > 0 && !containsItem(unique, normalized)) {
                unique.add(normalized);
            }
        }
        return unique;
    }

    private boolean containsItem(ArrayList<String> list, String target) {
        for (String item : list) {
            if (item.equals(target)) {
                return true;
            }
        }
        return false;
    }

    private void sortDescending(ArrayList<MatchResult> results) {
        for (int i = 0; i < results.size() - 1; i++) {
            int bestIndex = i;
            for (int j = i + 1; j < results.size(); j++) {
                MatchResult current = results.get(j);
                MatchResult best = results.get(bestIndex);
                if (current.getCoverage() > best.getCoverage()) {
                    bestIndex = j;
                } else if (current.getCoverage() == best.getCoverage()) {
                    if (current.getRecipe().getPreparationTime() < best.getRecipe().getPreparationTime()) {
                        bestIndex = j;
                    }
                }
            }
            if (bestIndex != i) {
                MatchResult temp = results.get(i);
                results.set(i, results.get(bestIndex));
                results.set(bestIndex, temp);
            }
        }
    }
}
