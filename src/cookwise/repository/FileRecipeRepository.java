package cookwise.repository;

import cookwise.model.Recipe;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class FileRecipeRepository implements RecipeRepository {
    public static final String HEADER = "id,title,ingredients,preparationTime,servings,steps";

    private final Path filePath;
    private final CsvCodec codec;

    public FileRecipeRepository(Path filePath) {
        this.filePath = filePath;
        this.codec = new CsvCodec();
    }

    public Path getFilePath() {
        return filePath;
    }

    public String getStorageName() {
        return "CSV File (" + filePath + ")";
    }

    public ArrayList<Recipe> loadAll() {
        if (!Files.exists(filePath)) {
            ArrayList<Recipe> starterRecipes = new MemoryRepository(true).loadAll();
            saveAll(starterRecipes);
            return starterRecipes;
        }

        ArrayList<ArrayList<String>> records;
        try {
            records = codec.parse(readFile());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(filePath + ": " + e.getMessage(), e);
        }

        if (records.size() == 0) {
            throw new IllegalStateException(filePath + ", line 1: expected header \"" + HEADER + "\" but the file is empty");
        }
        if (!isHeader(records.get(0))) {
            throw new IllegalStateException(filePath + ", line 1: expected header \"" + HEADER + "\"");
        }

        ArrayList<Recipe> loaded = new ArrayList<>();
        for (int i = 1; i < records.size(); i++) {
            loaded.add(toRecipe(records.get(i), i + 1));
        }
        return loaded;
    }

    public void saveAll(ArrayList<Recipe> recipes) {
        StringBuilder content = new StringBuilder();
        content.append(HEADER).append("\n");
        if (recipes != null) {
            for (Recipe recipe : recipes) {
                content.append(recipe.getId()).append(',');
                content.append(codec.encodeQuoted(recipe.getTitle())).append(',');
                content.append(codec.encodeQuoted(codec.joinList(recipe.getIngredients()))).append(',');
                content.append(recipe.getPreparationTime()).append(',');
                content.append(recipe.getServings()).append(',');
                content.append(codec.encodeQuoted(codec.joinList(recipe.getSteps()))).append('\n');
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write(content.toString());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + filePath, e);
        }
    }

    private String readFile() {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            char[] buffer = new char[4096];
            int read = reader.read(buffer);
            while (read != -1) {
                content.append(buffer, 0, read);
                read = reader.read(buffer);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + filePath, e);
        }
        return content.toString();
    }

    private boolean isHeader(ArrayList<String> fields) {
        if (fields.size() != 6) {
            return false;
        }
        String joined = fields.get(0).trim() + "," + fields.get(1).trim() + "," + fields.get(2).trim() + ","
                + fields.get(3).trim() + "," + fields.get(4).trim() + "," + fields.get(5).trim();
        return joined.equals(HEADER);
    }

    private Recipe toRecipe(ArrayList<String> fields, int recordNumber) {
        if (fields.size() != 6) {
            throw storageError(recordNumber, "expected 6 fields but found " + fields.size());
        }

        String id = fields.get(0).trim();
        if (id.length() == 0) {
            throw storageError(recordNumber, "id must not be blank");
        }

        String title = fields.get(1).trim();
        if (title.length() == 0) {
            throw storageError(recordNumber, "title must not be blank");
        }

        ArrayList<String> ingredients = cleanItems(codec.splitList(fields.get(2)));
        if (ingredients.size() == 0) {
            throw storageError(recordNumber, "ingredients must contain at least one item");
        }

        int preparationTime = parsePositiveInt(fields.get(3), "preparationTime", recordNumber);
        int servings = parsePositiveInt(fields.get(4), "servings", recordNumber);

        ArrayList<String> steps = cleanItems(codec.splitList(fields.get(5)));
        if (steps.size() == 0) {
            throw storageError(recordNumber, "steps must contain at least one item");
        }

        return new Recipe(id, title, ingredients, preparationTime, servings, steps);
    }

    private int parsePositiveInt(String raw, String fieldName, int recordNumber) {
        String value = raw.trim();
        if (value.length() == 0) {
            throw storageError(recordNumber, fieldName + " must be a positive integer but was blank");
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                throw storageError(recordNumber, fieldName + " must be a positive integer but was \"" + value + "\"");
            }
        }
        int parsed;
        try {
            parsed = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw storageError(recordNumber, fieldName + " is out of range: \"" + value + "\"");
        }
        if (parsed < 1) {
            throw storageError(recordNumber, fieldName + " must be a positive integer but was \"" + value + "\"");
        }
        return parsed;
    }

    private ArrayList<String> cleanItems(ArrayList<String> items) {
        ArrayList<String> cleaned = new ArrayList<>();
        for (String item : items) {
            String trimmed = item.trim();
            if (trimmed.length() > 0) {
                cleaned.add(trimmed);
            }
        }
        return cleaned;
    }

    private IllegalStateException storageError(int recordNumber, String message) {
        return new IllegalStateException(filePath + ", record " + recordNumber + ": " + message);
    }
}
