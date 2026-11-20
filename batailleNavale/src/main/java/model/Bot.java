package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Bot extends Player {
    private static final int[][] DIRECTIONS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final Random random;

    public Bot(int gameMode) {
        this(gameMode, new Random());
    }

    public Bot(int gameMode, Random random) {
        super("Bot", gameMode);
        this.random = random;
        placeFleetRandomly(random);
    }

    public int[] play(Player opponent) {
        int[] target = chooseTarget(opponent.getBoard());
        shoot(opponent, target[0], target[1]);
        return target;
    }

    public int[] chooseTarget(BoardGame target) {
        List<int[]> adjacentCells = new ArrayList<>();
        for (int column = 0; column < target.getColumns(); column++) {
            for (int row = 0; row < target.getRows(); row++) {
                if (isOpenHit(target, column, row)) {
                    addAdjacentCells(target, column, row, adjacentCells);
                }
            }
        }
        if (!adjacentCells.isEmpty()) {
            return pick(adjacentCells);
        }
        return pick(freeCells(target));
    }

    private void addAdjacentCells(BoardGame target, int column, int row, List<int[]> cells) {
        for (int[] direction : DIRECTIONS) {
            int nextColumn = column + direction[0];
            int nextRow = row + direction[1];
            if (target.isInside(nextColumn, nextRow) && !target.isShot(nextColumn, nextRow)) {
                cells.add(new int[] {nextColumn, nextRow});
            }
        }
    }

    private boolean isOpenHit(BoardGame target, int column, int row) {
        if (!target.isInside(column, row) || !target.isShot(column, row)) {
            return false;
        }
        Boat boat = target.getBoatAt(column, row);
        return boat != null && !boat.isSunk();
    }

    private List<int[]> freeCells(BoardGame target) {
        List<int[]> cells = target.getFreeCells();
        if (cells.isEmpty()) {
            throw new IllegalStateException("Plus aucune case libre sur la grille");
        }
        return cells;
    }

    private int[] pick(List<int[]> cells) {
        return cells.get(random.nextInt(cells.size()));
    }
}
