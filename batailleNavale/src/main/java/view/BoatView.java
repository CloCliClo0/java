package view;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

import javafx.geometry.Bounds;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import model.Boat;

public class BoatView extends Pane {
    private static final String ASSETS_FOLDER = "/assets/";
    private static final Map<String, Image> images = new HashMap<>();

    private final Boat boat;
    private final double cellSize;
    private final ImageView imageView;

    public BoatView(Boat boat, double cellSize) {
        this.boat = boat;
        this.cellSize = cellSize;
        this.imageView = new ImageView(loadImage(boat.getModel().getImage()));
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        refresh();
    }

    public Boat getBoat() {
        return boat;
    }

    public void refresh() {
        double width = boat.getColumns() * cellSize;
        double height = boat.getRows() * cellSize;
        setPrefSize(width, height);

        relocate(boat.getX() * cellSize, boat.getY() * cellSize);

        imageView.setFitWidth(boat.getModel().getLength() * cellSize);
        Bounds imageSize = imageView.getLayoutBounds();
        imageView.setLayoutX((width - imageSize.getWidth()) / 2);
        imageView.setLayoutY((height - imageSize.getHeight()) / 2);
        imageView.setRotate(boat.getOrientation() == Boat.Orientation.VERTICAL ? 90 : 0);
        imageView.setOpacity(boat.isSunk() ? 0.4 : 1);
        getChildren().setAll(imageView);
    }

    private static Image loadImage(String fileName) {
        return images.computeIfAbsent(fileName, name -> {
            try (InputStream stream = BoatView.class.getResourceAsStream(ASSETS_FOLDER + name)) {
                if (stream == null) {
                    throw new IllegalStateException("Image introuvable : " + ASSETS_FOLDER + name);
                }
                return new Image(stream);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
