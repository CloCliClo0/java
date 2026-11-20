package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Player {
    private final String name;
    private final BoardGame board;
    private final List<BoatModel> fleet;
    private final List<BoatModel> boatsToPlace;
    private final Set<BoatPower> usedPowers = new HashSet<>();
    private boolean jammed;
    private int shots;
    private int hits;
    private int sunkBoats;

    public Player(String name, int gameMode) {
        this.name = name;
        this.board = new BoardGame(gameMode);
        this.fleet = BoatModel.getFleet(gameMode);
        this.boatsToPlace = new ArrayList<>(fleet);
    }

    public String getName() {
        return name;
    }

    public BoardGame getBoard() {
        return board;
    }

    public List<BoatModel> getBoatsToPlace() {
        return Collections.unmodifiableList(boatsToPlace);
    }

    public BoatModel getNextBoatToPlace() {
        return boatsToPlace.isEmpty() ? null : boatsToPlace.get(0);
    }

    public boolean hasPlacedFleet() {
        return boatsToPlace.isEmpty();
    }

    public boolean placeBoat(Boat boat) {
        if (!boatsToPlace.contains(boat.getModel()) || !board.place(boat)) {
            return false;
        }
        boatsToPlace.remove(boat.getModel());
        return true;
    }

    public void placeFleetRandomly(Random random) {
        board.placeRandomly(fleet, random);
        boatsToPlace.clear();
    }

    public BoardGame.ShotResult shoot(Player opponent, int column, int row) {
        BoardGame.ShotResult result = opponent.board.shoot(column, row);
        if (result != BoardGame.ShotResult.ALREADY_SHOT) {
            shots++;
        }
        if (result == BoardGame.ShotResult.HIT || result == BoardGame.ShotResult.SUNK) {
            hits++;
        }
        if (result == BoardGame.ShotResult.SUNK) {
            sunkBoats++;
        }
        return result;
    }

    public boolean hasLost() {
        return board.isFleetSunk();
    }

    public List<BoatPower> getAvailablePowers() {
        List<BoatPower> powers = new ArrayList<>();
        for (BoatPower power : BoatPower.getAll()) {
            if (!usedPowers.contains(power) && board.hasAfloat(power.getShipId())) {
                powers.add(power);
            }
        }
        return powers;
    }

    public boolean canUse(BoatPower power) {
        return !jammed && getAvailablePowers().contains(power);
    }

    public void markUsed(BoatPower power) {
        usedPowers.add(power);
    }

    public boolean isJammed() {
        return jammed;
    }

    public void setJammed(boolean jammed) {
        this.jammed = jammed;
    }

    public int getShots() {
        return shots;
    }

    public int getHits() {
        return hits;
    }

    public int getSunkBoats() {
        return sunkBoats;
    }
}
