package cookwise.repository;

import java.util.ArrayList;

public class CsvCodec {

    public String encodeQuoted(String value) {
        String text = value == null ? "" : value;
        String escaped = "";
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                escaped += "\"\"";
            } else {
                escaped += c;
            }
        }
        return "\"" + escaped + "\"";
    }

    public ArrayList<ArrayList<String>> parse(String text) {
        ArrayList<ArrayList<String>> records = new ArrayList<>();
        if (text == null || text.length() == 0) {
            return records;
        }

        ArrayList<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean afterQuote = false;
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            int recordNumber = records.size() + 1;

            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        field.append('"');
                        i += 2;
                        continue;
                    }
                    inQuotes = false;
                    afterQuote = true;
                    i++;
                    continue;
                }
                field.append(c);
                i++;
                continue;
            }

            if (afterQuote && c != ',' && c != '\n' && c != '\r') {
                throw new IllegalArgumentException("unexpected character after closing quotation mark in record " + recordNumber);
            }

            if (c == '"') {
                if (field.length() > 0) {
                    throw new IllegalArgumentException("unexpected quotation mark in record " + recordNumber);
                }
                inQuotes = true;
                afterQuote = false;
                i++;
                continue;
            }

            if (c == ',') {
                fields.add(field.toString());
                field.setLength(0);
                afterQuote = false;
                i++;
                continue;
            }

            if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                i++;
                if (afterQuote || field.length() > 0 || fields.size() > 0) {
                    fields.add(field.toString());
                    field.setLength(0);
                    afterQuote = false;
                    records.add(fields);
                    fields = new ArrayList<>();
                }
                continue;
            }

            field.append(c);
            i++;
        }

        if (inQuotes) {
            throw new IllegalArgumentException("unterminated quoted field in record " + (records.size() + 1));
        }
        if (afterQuote || field.length() > 0 || fields.size() > 0) {
            fields.add(field.toString());
            records.add(fields);
        }
        return records;
    }

    public String joinList(ArrayList<String> items) {
        String text = "";
        if (items == null) {
            return text;
        }
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                text += ";";
            }
            text += escapeItem(items.get(i));
        }
        return text;
    }

    public ArrayList<String> splitList(String text) {
        ArrayList<String> items = new ArrayList<>();
        if (text == null || text.length() == 0) {
            return items;
        }
        String current = "";
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                current += text.charAt(i + 1);
                i += 2;
                continue;
            }
            if (c == ';') {
                items.add(current);
                current = "";
                i++;
                continue;
            }
            current += c;
            i++;
        }
        items.add(current);
        return items;
    }

    private String escapeItem(String item) {
        String text = item == null ? "" : item;
        String escaped = "";
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' || c == ';') {
                escaped += "\\";
            }
            escaped += c;
        }
        return escaped;
    }
}
