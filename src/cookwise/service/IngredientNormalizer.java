package cookwise.service;

import java.util.ArrayList;

public class IngredientNormalizer {

    public String normalize(String name) {
        if (isBlank(name)) {
            return "";
        }
        String collapsed = collapseSpaces(name).toLowerCase();
        return toSingular(collapsed);
    }

    public ArrayList<String> normalizeAll(ArrayList<String> names) {
        ArrayList<String> cleaned = new ArrayList<>();
        if (names != null) {
            for (String name : names) {
                String value = normalize(name);
                if (value.length() > 0) {
                    cleaned.add(value);
                }
            }
        }
        return cleaned;
    }

    public String[] normalizeAll(String[] names) {
        if (names == null) {
            return new String[0];
        }
        String[] cleaned = new String[names.length];
        for (int i = 0; i < names.length; i++) {
            cleaned[i] = normalize(names[i]);
        }
        return cleaned;
    }

    public ArrayList<String> splitCommaInput(String input) {
        ArrayList<String> tokens = new ArrayList<>();
        if (input == null || input.length() == 0) {
            return tokens;
        }

        int start = 0;
        for (int i = 0; i <= input.length(); i++) {
            if (i == input.length() || input.charAt(i) == ',') {
                String part = input.substring(start, i);
                tokens.add(collapseSpaces(part));
                start = i + 1;
            }
        }
        return tokens;
    }

    boolean isBlank(String text) {
        if (text == null || text.length() == 0) {
            return true;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
                return false;
            }
        }
        return true;
    }

    private String collapseSpaces(String text) {
        String result = "";
        boolean pendingSpace = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                if (result.length() > 0) {
                    pendingSpace = true;
                }
            } else {
                if (pendingSpace) {
                    result += " ";
                    pendingSpace = false;
                }
                result += c;
            }
        }
        return result;
    }

    private String toSingular(String text) {
        int lastSpace = -1;
        for (int i = text.length() - 1; i >= 0; i--) {
            if (text.charAt(i) == ' ') {
                lastSpace = i;
                break;
            }
        }

        String prefix = "";
        String word = text;
        if (lastSpace != -1) {
            prefix = text.substring(0, lastSpace + 1);
            word = text.substring(lastSpace + 1, text.length());
        }

        int len = word.length();
        if (len > 4 && word.substring(len - 3, len).equals("ies")) {
            return prefix + word.substring(0, len - 3) + "y";
        }
        if (len > 4 && (endsWith(word, "shes") || endsWith(word, "ches") || endsWith(word, "xes") || endsWith(word, "oes"))) {
            return prefix + word.substring(0, len - 2);
        }
        if (len > 3 && word.charAt(len - 1) == 's' && !endsWith(word, "ss") && !endsWith(word, "us") && !endsWith(word, "is")) {
            return prefix + word.substring(0, len - 1);
        }
        return text;
    }

    private boolean endsWith(String word, String suffix) {
        if (word.length() < suffix.length()) {
            return false;
        }
        return word.substring(word.length() - suffix.length(), word.length()).equals(suffix);
    }
}
