package model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class BoatPower {
    public enum Type { AREA, RANDOM, MANDATORY_HIT, STEALTH, LINE, SHIELD, RECON, JAM, REPAIR, DECOY }

    private static final List<BoatPower> ALL = loadAll();

    private final int id;
    private final int shipId;
    private final int size;
    private final int hitNumber;
    private final Type type;

    private BoatPower(int id, int shipId, int size, int hitNumber, Type type) {
        this.id = id;
        this.shipId = shipId;
        this.size = size;
        this.hitNumber = hitNumber;
        this.type = type;
    }

    public static List<BoatPower> getAll() {
        return ALL;
    }

    public int getId() {
        return id;
    }

    public int getShipId() {
        return shipId;
    }

    public int getSize() {
        return size;
    }

    public int getHitNumber() {
        return hitNumber;
    }

    public Type getType() {
        return type;
    }

    public String getName() {
        return Parameter.getWord("boatPower", id);
    }

    public boolean targetsEnemyBoard() {
        return type == Type.AREA || type == Type.LINE || type == Type.RECON;
    }

    public boolean targetsOwnBoard() {
        return type == Type.REPAIR;
    }

    public boolean shoots() {
        return type == Type.AREA || type == Type.LINE || type == Type.RANDOM || type == Type.MANDATORY_HIT;
    }

    public List<int[]> getTargetCells(BoardGame board, int column, int row, Boat.Orientation orientation) {
        return type == Type.LINE ? board.line(column, row, size, orientation) : board.square(column, row, size);
    }

    public List<BoardGame.ShotResult> use(Player user, Player opponent, int column, int row,
            Boat.Orientation orientation, Random random) {
        BoardGame enemy = opponent.getBoard();
        BoardGame own = user.getBoard();
        List<BoardGame.ShotResult> results = new ArrayList<>();
        switch (type) {
            case AREA:
            case LINE:
                for (int[] cell : getTargetCells(enemy, column, row, orientation)) {
                    if (!enemy.isShot(cell[0], cell[1])) {
                        results.add(user.shoot(opponent, cell[0], cell[1]));
                    }
                }
                break;
            case RANDOM:
                shootRandomly(user, opponent, enemy.getFreeCells(), random, results);
                break;
            case MANDATORY_HIT:
                shootRandomly(user, opponent, enemy.getHittableCells(), random, results);
                break;
            case RECON:
                for (int[] cell : getTargetCells(enemy, column, row, orientation)) {
                    enemy.reveal(cell[0], cell[1]);
                }
                break;
            case STEALTH:
                own.protect(shipId, Boat.Protection.STEALTH);
                break;
            case SHIELD:
                own.protect(shipId, Boat.Protection.SHIELD);
                break;
            case DECOY:
                own.protect(shipId, Boat.Protection.DECOY);
                break;
            case JAM:
                opponent.setJammed(true);
                break;
            case REPAIR:
                if (!own.repair(column, row)) {
                    return null;
                }
                break;
            default:
                break;
        }
        return results;
    }

    private void shootRandomly(Player user, Player opponent, List<int[]> cells, Random random,
            List<BoardGame.ShotResult> results) {
        List<int[]> remaining = new ArrayList<>(cells);
        for (int i = 0; i < hitNumber && !remaining.isEmpty(); i++) {
            int[] cell = remaining.remove(random.nextInt(remaining.size()));
            results.add(user.shoot(opponent, cell[0], cell[1]));
        }
    }

    private static List<BoatPower> loadAll() {
        List<BoatPower> powers = new ArrayList<>();
        for (JsonElement element : Parameter.getCategory("boatPower")) {
            JsonObject item = element.getAsJsonObject();
            JsonObject custom = item.getAsJsonObject("custom");
            powers.add(new BoatPower(
                    item.get("id").getAsInt(),
                    item.get("shipId").getAsInt(),
                    item.get("size").isJsonNull() ? 0 : item.get("size").getAsInt(),
                    custom.get("hitNumber").getAsInt(),
                    toType(custom.get("type").getAsString())));
        }
        return Collections.unmodifiableList(powers);
    }

    private static Type toType(String name) {
        return Type.valueOf(name.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT));
    }
}
