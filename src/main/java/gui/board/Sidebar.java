package gui.board;

import gui.GameUI;
import gui.Icons;
import gui.RichText;
import gui.Settings;
import gui.SoundManager;
import gui.dialog.Dialogs;
import nongui.baseentity.Player;
import nongui.gamelogic.GameEngine;
import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextFlow;

/** The left column: whose turn it is, the actions, the piles and the game log. */
final class Sidebar extends VBox {

    static final double WIDTH = 232;

    private final Label playerName = new Label();
    private final HBox points = new HBox(6);
    private final Label pointsText = new Label();
    /** Kept here because the log only holds a weak link to it. */
    private InvalidationListener logListener;
    private final Button draw, play, ability, objective, newHand, endTurn, deck, discard, objectives, mute;

    Sidebar() {
        super(8);
        getStyleClass().add("sidebar");
        setMinWidth(WIDTH);
        setMaxWidth(WIDTH);

        playerName.getStyleClass().add("title");
        points.setAlignment(Pos.CENTER_LEFT);
        VBox turn = new VBox(6, playerName, new HBox(10, points, pointsText));

        draw = action("Draw a card", "1 AP", Icons.DRAW, Turn::draw);
        play = action("Play a card", "1 AP", Icons.PLAY, Turn::choosePlay);
        ability = action("Use an ability", "1 AP", Icons.ABILITY, Turn::chooseAbility);
        objective = action("Try an objective", "2 AP", Icons.OBJECTIVE, Turn::chooseObjective);

        newHand = action("New hand", "3 AP", Icons.NEW_HAND, Turn::newHand);
        endTurn = action("End turn", "", Icons.END_TURN, Turn::end);

        deck = action("Deck", "", Icons.DECK, () -> Dialogs.pile("Cards left in the deck",
                "The deck is empty. The discard pile is shuffled in on the next draw.", GameEngine.deck.getGameDeck()));
        discard = action("Discard pile", "", Icons.DISCARD, () -> Dialogs.pile("Discard pile",
                "Nothing has been discarded yet.", GameEngine.deck.getDiscardPile()));
        objectives = action("Objectives", "", Icons.TROPHY, () -> Dialogs.objectivePile(GameEngine.objectiveDeck.getObjectiveDeck()));
        for (Button view : new Button[]{deck, discard, objectives}) view.getStyleClass().add("quiet");

        Button help = tool(Icons.HELP, "How to play (H)", Dialogs::help);
        mute = tool(Icons.SOUND, "Mute (M)", this::toggleMute);
        Button menu = Dialogs.button("Menu", "quiet", GameUI::pause);
        HBox tools = new HBox(8, help, mute, menu);

        getChildren().addAll(turn, gap(6), draw, play, ability, objective, newHand, endTurn, gap(6), deck, discard, objectives, gap(6), log(), tools);
        update();
    }

    Button deckButton() { return deck; }

    Button discardButton() { return discard; }

    /** Matches the column to the current game state. */
    void update() {
        Player player = GameEngine.getCurrentPlayer();
        // Nobody can press the buttons during a bot's turn.
        int ap = Turn.watching() ? 0 : player.getActionPoint();
        int shown = player.getActionPoint();
        playerName.setText(player.getName());
        points.getChildren().clear();
        for (int i = 0; i < player.getMaxActionPoint(); i++) {
            Region point = new Region();
            point.getStyleClass().add(i < shown ? "point" : "point-spent");
            points.getChildren().add(point);
        }
        pointsText.setText(shown + " AP left");
        endTurn.setDisable(Turn.watching());

        draw.setDisable(ap < 1);
        play.setDisable(ap < 1 || player.handIsEmpty());
        ability.setDisable(ap < 1 || player.boardIsEmpty());
        objective.setDisable(ap < 2);
        newHand.setDisable(ap < GameEngine.NEW_HAND_COST);
        count(deck, GameEngine.deck.getGameDeck().size());
        count(discard, GameEngine.deck.getDiscardPile().size());
        count(objectives, GameEngine.objectiveDeck.getObjectiveDeck().size());
        mute.setGraphic(Icons.of(Settings.muted() ? Icons.MUTED : Icons.SOUND));
    }

    void toggleMute() {
        Settings.setMuted(!Settings.muted());
        SoundManager.play(SoundManager.Sound.CLICK);
        update();
    }

    private Node log() {
        VBox lines = new VBox(6);
        lines.getStyleClass().add("log");
        Runnable fill = () -> {
            lines.getChildren().clear();
            for (GameLog.TurnLog turn : GameLog.TURNS) {
                Label header = new Label(turn.player().getName() + "'s turn");
                header.getStyleClass().add("log-turn");
                lines.getChildren().add(header);
                for (GameLog.Line line : turn.lines()) {
                    TextFlow text = RichText.names(line.text(), WIDTH - 56);
                    if (line.detail()) text.getStyleClass().add("log-detail");
                    lines.getChildren().add(text);
                }
            }
        };
        logListener = o -> fill.run();
        GameLog.VERSION.addListener(new WeakInvalidationListener(logListener));
        fill.run();
        ScrollPane scroll = new ScrollPane(lines);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefHeight(100);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return scroll;
    }

    private static Button action(String text, String cost, String icon, Runnable action) {
        Button button = Dialogs.button(text, "action", action);
        Label right = new Label(cost);
        right.getStyleClass().add("cost");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        Label name = new Label(text);
        HBox row = new HBox(8, Icons.of(icon), name, space, right);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinWidth(WIDTH - 54);
        button.setGraphic(row);
        button.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private static void count(Button button, int cards) {
        HBox row = (HBox) button.getGraphic();
        ((Label) row.getChildren().get(3)).setText(String.valueOf(cards));
    }

    private static Button tool(String icon, String tip, Runnable action) {
        Button button = Dialogs.button("", "quiet", action);
        button.setGraphic(Icons.of(icon));
        button.getStyleClass().add("tool");
        button.setAccessibleText(tip);
        button.setTooltip(new Tooltip(tip));
        return button;
    }

    private static Region gap(double height) {
        Region gap = new Region();
        gap.setMinHeight(height);
        return gap;
    }
}
