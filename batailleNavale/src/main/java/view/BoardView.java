package view;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import model.BoardGame;
import model.Boat;

public class BoardView extends Pane {
    private static final Color WATER = Color.web("#cfe8f7");
    private static final Color GRID_LINE = Color.web("#8fb8d6");
    private static final Color MISS = Color.web("#4a6a82");
    private static final Color HIT = Color.RED;
    private static final Color SUNK = Color.web("#1565c0");
    private static final Color VALID_PREVIEW = Color.rgb(46, 160, 67, 0.35);
    private static final Color INVALID_PREVIEW = Color.rgb(220, 50, 50, 0.35);
    private static final Color TARGET = Color.rgb(255, 152, 0, 0.45);
    private static final Color REVEALED_BOAT = Color.rgb(255, 193, 7, 0.75);
    private static final Color REVEALED_WATER = Color.rgb(255, 255, 255, 0.55);
    private static final Color STEALTH = Color.web("#7e57c2");
    private static final Color SHIELD = Color.web("#f9a825");
    private static final Color DECOY = Color.web("#ef6c00");

    private final BoardGame board;
    private final double cellSize;
    private final boolean hideBoats;
    private final Pane boatLayer = new Pane();
    private final Pane previewLayer = new Pane();
    private final Pane shotLayer = new Pane();
    private BiConsumer<Integer, Integer> onCellClicked;
    private BiFunction<Integer, Integer, List<int[]>> targetShape;
    private Boat preview;
    private int hoverColumn = -1;
    private int hoverRow = -1;

    public BoardView(BoardGame board, double cellSize, boolean hideBoats) {
        this.board = board;
        this.cellSize = cellSize;
        this.hideBoats = hideBoats;

        setPrefSize(board.getColumns() * cellSize, board.getRows() * cellSize);
        setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        Pane waterLayer = new Pane();
        for (int column = 0; column < board.getColumns(); column++) {
            for (int row = 0; row < board.getRows(); row++) {
                Rectangle cell = new Rectangle(column * cellSize, row * cellSize, cellSize, cellSize);
                cell.setFill(WATER);
                cell.setStroke(GRID_LINE);
                waterLayer.getChildren().add(cell);
            }
        }
        previewLayer.setMouseTransparent(true);
        shotLayer.setMouseTransparent(true);
        getChildren().addAll(waterLayer, boatLayer, previewLayer, shotLayer);

        setOnMouseClicked(this::handleClick);
        setOnMouseMoved(this::handleMove);
        refresh();
    }

    public BoardGame getBoard() {
        return board;
    }

    public void setOnCellClicked(BiConsumer<Integer, Integer> action) {
        onCellClicked = action;
    }

    public void setPreview(Boat boat) {
        preview = boat;
        drawPreview();
    }

    public void setTargetShape(BiFunction<Integer, Integer, List<int[]>> shape) {
        targetShape = shape;
        drawPreview();
    }

    public void refresh() {
        boatLayer.getChildren().clear();
        for (Boat boat : board.getBoats()) {
            if (!hideBoats || boat.isSunk()) {
                boatLayer.getChildren().add(new BoatView(boat, cellSize));
            }
            if (!hideBoats && boat.getProtection() != Boat.Protection.NONE) {
                addProtection(boat);
            }
        }

        shotLayer.getChildren().clear();
        for (int column = 0; column < board.getColumns(); column++) {
            for (int row = 0; row < board.getRows(); row++) {
                Boat boat = board.getBoatAt(column, row);
                if (board.isShot(column, row)) {
                    if (boat == null) {
                        addMiss(column, row);
                    } else {
                        addHit(column, row, boat.isSunk() ? SUNK : HIT);
                    }
                } else if (hideBoats && board.isRevealed(column, row)) {
                    addSquare(shotLayer, column, row, boat == null ? REVEALED_WATER : REVEALED_BOAT);
                }
            }
        }
        drawPreview();
    }

    private void drawPreview() {
        previewLayer.getChildren().clear();
        if (preview != null) {
            Rectangle area = new Rectangle(preview.getX() * cellSize, preview.getY() * cellSize,
                    preview.getColumns() * cellSize, preview.getRows() * cellSize);
            area.setFill(board.canPlace(preview) ? VALID_PREVIEW : INVALID_PREVIEW);
            BoatView boatView = new BoatView(preview, cellSize);
            boatView.setOpacity(0.6);
            previewLayer.getChildren().addAll(area, boatView);
        }
        if (targetShape != null && board.isInside(hoverColumn, hoverRow)) {
            for (int[] cell : targetShape.apply(hoverColumn, hoverRow)) {
                addSquare(previewLayer, cell[0], cell[1], TARGET);
            }
        }
    }

    private void addProtection(Boat boat) {
        Rectangle outline = new Rectangle(boat.getX() * cellSize, boat.getY() * cellSize,
                boat.getColumns() * cellSize, boat.getRows() * cellSize);
        outline.setFill(Color.TRANSPARENT);
        outline.setStroke(protectionColor(boat.getProtection()));
        outline.setStrokeWidth(cellSize * 0.12);
        outline.setMouseTransparent(true);
        boatLayer.getChildren().add(outline);
    }

    private Color protectionColor(Boat.Protection protection) {
        switch (protection) {
            case STEALTH:
                return STEALTH;
            case SHIELD:
                return SHIELD;
            default:
                return DECOY;
        }
    }

    private void addSquare(Pane layer, int column, int row, Color color) {
        Rectangle square = new Rectangle(column * cellSize, row * cellSize, cellSize, cellSize);
        square.setFill(color);
        layer.getChildren().add(square);
    }

    private void addMiss(int column, int row) {
        Circle dot = new Circle((column + 0.5) * cellSize, (row + 0.5) * cellSize, cellSize * 0.15, MISS);
        shotLayer.getChildren().add(dot);
    }

    private void addHit(int column, int row, Color color) {
        Circle circle = new Circle((column + 0.5) * cellSize, (row + 0.5) * cellSize, cellSize * 0.28, color);
        circle.setStroke(Color.WHITE);
        circle.setStrokeWidth(cellSize * 0.05);
        shotLayer.getChildren().add(circle);
    }

    private void handleClick(MouseEvent event) {
        int column = columnAt(event);
        int row = rowAt(event);
        if (onCellClicked != null && board.isInside(column, row)) {
            onCellClicked.accept(column, row);
        }
    }

    private void handleMove(MouseEvent event) {
        int column = columnAt(event);
        int row = rowAt(event);
        if (!board.isInside(column, row) || (column == hoverColumn && row == hoverRow)) {
            return;
        }
        hoverColumn = column;
        hoverRow = row;
        if (preview != null) {
            preview.moveTo(column, row);
        }
        drawPreview();
    }

    private int columnAt(MouseEvent event) {
        return (int) Math.floor(event.getX() / cellSize);
    }

    private int rowAt(MouseEvent event) {
        return (int) Math.floor(event.getY() / cellSize);
    }
}
