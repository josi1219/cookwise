package cookwise.model;

import java.util.ArrayList;

public class Recipe {
    public static final int MIN_PREP_TIME = 1;
    public static final int MIN_SERVINGS = 1;

    private static int nextId = 1;

    private String id;
    private String title;
    private ArrayList<String> ingredients;
    private int preparationTime;
    private int servings;
    private ArrayList<String> steps;

    public Recipe(String title, ArrayList<String> ingredients, int preparationTime, int servings, ArrayList<String> steps) {
        this(generateId(), title, ingredients, preparationTime, servings, steps);
    }

    public Recipe(String id, String title, ArrayList<String> ingredients, int preparationTime, int servings, ArrayList<String> steps) {
        this.ingredients = new ArrayList<>();
        this.steps = new ArrayList<>();

        if (!isBlank(id)) {
            this.id = id;
            trackExistingId(id);
        } else {
            this.id = generateId();
        }

        if (!setTitle(title)) {
            this.title = "Untitled Recipe";
        }
        setIngredients(ingredients);
        if (!setPreparationTime(preparationTime)) {
            this.preparationTime = MIN_PREP_TIME;
        }
        if (!setServings(servings)) {
            this.servings = MIN_SERVINGS;
        }
        setSteps(steps);
    }

    private static String generateId() {
        String newId = "R" + nextId;
        nextId++;
        return newId;
    }

    private static void trackExistingId(String existingId) {
        String value = existingId.trim();
        if (value.length() < 2) {
            return;
        }
        char first = value.charAt(0);
        if (first != 'R' && first != 'r') {
            return;
        }
        for (int i = 1; i < value.length(); i++) {
            if (value.charAt(i) < '0' || value.charAt(i) > '9') {
                return;
            }
        }
        try {
            int number = Integer.parseInt(value.substring(1));
            if (number >= nextId) {
                nextId = number + 1;
            }
        } catch (NumberFormatException e) {
            // A number too large to parse cannot collide with generated IDs.
        }
    }

    public static int getCreatedCount() {
        return nextId - 1;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public ArrayList<String> getIngredients() {
        return copyList(ingredients);
    }

    public int getPreparationTime() {
        return preparationTime;
    }

    public int getServings() {
        return servings;
    }

    public ArrayList<String> getSteps() {
        return copyList(steps);
    }

    public boolean setTitle(String title) {
        if (isBlank(title)) {
            return false;
        }
        this.title = title;
        return true;
    }

    public boolean setIngredients(ArrayList<String> ingredients) {
        ArrayList<String> cleaned = filterNonBlank(ingredients);
        if (cleaned.size() == 0) {
            return false;
        }
        this.ingredients = cleaned;
        return true;
    }

    public boolean setPreparationTime(int preparationTime) {
        if (preparationTime < MIN_PREP_TIME) {
            return false;
        }
        this.preparationTime = preparationTime;
        return true;
    }

    public boolean setServings(int servings) {
        if (servings < MIN_SERVINGS) {
            return false;
        }
        this.servings = servings;
        return true;
    }

    public boolean setSteps(ArrayList<String> steps) {
        ArrayList<String> cleaned = filterNonBlank(steps);
        if (cleaned.size() == 0) {
            return false;
        }
        this.steps = cleaned;
        return true;
    }

    public boolean updateDetails(String title, ArrayList<String> ingredients, int preparationTime, int servings, ArrayList<String> steps) {
        if (isBlank(title) || preparationTime < MIN_PREP_TIME || servings < MIN_SERVINGS) {
            return false;
        }
        ArrayList<String> validIngredients = filterNonBlank(ingredients);
        ArrayList<String> validSteps = filterNonBlank(steps);
        if (validIngredients.size() == 0 || validSteps.size() == 0) {
            return false;
        }

        this.title = title;
        this.ingredients = validIngredients;
        this.preparationTime = preparationTime;
        this.servings = servings;
        this.steps = validSteps;
        return true;
    }

    public String getDetails() {
        String text = "[" + id + "] " + title + "\n";
        text += "Prep Time: " + preparationTime + " mins | Servings: " + servings + "\n";
        text += "Ingredients:\n";
        for (int i = 0; i < ingredients.size(); i++) {
            text += "  - " + ingredients.get(i) + "\n";
        }
        text += "Steps:\n";
        for (int i = 0; i < steps.size(); i++) {
            text += "  " + (i + 1) + ". " + steps.get(i) + "\n";
        }
        return text;
    }

    public String toString() {
        return "[" + id + "] " + title + " (" + preparationTime + " mins, " + servings + " servings, " + ingredients.size() + " ingredients)";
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

    private ArrayList<String> filterNonBlank(ArrayList<String> source) {
        ArrayList<String> result = new ArrayList<>();
        if (source != null) {
            for (String item : source) {
                if (!isBlank(item)) {
                    result.add(item);
                }
            }
        }
        return result;
    }

    private boolean isBlank(String value) {
        if (value == null || value.length() == 0) {
            return true;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
                return false;
            }
        }
        return true;
    }
}
