package cookwise.model;

import java.util.ArrayList;

public class MatchResult {
    private Recipe recipe;
    private double coverage;
    private ArrayList<String> missingIngredients;

    public MatchResult(Recipe recipe, double coverage, ArrayList<String> missingIngredients) {
        this.recipe = recipe;
        if (coverage < 0.0) {
            this.coverage = 0.0;
        } else if (coverage > 100.0) {
            this.coverage = 100.0;
        } else {
            this.coverage = coverage;
        }
        this.missingIngredients = copyList(missingIngredients);
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public double getCoverage() {
        return coverage;
    }

    public ArrayList<String> getMissingIngredients() {
        return copyList(missingIngredients);
    }

    public String toString() {
        String missingText = "None";
        if (missingIngredients.size() > 0) {
            missingText = "";
            for (int i = 0; i < missingIngredients.size(); i++) {
                if (i > 0) {
                    missingText += ", ";
                }
                missingText += missingIngredients.get(i);
            }
        }
        return "[" + recipe.getId() + "] " + recipe.getTitle()
                + " - " + coverage + "% match"
                + " (" + recipe.getPreparationTime() + " mins, "
                + recipe.getServings() + " servings)"
                + " | Missing: " + missingText;
    }

    private ArrayList<String> copyList(ArrayList<String> source) {
        ArrayList<String> copy = new ArrayList<>();
        if (source != null) {
            for (String item : source) {
                copy.add(item);
            }
        }
        return copy;
    }
}
