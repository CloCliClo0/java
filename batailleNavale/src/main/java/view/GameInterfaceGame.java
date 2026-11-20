package view;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;
import model.BoardGame;
import model.Boat;
import model.BoatPower;
import model.Game;
import model.Parameter;
import model.Player;

public class GameInterfaceGame extends StackPane {
    private static final Color TEXT_COLOR = Color.web("#16324a");
    private static final Color BUTTON_COLOR = Color.WHITE;
    private static final Color SELECTED_COLOR = Color.web("#1d6fa5");
    private static final double MAX_BOARD_SIZE = 480;
    private static final double MAX_CELL_SIZE = 40;
    private static final double BOARD_GAP = 40;
    private static final Duration BOT_DELAY = Duration.millis(700);
    private static final Duration HAND_OVER_DELAY = Duration.millis(1200);

    private final Random random = new Random();
    private final Text status = text("", 22, true);
    private final Text message = text("", 18, false);
    private final Text help = text("", 14, false);
    private final HBox boards = new HBox(BOARD_GAP);
    private final FlowPane powerBar = new FlowPane(8, 8);
    private final StackPane footer = new StackPane();
    private final Text coverText = text("", 26, true);
    private final VBox cover = new VBox(coverText);

    private int gameMode = 1;
    private int playerMode = 1;
    private Game game;
    private double cellSize;
    private BoardView ownView;
    private BoardView enemyView;
    private Boat boatToPlace;
    private Boat.Orientation orientation;
    private BoatPower selectedPower;
    private Boat.Orientation powerOrientation;
    private boolean waiting;

    public GameInterfaceGame() {
        setStyle("-fx-background-color: #eaf4fb;");
        boards.setAlignment(Pos.CENTER);
        powerBar.setAlignment(Pos.CENTER);
        cover.setAlignment(Pos.CENTER);
        cover.setStyle("-fx-background-color: #1d3557;");
        coverText.setFill(Color.WHITE);
        coverText.setTextAlignment(TextAlignment.CENTER);
        sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(this::handleKey);
            }
        });
        showMenu();
    }

    private void showMenu() {
        game = null;
        VBox menu = new VBox(28, text(Parameter.getText("title"), 34, true), languageButton(),
                displayGameModeSelection(), displayPlayerModeSelection(), startButton());
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(40));
        getChildren().setAll(menu);
        Window window = getScene() == null ? null : getScene().getWindow();
        if (window instanceof Stage) {
            ((Stage) window).setTitle(Parameter.getText("title"));
        }
    }

    private Node languageButton() {
        HBox buttons = row();
        for (int position = 1; position <= Parameter.count("language"); position++) {
            String code = Parameter.getLanguageCode(position);
            buttons.getChildren().add(button(Parameter.getWord("language", position),
                    code.equals(Parameter.getLanguage()), () -> {
                        Parameter.setLanguage(code);
                        showMenu();
                    }));
        }
        return section(Parameter.getText("language"), buttons);
    }

    private Node displayGameModeSelection() {
        HBox buttons = row();
        for (int position = 1; position <= Parameter.count("gameMode"); position++) {
            int mode = position;
            buttons.getChildren().add(button(Parameter.getWord("gameMode", mode), mode == gameMode, () -> {
                gameMode = mode;
                showMenu();
            }));
        }
        return section(Parameter.getText("gameMode"), buttons);
    }

    private Node displayPlayerModeSelection() {
        HBox buttons = row();
        for (int position = 1; position <= Parameter.count("playerMode"); position++) {
            int mode = position;
            buttons.getChildren().add(button(Parameter.getWord("playerMode", mode), mode == playerMode, () -> {
                playerMode = mode;
                showMenu();
            }));
        }
        return section(Parameter.getText("playerMode"), buttons);
    }

    private Node startButton() {
        return button(Parameter.getText("start"), true, () -> {
            game = new Game(gameMode, playerMode);
            displayGameBoard();
        });
    }

    private void displayGameBoard() {
        BoardGame board = game.getPlayer(0).getBoard();
        cellSize = Math.min(MAX_CELL_SIZE, MAX_BOARD_SIZE / Math.max(board.getColumns(), board.getRows()));
        orientation = Boat.Orientation.HORIZONTAL;
        powerOrientation = Boat.Orientation.HORIZONTAL;
        waiting = false;
        message.setText("");
        cover.setVisible(false);
        powerBar.setPrefWrapLength(2 * board.getColumns() * cellSize + BOARD_GAP);
        VBox content = new VBox(16, status, boards, message, powerBar, footer);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(24));
        getChildren().setAll(content, cover);
        showTurn();
        resizeWindow();
    }

    private void showTurn() {
        Player viewer = game.isSolo() ? game.getPlayer(0) : game.getCurrentPlayer();
        Player opponent = game.getOpponent(viewer);
        boolean finished = game.getPhase() == Game.Phase.FINISHED;
        ownView = new BoardView(viewer.getBoard(), cellSize, false);
        enemyView = new BoardView(opponent.getBoard(), cellSize, !finished);
        boards.getChildren().setAll(titled(Parameter.getText("myFleet"), ownView),
                titled(Parameter.getText("enemyFleet"), enemyView));
        selectedPower = null;
        powerBar.getChildren().clear();

        if (game.getPhase() == Game.Phase.PLACEMENT) {
            boatToPlace = new Boat(viewer.getNextBoatToPlace(), 0, 0, orientation);
            ownView.setPreview(boatToPlace);
            ownView.setOnCellClicked(this::place);
            status.setText(String.format(Parameter.getText("placeBoat"), viewer.getName(),
                    boatToPlace.getModel().getName()));
            footer.getChildren().setAll(help);
            help.setText(Parameter.getText("placementHelp"));
        } else if (game.getPhase() == Game.Phase.BATTLE) {
            enemyView.setOnCellClicked(this::fire);
            ownView.setOnCellClicked(this::repair);
            status.setText(String.format(Parameter.getText("yourTurn"), viewer.getName()));
            footer.getChildren().setAll(help);
            help.setText(Parameter.getText(game.arePowersAvailable() ? "battlePowerHelp" : "battleHelp"));
            showPowers();
        } else {
            status.setText(String.format(Parameter.getText("winner"), game.getWinner().getName()));
            footer.getChildren().setAll(button(Parameter.getText("backToMenu"), true, () -> {
                showMenu();
                resizeWindow();
            }));
        }
    }

    private void showPowers() {
        powerBar.getChildren().clear();
        if (!game.arePowersAvailable() || game.isBotTurn()) {
            return;
        }
        if (game.getCurrentPlayer().isJammed()) {
            powerBar.getChildren().add(text(Parameter.getText("jammed"), 15, true));
            return;
        }
        List<BoatPower> powers = game.getUsablePowers();
        if (!powers.isEmpty()) {
            powerBar.getChildren().add(text(Parameter.getText("powers"), 15, true));
        }
        for (BoatPower power : powers) {
            powerBar.getChildren().add(button(power.getName(), power == selectedPower,
                    () -> selectPower(power), 14, 34));
        }
    }

    private void selectPower(BoatPower power) {
        if (waiting) {
            return;
        }
        if (!power.targetsEnemyBoard() && !power.targetsOwnBoard()) {
            applyPower(power, 0, 0);
            return;
        }
        selectedPower = power == selectedPower ? null : power;
        showPowers();
        updateTargeting();
        if (selectedPower == null) {
            message.setText("");
        } else if (power.targetsOwnBoard()) {
            message.setText(String.format(Parameter.getText("powerRepairTarget"), power.getName()));
        } else {
            String key = power.getType() == BoatPower.Type.LINE ? "powerTargetLine" : "powerTarget";
            message.setText(String.format(Parameter.getText(key), power.getName()));
        }
    }

    private void updateTargeting() {
        if (selectedPower != null && selectedPower.targetsEnemyBoard()) {
            BoatPower power = selectedPower;
            enemyView.setTargetShape((column, row) ->
                    power.getTargetCells(enemyView.getBoard(), column, row, powerOrientation));
        } else {
            enemyView.setTargetShape(null);
        }
    }

    private void place(int column, int row) {
        if (waiting) {
            return;
        }
        Player placer = game.getCurrentPlayer();
        boatToPlace.moveTo(column, row);
        if (!game.placeBoat(boatToPlace)) {
            message.setText(Parameter.getText("cannotPlace"));
            return;
        }
        message.setText("");
        afterPlacement(placer);
    }

    private void afterPlacement(Player placer) {
        if (!game.isSolo() && game.getCurrentPlayer() != placer) {
            handOver();
        } else {
            showTurn();
        }
    }

    private void fire(int column, int row) {
        if (waiting || game.isBotTurn()) {
            return;
        }
        if (selectedPower != null) {
            if (selectedPower.targetsEnemyBoard()) {
                applyPower(selectedPower, column, row);
            }
            return;
        }
        Player shooter = game.getCurrentPlayer();
        BoardGame.ShotResult result = game.shoot(column, row);
        if (result == BoardGame.ShotResult.ALREADY_SHOT) {
            message.setText(Parameter.getText("alreadyShot"));
            return;
        }
        afterAction(describe(result), shooter);
    }

    private void repair(int column, int row) {
        if (waiting || selectedPower == null || !selectedPower.targetsOwnBoard()) {
            return;
        }
        applyPower(selectedPower, column, row);
    }

    private void applyPower(BoatPower power, int column, int row) {
        Player user = game.getCurrentPlayer();
        List<BoardGame.ShotResult> results = game.usePower(power, column, row, powerOrientation);
        if (results == null) {
            message.setText(Parameter.getText("repairRefused"));
            return;
        }
        selectedPower = null;
        afterAction(report(power, results), user);
    }

    private void afterAction(String result, Player actor) {
        message.setText(result);
        ownView.refresh();
        enemyView.setTargetShape(null);
        enemyView.refresh();
        powerBar.getChildren().clear();
        if (game.getPhase() == Game.Phase.FINISHED) {
            showTurn();
        } else if (game.getCurrentPlayer() == actor) {
            showTurn();
            message.setText(result + "    " + Parameter.getText("playAgain"));
        } else if (game.isBotTurn()) {
            playBot(result, new ArrayList<>());
        } else {
            waiting = true;
            pause(HAND_OVER_DELAY, this::handOver);
        }
    }

    private void playBot(String playerResult, List<String> botResults) {
        waiting = true;
        status.setText(Parameter.getText("botTurn"));
        pause(BOT_DELAY, () -> {
            botResults.add(describe(game.playBot()));
            String text = playerResult + "    "
                    + String.format(Parameter.getText("botShot"), String.join(" / ", botResults));
            if (game.isBotTurn()) {
                ownView.refresh();
                message.setText(text);
                playBot(playerResult, botResults);
                return;
            }
            waiting = false;
            showTurn();
            message.setText(text);
        });
    }

    private void handOver() {
        waiting = true;
        coverText.setText(String.format(Parameter.getText("handOver"), game.getCurrentPlayer().getName()));
        cover.setVisible(true);
        cover.setOnMouseClicked(event -> {
            cover.setVisible(false);
            waiting = false;
            message.setText("");
            showTurn();
        });
    }

    private void handleKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            Platform.exit();
            return;
        }
        if (game == null || waiting || event.getCode() == null) {
            return;
        }
        if (game.getPhase() == Game.Phase.PLACEMENT) {
            handlePlacementKey(event.getCode());
        } else if (game.getPhase() == Game.Phase.BATTLE && event.getCode() == KeyCode.R
                && selectedPower != null && selectedPower.getType() == BoatPower.Type.LINE) {
            powerOrientation = powerOrientation == Boat.Orientation.HORIZONTAL
                    ? Boat.Orientation.VERTICAL : Boat.Orientation.HORIZONTAL;
            updateTargeting();
        }
    }

    private void handlePlacementKey(KeyCode code) {
        if (code == KeyCode.R) {
            boatToPlace.rotate();
            orientation = boatToPlace.getOrientation();
            ownView.setPreview(boatToPlace);
        } else if (code == KeyCode.SPACE) {
            Player placer = game.getCurrentPlayer();
            game.placeFleetRandomly(random);
            message.setText("");
            afterPlacement(placer);
        }
    }

    private String report(BoatPower power, List<BoardGame.ShotResult> results) {
        if (!power.shoots()) {
            return String.format(Parameter.getText("powerUsed"), power.getName());
        }
        if (results.isEmpty()) {
            return String.format(Parameter.getText("powerNoEffect"), power.getName());
        }
        if (results.size() == 1) {
            return String.format(Parameter.getText("powerSingle"), power.getName(), describe(results.get(0)));
        }
        int[] counts = new int[BoardGame.ShotResult.values().length];
        for (BoardGame.ShotResult result : results) {
            counts[result.ordinal()]++;
        }
        return String.format(Parameter.getText("powerReport"), power.getName(),
                counts[BoardGame.ShotResult.MISS.ordinal()], counts[BoardGame.ShotResult.HIT.ordinal()],
                counts[BoardGame.ShotResult.SUNK.ordinal()], counts[BoardGame.ShotResult.BLOCKED.ordinal()]);
    }

    private String describe(BoardGame.ShotResult result) {
        switch (result) {
            case MISS:
                return Parameter.getText("miss");
            case HIT:
                return Parameter.getText("hit");
            case SUNK:
                return Parameter.getText("sunk");
            case BLOCKED:
                return Parameter.getText("blocked");
            default:
                return Parameter.getText("alreadyShot");
        }
    }

    private void pause(Duration duration, Runnable action) {
        PauseTransition pause = new PauseTransition(duration);
        pause.setOnFinished(event -> action.run());
        pause.play();
    }

    private void resizeWindow() {
        Window window = getScene() == null ? null : getScene().getWindow();
        if (window != null) {
            window.sizeToScene();
            window.centerOnScreen();
        }
    }

    private Node titled(String title, Node content) {
        VBox box = new VBox(8, text(title, 16, true), content);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private Node section(String title, Node content) {
        VBox box = new VBox(10, text(title, 18, true), content);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private HBox row() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER);
        return row;
    }

    private Node button(String label, boolean selected, Runnable action) {
        return button(label, selected, action, 16, 42);
    }

    private Node button(String label, boolean selected, Runnable action, double fontSize, double height) {
        Text text = text(label, fontSize, true);
        text.setFill(selected ? Color.WHITE : TEXT_COLOR);
        Rectangle background = new Rectangle(Math.max(fontSize * 9, text.getLayoutBounds().getWidth() + 32), height);
        background.setArcWidth(14);
        background.setArcHeight(14);
        background.setFill(selected ? SELECTED_COLOR : BUTTON_COLOR);
        background.setStroke(SELECTED_COLOR);
        StackPane button = new StackPane(background, text);
        button.setCursor(Cursor.HAND);
        button.setOnMouseClicked(event -> action.run());
        return button;
    }

    private static Text text(String content, double size, boolean bold) {
        Text text = new Text(content);
        text.setFont(Font.font("System", bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        text.setFill(TEXT_COLOR);
        return text;
    }
}
