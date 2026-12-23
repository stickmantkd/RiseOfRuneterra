package gui.board;

import gui.card.CardView;
import gui.card.ClassIcon;
import gui.dialog.Dialogs;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * The game table. The active player always sits at the bottom with a large hand,
 * and the other players sit along the top in turn order.
 */
public final class BoardView extends HBox {

    private static final double MINI = 52;
    private static final double COMPACT = 44;
    private static final double OBJECTIVE = 134;
    private static final double PARTY = 96;
    private static final double HAND = 104;
    /** Three trophies are exactly as wide as the active player's leader. */
    private static final double TROPHY = 30;
    private static final double HAND_WIDTH = 1070;

    private static BoardView instance;
    private static boolean refreshPlanned;
    private static boolean handHidden;

    private final Sidebar sidebar = new Sidebar();
    private final VBox table = new VBox();

    /** Cards in the last drawn hand, to animate only the new ones. */
    private Set<BaseCard> lastHand = Set.of();
    private Player lastPlayer;

    public BoardView() {
        getStyleClass().add("board");
        table.getStyleClass().add("table");
        HBox.setHgrow(table, Priority.ALWAYS);
        getChildren().addAll(sidebar, table);
        instance = this;
        rebuild();
    }

    /** Redraws the board once, however many changes happened since the last frame. */
    public static void refresh() {
        if (instance == null || refreshPlanned) return;
        refreshPlanned = true;
        Platform.runLater(() -> {
            refreshPlanned = false;
            instance.rebuild();
        });
    }

    /** Redraws the board immediately. */
    static void redrawNow() {
        if (instance != null) instance.rebuild();
    }

    /** Turns the active player's hand face down while the screen changes hands. */
    public static void setHandHidden(boolean hidden) {
        handHidden = hidden;
        refresh();
    }

    public void toggleMute() {
        sidebar.toggleMute();
    }

    /** Draws the whole table from the current game state. */
    public void rebuild() {
        Player current = GameEngine.getCurrentPlayer();
        sidebar.update();

        boolean compact = GameEngine.players.length > 4;
        HBox opponents = new HBox(compact ? 5 : 14);
        opponents.setAlignment(Pos.CENTER);
        for (int i = 1; i < GameEngine.players.length; i++) {
            Player player = GameEngine.players[(GameEngine.getCurrentPlayerIndex() + i) % GameEngine.players.length];
            opponents.getChildren().add(compact ? compactOpponent(player) : opponent(player));
        }
        table.getChildren().setAll(opponents, objectives(current), party(current), hand(current));
    }

    // ==========================================
    // Opponents
    // ==========================================

    private Region opponent(Player player) {
        Label name = styled(player.getName(), "player-name");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox header = new HBox(10, name, space, new Label(count(player.getCardsInHand().size(), "card")));
        header.setAlignment(Pos.BASELINE_LEFT);

        HBox row = new HBox(5, CardView.of(player.getOwnedLeader(), MINI).onSelect(() -> Dialogs.leader(player)));
        for (HeroCard hero : player.getOwnedHero()) {
            row.getChildren().add(hero == null ? CardView.slot(MINI)
                    : CardView.of(hero, MINI).onSelect(() -> Dialogs.card(hero, null, null)));
        }
        HBox won = new HBox(10, trophies(player, TROPHY, 3), new Label(player.getOwnedObjectiveCount() + " of 3 objectives"));
        won.setAlignment(Pos.CENTER_LEFT);
        VBox box = new VBox(6, header, row, won);
        box.getStyleClass().add("opponent");
        return box;
    }

    /** A narrower panel for games with five or six players: Heroes in two rows. */
    private Region compactOpponent(Player player) {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox header = new HBox(6, styled(player.getName(), "player-name"), space, new Label(count(player.getCardsInHand().size(), "card")));
        header.setAlignment(Pos.BASELINE_LEFT);

        VBox leader = new VBox(4, CardView.of(player.getOwnedLeader(), MINI).onSelect(() -> Dialogs.leader(player)),
                trophies(player, 16, 2), new Label(player.getOwnedObjectiveCount() + " of 3"));
        VBox heroes = new VBox(5, new HBox(5), new HBox(5));
        for (int i = 0; i < player.getOwnedHero().length; i++) {
            HeroCard hero = player.getHeroCard(i);
            ((HBox) heroes.getChildren().get(i / 3)).getChildren().add(hero == null ? CardView.slot(COMPACT)
                    : CardView.of(hero, COMPACT).onSelect(() -> Dialogs.card(hero, null, null)));
        }
        VBox box = new VBox(6, header, new HBox(5, leader, heroes));
        box.getStyleClass().add("opponent");
        return box;
    }

    // ==========================================
    // Objectives
    // ==========================================

    private Region objectives(Player current) {
        HBox row = new HBox(22);
        row.setAlignment(Pos.CENTER);
        VBox.setVgrow(row, Priority.ALWAYS);
        for (int i = 0; i < GameEngine.objectives.length; i++) {
            Objective objective = GameEngine.objectives[i];
            if (objective == null) {
                row.getChildren().add(CardView.slot(OBJECTIVE));
                continue;
            }
            int slot = i;
            CardView view = CardView.of(objective, OBJECTIVE).onSelect(() -> Turn.openObjective(slot));
            if (objective.canTry(current) && current.getActionPoint() >= 2) view.getStyleClass().add("ready");
            row.getChildren().add(view);
        }
        return row;
    }

    // ==========================================
    // Active Player
    // ==========================================

    private Region party(Player player) {
        VBox leader = new VBox(4, CardView.of(player.getOwnedLeader(), PARTY).onSelect(() -> Dialogs.leader(player)), trophies(player, TROPHY, 3));
        HBox cards = new HBox(10, leader);
        cards.setAlignment(Pos.TOP_LEFT);
        for (int i = 0; i < player.getOwnedHero().length; i++) {
            HeroCard hero = player.getHeroCard(i);
            if (hero == null) {
                cards.getChildren().add(CardView.slot(PARTY));
                continue;
            }
            int slot = i;
            CardView view = CardView.of(hero, PARTY).onSelect(() -> Turn.openOwnHero(slot));
            if (!hero.canUseAbility()) view.withState(hero.getItem() != null && hero.getItem().getName().equals("Abyssal Mask") ? "Sealed" : "Used");
            cards.getChildren().add(view);
        }

        HBox row = new HBox(28, cards, progress(player));
        row.setAlignment(Pos.CENTER);
        row.getStyleClass().add("party");
        return row;
    }

    /** The objectives a player has defeated, shown under their leader. Empty places show how many are missing. */
    private static HBox trophies(Player player, double width, double gap) {
        HBox row = new HBox(gap);
        for (Objective objective : player.getOwnedObjectives()) {
            row.getChildren().add(objective == null ? CardView.slot(width)
                    : CardView.trophy(objective, width).onSelect(() -> Dialogs.objective(objective, null, null)));
        }
        return row;
    }

    /** Shows how close the player is to each way of winning. */
    private Region progress(Player player) {
        Set<UnitClass> have = new HashSet<>();
        have.add(player.getOwnedLeader().getUnitClass());
        for (HeroCard hero : player.getOwnedHero()) {
            if (hero != null) have.add(hero.getUnitClass());
        }
        HBox first = new HBox(6), second = new HBox(6);
        for (UnitClass unitClass : UnitClass.values()) {
            Label chip = styled(unitClass.toString(), have.contains(unitClass) ? "class-have" : "class-missing");
            chip.setGraphic(ClassIcon.of(unitClass, 20));
            (unitClass.ordinal() < 3 ? first : second).getChildren().add(chip);
        }
        VBox box = new VBox(6,
                styled("Classes: " + have.size() + " of 6", "fact-name"), first, second,
                styled("Objectives: " + player.getOwnedObjectiveCount() + " of 3", "fact-name"));
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMinWidth(330);
        return box;
    }

    private Region hand(Player player) {
        List<BaseCard> cards = player.getCardsInHand();
        Pane row = new Pane();
        row.setMinHeight(HAND * CardView.RATIO + 14);

        // Large hands overlap instead of hiding cards.
        double step = Math.min(HAND + 10, (HAND_WIDTH - HAND) / Math.max(1, cards.size() - 1));
        double width = HAND + step * Math.max(0, cards.size() - 1);
        row.setMaxWidth(width);
        row.setPrefWidth(width);

        for (int i = 0; i < cards.size(); i++) {
            BaseCard card = cards.get(i);
            CardView view = handHidden ? CardView.faceDown(HAND) : CardView.of(card, HAND).onSelect(() -> Turn.openHandCard(card));
            view.getStyleClass().add("hand-card");
            view.setLayoutX(i * step);
            view.setLayoutY(12);
            row.getChildren().add(view);
            if (!handHidden && player == lastPlayer && !lastHand.contains(card)) slideIn(view);
        }

        if (!handHidden) {
            Set<BaseCard> seen = Collections.newSetFromMap(new IdentityHashMap<>());
            seen.addAll(cards);
            lastHand = seen;
            lastPlayer = player;
        }
        StackPane box = new StackPane(cards.isEmpty() ? new Label("Your hand is empty. Draw a card.") : row);
        box.getStyleClass().add("hand");
        box.setMinHeight(HAND * CardView.RATIO + 26);
        return box;
    }

    private static void slideIn(CardView view) {
        TranslateTransition slide = new TranslateTransition(Duration.millis(240), view);
        slide.setFromY(46);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.SPLINE(0.16, 1, 0.3, 1));
        slide.play();
    }

    private static Label styled(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private static String count(int amount, String noun) {
        return amount + " " + noun + (amount == 1 ? "" : "s");
    }
}
