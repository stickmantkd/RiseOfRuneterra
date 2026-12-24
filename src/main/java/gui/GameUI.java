package gui;

import gui.board.BoardView;
import gui.board.GameLog;
import gui.board.Targeting;
import gui.board.Turn;
import gui.card.ImageCache;
import gui.dialog.Dialogs;
import gui.dialog.Overlay;
import gui.screen.StartScreen;
import gui.screen.VictoryScreen;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.gamelogic.GameEngine;
import nongui.seat.SeatController;
import nongui.seat.SeatInteraction;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The game window. Shows one screen at a time and scales it to fit the window.
 */
public class GameUI extends Application {

    /** The size every screen is designed for. */
    private static final double WIDTH = 1366, HEIGHT = 768;

    private static final StackPane screen = new StackPane();
    private static List<StartScreen.Seat> seats = List.of();
    private static Stage stage;
    private static StackPane root;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        GameEngine.setInteraction(new JavaFxInteraction());

        StackPane overlays = new StackPane();
        StackPane game = new StackPane(screen, overlays);
        game.setMinSize(WIDTH, HEIGHT);
        game.setMaxSize(WIDTH, HEIGHT);
        Overlay.attach(overlays, screen);

        root = new StackPane(new Group(game));
        root.getStyleClass().add("window");
        Scene scene = new Scene(root, WIDTH, HEIGHT, Color.web("#120800"));
        scene.getStylesheets().add(GameUI.class.getResource("/gui/theme.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::shortcut);
        root.layoutBoundsProperty().addListener((o, was, size) -> {
            double scale = Math.min(size.getWidth() / WIDTH, size.getHeight() / HEIGHT);
            game.setScaleX(scale);
            game.setScaleY(scale);
        });

        applyTextSize();

        stage.setTitle("Rise of Runeterra");
        stage.setMinWidth(1024);
        stage.setMinHeight(610);
        stage.setFullScreenExitHint("Press F11 to leave full screen");
        stage.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
        stage.setScene(scene);
        showStart();
        preloadArtwork();
        stage.show();
        SoundManager.load();
        SoundManager.startMusic();
    }

    /** Switches between normal and large text. */
    static void applyTextSize() {
        if (root == null) return;
        root.getStyleClass().remove("large-text");
        if (Settings.largeText()) root.getStyleClass().add("large-text");
    }

    private static void preloadArtwork() {
        GameEngine.reStartGame(); // fills the decks, so every card can be listed
        Set<String> paths = new LinkedHashSet<>();
        for (Player player : GameEngine.players) {
            paths.add(ImageCache.leaderPath(player.getOwnedLeader().getName()));
            player.getCardsInHand().forEach(c -> paths.add(ImageCache.cardPath(c.getType(), c.getName())));
        }
        for (Objective o : GameEngine.objectives) paths.add(ImageCache.objectivePath(o.getName()));
        GameEngine.objectiveDeck.getObjectiveDeck().forEach(o -> paths.add(ImageCache.objectivePath(o.getName())));
        GameEngine.deck.getGameDeck().forEach(c -> paths.add(ImageCache.cardPath(c.getType(), c.getName())));
        ImageCache.preload(List.copyOf(paths));
    }

    private void shortcut(KeyEvent e) {
        if (e.getTarget() instanceof javafx.scene.control.TextField) return;
        boolean board = !Overlay.isOpen() && !screen.getChildren().isEmpty() && screen.getChildren().get(0) instanceof BoardView;
        switch (e.getCode()) {
            case ESCAPE -> {
                if (Overlay.isOpen()) return; // the open panel handles it
                if (Targeting.isActive()) Targeting.cancel();
                else if (board) later(GameUI::pause);
            }
            case F11 -> stage.setFullScreen(!stage.isFullScreen());
            case D -> { if (board) later(Turn::draw); }
            case E -> { if (board) later(Turn::end); }
            case H -> { if (!Overlay.isOpen()) later(Dialogs::help); }
            case M -> { if (board) ((BoardView) screen.getChildren().get(0)).toggleMute(); }
            default -> { return; }
        }
        e.consume();
    }

    private static void later(Runnable action) {
        Platform.runLater(action);
    }

    /** Opens the pause menu, unless an action is still being carried out. */
    public static void pause() {
        if (Turn.isBusy() || Overlay.isOpen()) return;
        switch (Dialogs.pause()) {
            case RESUME -> BoardView.refresh(); // the sound may have been muted in Settings
            case RESTART -> startGame();
            case CHANGE_PLAYERS -> showStart();
            case QUIT -> Platform.exit();
        }
    }

    // ==========================================
    // Screens
    // ==========================================

    private static void show(Node node) {
        screen.getChildren().setAll(node);
    }

    private static void showStart() {
        Turn.stopBots();
        show(new StartScreen(chosen -> {
            seats = chosen;
            startGame();
        }));
    }

    private static void startGame() {
        GameLog.clear();
        Turn.stopBots();
        List<SeatController> controllers = new ArrayList<>();
        for (StartScreen.Seat seat : seats) controllers.add(seat.bot() == null ? null : seat.bot().get());
        GameEngine.setInteraction(new SeatInteraction(new JavaFxInteraction(), controllers, false));
        GameEngine.reStartGame(seats.size());
        for (int i = 0; i < seats.size(); i++) GameEngine.players[i].setName(seats.get(i).name());
        GameLog.startTurn(GameEngine.getCurrentPlayer());
        BoardView.setHandHidden(true); // nobody sees the first hand before the handover
        show(new BoardView());
        later(Turn::handOver);
    }

    /** Called when a player has won. */
    public static void showVictory(Player winner) {
        SoundManager.play(SoundManager.Sound.VICTORY);
        show(new VictoryScreen(winner, GameUI::startGame, GameUI::showStart, Platform::exit));
    }
}
