package model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public class Parameter {
    private static final String DATA_FILE = "/model/package-info.json";
    private static final String DEFAULT_LANGUAGE = "fr";
    private static final JsonObject data = loadData();

    private static String language = DEFAULT_LANGUAGE;

    private Parameter() {
    }

    public static void setLanguage(String code) {
        if (!isSupported(code)) {
            throw new IllegalArgumentException("Langue non supportée : " + code);
        }
        language = code;
    }

    public static String getLanguage() {
        return language;
    }

    public static String getWord(String category, int id) {
        JsonArray items = getCategory(category);
        for (int i = 0; i < items.size(); i++) {
            JsonObject item = items.get(i).getAsJsonObject();
            int itemId = item.has("id") ? item.get("id").getAsInt() : i + 1;
            if (itemId == id) {
                JsonElement name = item.get("name");
                return name.isJsonObject() ? translate(name.getAsJsonObject()) : name.getAsString();
            }
        }
        throw new IllegalArgumentException("Aucun élément " + id + " dans " + category);
    }

    public static JsonArray getCategory(String category) {
        JsonArray items = data.getAsJsonArray(category);
        if (items == null) {
            throw new IllegalArgumentException("Catégorie inconnue : " + category);
        }
        return items;
    }

    public static int count(String category) {
        return getCategory(category).size();
    }

    public static JsonObject getGameMode(int gameMode) {
        return getItem("gameMode", gameMode);
    }

    public static JsonObject getPlayerMode(int playerMode) {
        return getItem("playerMode", playerMode);
    }

    public static String getLanguageCode(int position) {
        return getItem("language", position).get("code").getAsString();
    }

    public static String getText(String key) {
        for (JsonElement element : getCategory("text")) {
            JsonObject item = element.getAsJsonObject();
            if (item.get("key").getAsString().equals(key)) {
                return translate(item.getAsJsonObject("name"));
            }
        }
        throw new IllegalArgumentException("Texte inconnu : " + key);
    }

    private static JsonObject getItem(String category, int position) {
        JsonArray items = getCategory(category);
        if (position < 1 || position > items.size()) {
            throw new IllegalArgumentException("Élément " + position + " inconnu dans " + category);
        }
        return items.get(position - 1).getAsJsonObject();
    }

    private static String translate(JsonObject translations) {
        JsonElement word = translations.get(language);
        if (word == null) {
            word = translations.get(DEFAULT_LANGUAGE);
        }
        return word.getAsString();
    }

    private static boolean isSupported(String code) {
        for (JsonElement item : data.getAsJsonArray("language")) {
            if (item.getAsJsonObject().get("code").getAsString().equals(code)) {
                return true;
            }
        }
        return false;
    }

    private static JsonObject loadData() {
        InputStream stream = Parameter.class.getResourceAsStream(DATA_FILE);
        if (stream == null) {
            throw new IllegalStateException("Fichier introuvable : " + DATA_FILE);
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
