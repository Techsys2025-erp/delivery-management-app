package uae.synergia.delivery_techsys.data.remote;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * One row returned by the backend, read with the same getters the old JDBC code used on
 * ResultSet, so the column-to-entity mapping stays line-for-line the same.
 */
public final class ApiRow {

    private final JsonObject json;

    public ApiRow(JsonObject json) {
        this.json = json;
    }

    public static List<ApiRow> list(JsonArray array) {
        List<ApiRow> rows = new ArrayList<>();
        if (array != null)
            for (JsonElement e : array)
                if (e != null && e.isJsonObject())
                    rows.add(new ApiRow(e.getAsJsonObject()));
        return rows;
    }

    /** Like ResultSet.getString(): null for SQL NULL or a missing column. */
    public String getString(String column) {
        JsonElement e = json.get(column);
        return e == null || e.isJsonNull() ? null : e.getAsString();
    }

    /** Like ResultSet.getInt(): 0 for SQL NULL. */
    public int getInt(String column) {
        String s = getString(column);
        if (s == null || s.trim().isEmpty())
            return 0;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException ex) {
            try {
                return (int) Double.parseDouble(s.trim());
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
    }

    /** Like ResultSet.getBoolean(): false for SQL NULL. */
    public boolean getBoolean(String column) {
        JsonElement e = json.get(column);
        if (e == null || e.isJsonNull())
            return false;
        if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean())
            return e.getAsBoolean();
        String s = e.getAsString().trim();
        return s.equals("1") || s.equalsIgnoreCase("true");
    }
}
