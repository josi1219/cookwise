package cookwise.model;

import java.util.ArrayList;

public class MatchResult implements Comparable<MatchResult> {
    private final Recipe recipe;
    private final int matchedCount;
    private final int totalCount;
    private final ArrayList<String> missingIngredients;

    public MatchResult(Recipe recipe, int matchedCount, int totalCount, ArrayList<String> missingIngredients) {
        this.recipe = recipe;
        this.matchedCount = Math.max(0, matchedCount);
        this.totalCount = Math.max(0, totalCount);
        this.missingIngredients = copyList(missingIngredients);
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public int getMatchedCount() {
        return matchedCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public ArrayList<String> getMissingIngredients() {
        return copyList(missingIngredients);
    }

    public int getCoveragePercent() {
        if (totalCount == 0) {
            return 0;
        }
        return (int) Math.round((matchedCount * 100.0) / totalCount);
    }

    public boolean isComplete() {
        return totalCount > 0 && matchedCount == totalCount;
    }

    public String getSummary() {
        String text = "[" + recipe.getId() + "] " + recipe.getTitle() + " - " + getCoveragePercent() + "% match";
        text += " (" + matchedCount + "/" + totalCount + " ingredients)";
        if (isComplete()) {
            text += " - ready to cook";
        } else if (missingIngredients.size() > 0) {
            text += "\n    Missing: " + joinList(missingIngredients);
        }
        return text;
    }

    public int compareTo(MatchResult other) {
        if (other == null) {
            return -1;
        }
        if (getCoveragePercent() != other.getCoveragePercent()) {
            return other.getCoveragePercent() - getCoveragePercent();
        }
        return recipe.getTitle().compareToIgnoreCase(other.recipe.getTitle());
    }

    public String toString() {
        return getSummary();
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

    private String joinList(ArrayList<String> items) {
        String text = "";
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                text += ", ";
            }
            text += items.get(i);
        }
        return text;
    }
}
