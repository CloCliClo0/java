package model;

import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Game {
    public enum Phase { PLACEMENT, BATTLE, FINISHED }

    private final Player[] players = new Player[2];
    private final boolean powersAvailable;
    private final Random random;
    private int current;
    private Phase phase = Phase.PLACEMENT;
    private Player winner;

    public Game(int gameMode, int playerMode) {
        this(gameMode, playerMode, new Random());
    }

    public Game(int gameMode, int playerMode, Random random) {
        this.random = random;
        this.powersAvailable = Parameter.getGameMode(gameMode).get("powerAvailable").getAsBoolean();
        int humans = Parameter.getPlayerMode(playerMode).get("playerNumber").getAsInt();
        String player = Parameter.getText("player");
        players[0] = new Player(player + " 1", gameMode);
        players[1] = humans >= 2 ? new Player(player + " 2", gameMode) : new Bot(gameMode, random);
    }

    public Player getPlayer(int index) {
        return players[index];
    }

    public Player getCurrentPlayer() {
        return players[current];
    }

    public Player getOpponent(Player player) {
        return player == players[0] ? players[1] : players[0];
    }

    public Phase getPhase() {
        return phase;
    }

    public Player getWinner() {
        return winner;
    }

    public boolean isSolo() {
        return players[1] instanceof Bot;
    }

    public boolean isBotTurn() {
        return phase == Phase.BATTLE && getCurrentPlayer() instanceof Bot;
    }

    public boolean arePowersAvailable() {
        return powersAvailable;
    }

    public List<BoatPower> getUsablePowers() {
        Player player = getCurrentPlayer();
        if (!powersAvailable || phase != Phase.BATTLE || player.isJammed()) {
            return Collections.emptyList();
        }
        return player.getAvailablePowers();
    }

    public boolean placeBoat(Boat boat) {
        checkPhase(Phase.PLACEMENT);
        if (!getCurrentPlayer().placeBoat(boat)) {
            return false;
        }
        nextPlacement();
        return true;
    }

    public void placeFleetRandomly(Random random) {
        checkPhase(Phase.PLACEMENT);
        getCurrentPlayer().placeFleetRandomly(random);
        nextPlacement();
    }

    public BoardGame.ShotResult shoot(int column, int row) {
        checkPhase(Phase.BATTLE);
        Player shooter = getCurrentPlayer();
        BoardGame.ShotResult result = shooter.shoot(getOpponent(shooter), column, row);
        if (result == BoardGame.ShotResult.HIT || result == BoardGame.ShotResult.SUNK) {
            checkVictory(shooter);
        } else if (result != BoardGame.ShotResult.ALREADY_SHOT) {
            endTurn(shooter);
        }
        return result;
    }

    public List<BoardGame.ShotResult> usePower(BoatPower power, int column, int row, Boat.Orientation orientation) {
        checkPhase(Phase.BATTLE);
        Player user = getCurrentPlayer();
        if (!powersAvailable || !user.canUse(power)) {
            throw new IllegalStateException("Pouvoir indisponible : " + power.getName());
        }
        List<BoardGame.ShotResult> results = power.use(user, getOpponent(user), column, row, orientation, random);
        if (results == null) {
            return null;
        }
        user.markUsed(power);
        endTurn(user);
        return results;
    }

    public BoardGame.ShotResult playBot() {
        if (!isBotTurn()) {
            throw new IllegalStateException("Ce n'est pas au bot de jouer");
        }
        Bot bot = (Bot) getCurrentPlayer();
        int[] target = bot.chooseTarget(getOpponent(bot).getBoard());
        return shoot(target[0], target[1]);
    }

    private boolean checkVictory(Player player) {
        if (!getOpponent(player).hasLost()) {
            return false;
        }
        winner = player;
        phase = Phase.FINISHED;
        return true;
    }

    private void endTurn(Player player) {
        if (checkVictory(player)) {
            return;
        }
        player.setJammed(false);
        current = 1 - current;
        getOpponent(player).getBoard().endTemporaryProtections();
    }

    private void nextPlacement() {
        if (!getCurrentPlayer().hasPlacedFleet()) {
            return;
        }
        if (!players[1 - current].hasPlacedFleet()) {
            current = 1 - current;
            return;
        }
        phase = Phase.BATTLE;
        current = 0;
    }

    private void checkPhase(Phase expected) {
        if (phase != expected) {
            throw new IllegalStateException("Action impossible pendant la phase " + phase);
        }
    }
}
