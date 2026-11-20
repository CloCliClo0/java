package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class BoardGame {
    public enum ShotResult { MISS, HIT, SUNK, BLOCKED, ALREADY_SHOT }

    private static final int MAX_PLACEMENT_ATTEMPTS = 10000;

    private final int columns;
    private final int rows;
    private final boolean[][] shots;
    private final boolean[][] revealed;
    private final List<Boat> boats = new ArrayList<>();

    public BoardGame(int gameMode) {
        this(boardSize(gameMode, "gameBoardLength"), boardSize(gameMode, "gameBoardWidth"));
    }

    public BoardGame(int columns, int rows) {
        this.columns = columns;
        this.rows = rows;
        this.shots = new boolean[columns][rows];
        this.revealed = new boolean[columns][rows];
    }

    public int getColumns() {
        return columns;
    }

    public int getRows() {
        return rows;
    }

    public List<Boat> getBoats() {
        return Collections.unmodifiableList(boats);
    }

    public boolean isInside(int column, int row) {
        return column >= 0 && column < columns && row >= 0 && row < rows;
    }

    public boolean canPlace(Boat boat) {
        if (!boat.fitsIn(columns, rows)) {
            return false;
        }
        for (Boat other : boats) {
            if (other != boat && other.overlaps(boat)) {
                return false;
            }
        }
        return true;
    }

    public boolean place(Boat boat) {
        if (boats.contains(boat) || !canPlace(boat)) {
            return false;
        }
        boats.add(boat);
        return true;
    }

    public void placeRandomly(List<BoatModel> fleet, Random random) {
        boats.clear();
        for (BoatModel model : fleet) {
            boats.add(randomBoat(model, random));
        }
    }

    public Boat getBoatAt(int column, int row) {
        for (Boat boat : boats) {
            if (boat.occupies(column, row)) {
                return boat;
            }
        }
        return null;
    }

    public boolean isShot(int column, int row) {
        return shots[column][row];
    }

    public ShotResult shoot(int column, int row) {
        if (!isInside(column, row)) {
            throw new IllegalArgumentException("Case hors de la grille : " + column + ", " + row);
        }
        if (shots[column][row]) {
            return ShotResult.ALREADY_SHOT;
        }
        Boat boat = getBoatAt(column, row);
        if (boat == null) {
            shots[column][row] = true;
            return ShotResult.MISS;
        }
        switch (boat.getProtection()) {
            case STEALTH:
                return ShotResult.MISS;
            case DECOY:
                return ShotResult.BLOCKED;
            case SHIELD:
                boat.setProtection(Boat.Protection.NONE);
                return ShotResult.BLOCKED;
            default:
                break;
        }
        shots[column][row] = true;
        boat.hit(column, row);
        return boat.isSunk() ? ShotResult.SUNK : ShotResult.HIT;
    }

    public boolean isRevealed(int column, int row) {
        return revealed[column][row];
    }

    public void reveal(int column, int row) {
        revealed[column][row] = true;
    }

    public List<int[]> getFreeCells() {
        List<int[]> cells = new ArrayList<>();
        for (int column = 0; column < columns; column++) {
            for (int row = 0; row < rows; row++) {
                if (!shots[column][row]) {
                    cells.add(new int[] {column, row});
                }
            }
        }
        return cells;
    }

    public List<int[]> getHittableCells() {
        List<int[]> cells = new ArrayList<>();
        for (int[] cell : getFreeCells()) {
            Boat boat = getBoatAt(cell[0], cell[1]);
            if (boat != null && !boat.isSunk() && boat.getProtection() != Boat.Protection.STEALTH) {
                cells.add(cell);
            }
        }
        return cells;
    }

    public List<int[]> square(int column, int row, int size) {
        int left = clamp(column - size / 2, columns - size);
        int top = clamp(row - size / 2, rows - size);
        List<int[]> cells = new ArrayList<>();
        for (int c = left; c < left + size; c++) {
            for (int r = top; r < top + size; r++) {
                if (isInside(c, r)) {
                    cells.add(new int[] {c, r});
                }
            }
        }
        return cells;
    }

    public List<int[]> line(int column, int row, int size, Boat.Orientation orientation) {
        boolean horizontal = orientation == Boat.Orientation.HORIZONTAL;
        int start = horizontal ? clamp(column, columns - size) : clamp(row, rows - size);
        List<int[]> cells = new ArrayList<>();
        for (int i = start; i < start + size; i++) {
            int[] cell = horizontal ? new int[] {i, row} : new int[] {column, i};
            if (isInside(cell[0], cell[1])) {
                cells.add(cell);
            }
        }
        return cells;
    }

    public boolean hasAfloat(int boatModelId) {
        for (Boat boat : boats) {
            if (boat.getModel().getId() == boatModelId && !boat.isSunk()) {
                return true;
            }
        }
        return false;
    }

    public void protect(int boatModelId, Boat.Protection protection) {
        for (Boat boat : boats) {
            if (boat.getModel().getId() == boatModelId && !boat.isSunk()) {
                boat.setProtection(protection);
            }
        }
    }

    public void endTemporaryProtections() {
        for (Boat boat : boats) {
            if (boat.getProtection() == Boat.Protection.STEALTH || boat.getProtection() == Boat.Protection.DECOY) {
                boat.setProtection(Boat.Protection.NONE);
            }
        }
    }

    public boolean repair(int column, int row) {
        if (!isInside(column, row) || !shots[column][row]) {
            return false;
        }
        Boat boat = getBoatAt(column, row);
        if (boat == null || !boat.repair(column, row)) {
            return false;
        }
        shots[column][row] = false;
        return true;
    }

    private static int clamp(int value, int max) {
        return Math.max(0, Math.min(value, max));
    }

    public boolean isFleetSunk() {
        for (Boat boat : boats) {
            if (!boat.isSunk()) {
                return false;
            }
        }
        return !boats.isEmpty();
    }

    private Boat randomBoat(BoatModel model, Random random) {
        for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS; attempt++) {
            Boat.Orientation orientation = random.nextBoolean() ? Boat.Orientation.HORIZONTAL : Boat.Orientation.VERTICAL;
            Boat boat = new Boat(model, random.nextInt(columns), random.nextInt(rows), orientation);
            if (canPlace(boat)) {
                return boat;
            }
        }
        throw new IllegalStateException("Impossible de placer " + model.getName());
    }

    private static int boardSize(int gameMode, String key) {
        return Parameter.getGameMode(gameMode).get(key).getAsInt();
    }
}
