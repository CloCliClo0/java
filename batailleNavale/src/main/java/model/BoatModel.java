package model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BoatModel {
    private static final List<BoatModel> ALL = loadAll();

    private final int id;
    private final int length;
    private final int width;
    private final String image;

    private BoatModel(int id, int length, int width, String image) {
        this.id = id;
        this.length = length;
        this.width = width;
        this.image = image;
    }

    public static List<BoatModel> getAll() {
        return ALL;
    }

    public static BoatModel get(int id) {
        for (BoatModel model : ALL) {
            if (model.id == id) {
                return model;
            }
        }
        throw new IllegalArgumentException("Aucun bateau d'id " + id + " dans boatModel");
    }

    public static List<BoatModel> getFleet(int gameMode) {
        List<BoatModel> fleet = new ArrayList<>();
        JsonObject mode = Parameter.getGameMode(gameMode);
        for (JsonElement element : mode.getAsJsonArray("shipsToPlace")) {
            JsonObject ship = element.getAsJsonObject();
            BoatModel model = get(ship.get("id").getAsInt());
            for (int i = 0; i < ship.get("quantity").getAsInt(); i++) {
                fleet.add(model);
            }
        }
        return fleet;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return Parameter.getWord("boatModel", id);
    }

    public int getLength() {
        return length;
    }

    public int getWidth() {
        return width;
    }

    public String getImage() {
        return image;
    }

    private static List<BoatModel> loadAll() {
        List<BoatModel> models = new ArrayList<>();
        for (JsonElement element : Parameter.getCategory("boatModel")) {
            JsonObject item = element.getAsJsonObject();
            models.add(new BoatModel(
                    item.get("id").getAsInt(),
                    item.get("length").getAsInt(),
                    item.get("width").getAsInt(),
                    item.get("image").getAsString()));
        }
        return Collections.unmodifiableList(models);
    }
}
