package model;

public class Boat {
    public enum Orientation { HORIZONTAL, VERTICAL }

    public enum Protection { NONE, STEALTH, SHIELD, DECOY }

    private final BoatModel model;
    private int x;
    private int y;
    private Orientation orientation;
    private final boolean[][] boatImpact;
    private Protection protection = Protection.NONE;

    public Boat(BoatModel model, int x, int y, Orientation orientation) {
        this.model = model;
        this.x = x;
        this.y = y;
        this.orientation = orientation;
        this.boatImpact = new boolean[model.getLength()][model.getWidth()];
    }

    public BoatModel getModel() {
        return model;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public Protection getProtection() {
        return protection;
    }

    public void setProtection(Protection protection) {
        this.protection = protection;
    }

    public int getColumns() {
        return orientation == Orientation.HORIZONTAL ? model.getLength() : model.getWidth();
    }

    public int getRows() {
        return orientation == Orientation.HORIZONTAL ? model.getWidth() : model.getLength();
    }

    public void moveTo(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void rotate() {
        orientation = orientation == Orientation.HORIZONTAL ? Orientation.VERTICAL : Orientation.HORIZONTAL;
    }

    public boolean occupies(int column, int row) {
        return column >= x && column < x + getColumns()
                && row >= y && row < y + getRows();
    }

    public boolean fitsIn(int boardColumns, int boardRows) {
        return x >= 0 && y >= 0
                && x + getColumns() <= boardColumns
                && y + getRows() <= boardRows;
    }

    public boolean overlaps(Boat other) {
        return x < other.x + other.getColumns() && other.x < x + getColumns()
                && y < other.y + other.getRows() && other.y < y + getRows();
    }

    public boolean hit(int column, int row) {
        if (!occupies(column, row)) {
            return false;
        }
        boatImpact[partAlongLength(column, row)][partAlongWidth(column, row)] = true;
        return true;
    }

    public boolean isTouched(int column, int row) {
        if (!occupies(column, row)) {
            return false;
        }
        return boatImpact[partAlongLength(column, row)][partAlongWidth(column, row)];
    }

    public boolean repair(int column, int row) {
        if (isSunk() || !isTouched(column, row)) {
            return false;
        }
        boatImpact[partAlongLength(column, row)][partAlongWidth(column, row)] = false;
        return true;
    }

    public boolean isSunk() {
        for (boolean[] line : boatImpact) {
            for (boolean touched : line) {
                if (!touched) {
                    return false;
                }
            }
        }
        return true;
    }

    private int partAlongLength(int column, int row) {
        return orientation == Orientation.HORIZONTAL ? column - x : row - y;
    }

    private int partAlongWidth(int column, int row) {
        return orientation == Orientation.HORIZONTAL ? row - y : column - x;
    }
}
