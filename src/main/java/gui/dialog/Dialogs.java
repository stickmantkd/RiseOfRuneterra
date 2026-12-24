package gui.dialog;

import gui.RichText;
import gui.Settings;
import gui.SoundManager;
import gui.SoundManager.Sound;
import gui.board.GameLog;
import gui.card.CardView;
import gui.card.ClassIcon;
import nongui.baseentity.BaseCard;
import nongui.baseentity.LeaderCard;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.seat.SeatInteraction;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import nongui.baseentity.cards.Itemcard.ClassChangingItemCard;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.baseentity.properties.UnitClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.DoubleConsumer;
import java.util.stream.IntStream;

/** Every panel that asks the players something or explains something. */
public final class Dialogs {

    static final double CARD = 112;
    static final double GAP = 12;

    private Dialogs() {}

    // ==========================================
    // Choices
    // ==========================================

    /** @return The index of the chosen option, or -1 if cancelled. */
    public static int chooseText(Player chooser, String title, String message, List<String> options) {
        return Overlay.ask(-1, close -> {
            VBox list = new VBox(8);
            for (int i = 0; i < options.size(); i++) {
                int index = i;
                Button option = button(options.get(i), "option", () -> close.accept(index));
                option.setMaxWidth(Double.MAX_VALUE);
                list.getChildren().add(option);
            }
            return panel(title, chooser.getName() + ": " + message, list, button("Cancel", "quiet", () -> close.accept(-1)));
        });
    }

    /**
     * @param secret   true to keep the cards face down until the chooser asks to see them.
     * @param required true to leave out the Cancel button.
     * @return The index of the chosen card, or -1 if cancelled.
     */
    public static int chooseCard(Player chooser, String title, String message, List<? extends BaseCard> cards,
                                 boolean secret, boolean required) {
        if (secret) handOver(chooser, title + ": this choice is only for you.", "Show my cards");
        return Overlay.<Integer>ask(required ? null : -1, close -> {
            Node grid = cardGrid(IntStream.range(0, cards.size())
                    .mapToObj(i -> (Node) CardView.of(cards.get(i), CARD).onSelect(() -> close.accept(i))).toList());
            return required
                    ? panel(title, chooser.getName() + ": " + message, grid)
                    : panel(title, chooser.getName() + ": " + message, grid, button("Cancel", "quiet", () -> close.accept(-1)));
        });
    }

    public static boolean confirm(Player player, String title, String message) {
        return Overlay.ask(false, close -> panel(title, player.getName() + ": " + message, null,
                button("Yes", "primary", () -> close.accept(true)),
                button("No", "quiet", () -> close.accept(false))));
    }

    /** Asks before something that cannot be undone. */
    public static boolean confirmAction(String title, String message, String action) {
        return Overlay.ask(false, close -> panel(title, message, null,
                button(action, "primary", () -> close.accept(true)),
                button("Cancel", "quiet", () -> close.accept(false))));
    }

    public static boolean challenge(Player challenger, Player challenged, BaseCard card) {
        return Overlay.ask(false, close -> panel("Challenge " + card.getName() + "?",
                challenger.getName() + ": " + challenged.getName() + " is playing this Hero. Spend a Challenge card to roll against them?",
                centered(CardView.of(card, 150)),
                button("Challenge", "primary", () -> close.accept(true)),
                button("Let it pass", "quiet", () -> close.accept(false))));
    }

    /**
     * Starts a person's turn and shows what they missed.
     *
     * @param shared Whether other people at this screen must look away.
     */
    public static void nextTurn(Player player, GameLog.Recap recap, boolean shared) {
        Overlay.<Boolean>ask(null, close -> {
            VBox content = new VBox(8);
            if (!recap.isEmpty()) {
                addRecap(content, "What happened to you", recap.aboutYou());
                addRecap(content, recap.aboutYou().isEmpty() ? "Since your last turn" : "Also since your last turn", recap.others());
            }
            Node shown = content;
            if (recap.aboutYou().size() + recap.others().size() > 9) {
                ScrollPane scroll = new ScrollPane(content);
                scroll.setFitToWidth(true);
                scroll.setPrefHeight(270);
                content.getStyleClass().add("log");
                shown = scroll;
            }
            Region panel = panel(player.getName(), shared ? "It is your turn. Make sure nobody else is looking." : "It is your turn.", recap.isEmpty() ? null : shown,
                    button(shared ? "Show my hand" : "Start my turn", "primary", () -> close.accept(true)));
            panel.getStyleClass().add("next-turn");
            return panel;
        });
    }

    private static void addRecap(VBox content, String title, List<String> lines) {
        if (lines.isEmpty()) return;
        content.getChildren().add(styled(new Label(title), "fact-name"));
        for (String line : lines) content.getChildren().add(RichText.names(line, 500));
    }

    /** Waits for another player to take over the screen. */
    public static void handOver(Player next, String message, String action) {
        Overlay.<Boolean>ask(null, close -> {
            Region panel = panel(next.getName(), message, null, button(action, "primary", () -> close.accept(true)));
            panel.getStyleClass().add("hand-over");
            panel.lookupAll(".button").forEach(b -> ((HBox) b.getParent()).setAlignment(Pos.CENTER));
            return panel;
        });
    }

    // ==========================================
    // Results
    // ==========================================

    public static void challengeResult(boolean success, Player challenger, Player challenged, BaseCard card, String message) {
        SoundManager.play(success ? Sound.CHALLENGE : Sound.SUCCESS);
        Overlay.ask(true, close -> {
            // Between two bots, nobody needs to press Continue.
            if (!SeatInteraction.isHuman(challenger) && !SeatInteraction.isHuman(challenged)) {
                PauseTransition wait = new PauseTransition(Duration.millis(Settings.fastRolls() ? 500 : 1800));
                wait.setOnFinished(e -> close.accept(true));
                wait.play();
            }
            HBox versus = new HBox(28, rollColumn(challenger, "Challenger"), CardView.of(card, CARD), rollColumn(challenged, "Defender"));
            versus.setAlignment(Pos.CENTER);
            return panel(success ? challenger.getName() + " wins the challenge" : challenged.getName() + " holds the challenge",
                    message, versus, button("Continue", "primary", () -> close.accept(true)));
        });
    }

    private static Node rollColumn(Player player, String role) {
        Label total = new Label(String.valueOf(player.getCurrentRoll()));
        total.getStyleClass().add("roll-total");
        VBox column = new VBox(4, new Label(player.getName()), total, styled(new Label(role), "hint"));
        column.setAlignment(Pos.CENTER);
        column.setMinWidth(110);
        return column;
    }

    // ==========================================
    // Details
    // ==========================================

    /**
     * Shows one card with an optional action.
     *
     * @param action  The button text, or null for no action.
     * @param blocked Why the action is not possible now, or null if it is.
     * @return true if the player chose the action.
     */
    public static boolean card(BaseCard card, String action, String blocked) {
        VBox facts = new VBox(10);
        if (card instanceof HeroCard hero) {
            facts.getChildren().add(classFact("Class", hero.getUnitClass()));
            if (hero.getItem() != null) {
                facts.getChildren().add(fact("Item: " + hero.getItem().getName(), hero.getItem().getAbilityDescription()));
            }
        }
        if (card instanceof ClassChangingItemCard item) {
            facts.getChildren().add(classFact("Changes the Hero's class to", item.getNewClass()));
        }
        if (card instanceof ModifierCard modifier) {
            facts.getChildren().add(fact("Effect", "+" + modifier.getPositiveModifier() + " or −"
                    + Math.abs(modifier.getNegativeModifier()) + " to any roll. You are asked when someone rolls."));
        } else {
            String heading = card instanceof HeroCard hero ? "Ability, needs a roll of " + hero.getRollTarget() + " or more" : card.getType();
            facts.getChildren().add(fact(heading, card.getAbilityDescription()));
        }
        return details(CardView.of(card, 220), card.getName(), card.getFlavorText(), facts, action, blocked);
    }

    public static boolean objective(Objective objective, String action, String blocked) {
        VBox facts = new VBox(10,
                fact("You need", objective.getRequirementDescription()),
                fact("Roll " + objective.getMinTargetRoll() + " or more: defeat it", objective.getPrizeDescription()),
                fact("Roll " + (objective.getMinTargetRoll() - 1) + " or less: it strikes back", objective.getPunishmentDescription()));
        if (objective.getRequiredClass() != null) {
            facts.getChildren().add(1, classFact("Class needed", objective.getRequiredClass()));
        }
        return details(CardView.of(objective, 220), objective.getName(), objective.getFlavorText(), facts, action, blocked);
    }

    public static void leader(Player player) {
        LeaderCard leader = player.getOwnedLeader();
        VBox facts = new VBox(10, classFact("Class", leader.getUnitClass()), fact("Leader ability", leader.getAbilityDescription()));
        HBox won = new HBox(8);
        for (Objective objective : player.getOwnedObjectives()) {
            won.getChildren().add(objective == null ? CardView.slot(70) : CardView.of(objective, 70));
        }
        facts.getChildren().addAll(styled(new Label("Objectives defeated by " + player.getName()), "fact-name"), won);
        details(CardView.of(leader, 220), leader.getName(), leader.getFlavorText(), facts, null, null);
    }

    private static boolean details(Node art, String name, String flavor, VBox facts, String action, String blocked) {
        return Overlay.ask(false, close -> {
            Label title = styled(new Label(name), "title");
            Label quote = styled(wrapped(flavor, 330), "flavor");
            HBox buttons = new HBox(10);
            if (action != null) {
                Button act = button(action, "primary", () -> close.accept(true));
                act.setDisable(blocked != null);
                buttons.getChildren().add(act);
            }
            buttons.getChildren().add(button("Close", action == null ? "primary" : "quiet", () -> close.accept(false)));
            VBox text = new VBox(12, title, quote, facts);
            if (blocked != null) text.getChildren().add(styled(wrapped(blocked, 330), "blocked"));
            text.getChildren().add(buttons);
            text.setMaxWidth(340);
            text.setAlignment(Pos.CENTER_LEFT);
            HBox panel = new HBox(24, art, text);
            panel.setAlignment(Pos.CENTER);
            panel.getStyleClass().add("panel");
            return panel;
        });
    }

    /** Lists the cards of a pile. Sorted by name, so it never reveals the order. */
    public static void pile(String title, String emptyText, List<? extends BaseCard> cards) {
        Map<String, List<BaseCard>> copies = new TreeMap<>();
        for (BaseCard card : cards) copies.computeIfAbsent(card.getType() + card.getName(), k -> new ArrayList<>()).add(card);
        Overlay.ask(true, close -> panel(title, cards.isEmpty() ? emptyText : cards.size() + (cards.size() == 1 ? " card" : " cards"),
                cards.isEmpty() ? null : cardGrid(copies.values().stream().map(same -> {
                    CardView view = CardView.of(same.get(0), CARD).onSelect(() -> card(same.get(0), null, null));
                    return (Node) (same.size() == 1 ? view : view.withCount(same.size()));
                }).toList()),
                button("Close", "primary", () -> close.accept(true))));
    }

    public static void objectivePile(List<Objective> objectives) {
        List<Objective> sorted = objectives.stream().sorted(Comparator.comparing(Objective::getName)).toList();
        Overlay.ask(true, close -> panel("Objectives still to come",
                objectives.isEmpty() ? "Every objective is already on the table." : objectives.size() + " left",
                objectives.isEmpty() ? null : cardGrid(sorted.stream()
                        .map(o -> (Node) CardView.of(o, CARD).onSelect(() -> objective(o, null, null))).toList()),
                button("Close", "primary", () -> close.accept(true))));
    }

    // ==========================================
    // Help and Settings
    // ==========================================

    /** The rules on one page. Details are in the {@link Rulebook}. */
    public static void help() {
        boolean more = Overlay.ask(false, close -> {
            VBox rules = new VBox(13,
                    step("Win", "Defeat 3 objectives, or finish a party with all six classes: your leader and 5 Heroes."),
                    classLegend(),
                    step("On your turn", "Spend 3 action points. Draw a card, play a card or use an ability for 1 each, attack an objective for 2, or swap your hand for 5 new cards for 3."),
                    step("Click a card", "It shows what the card does and what you can do with it. Faded cards cannot be played right now."),
                    step("Roll two dice", "Reach the number in the card's corner, such as 8+. Anyone may change a roll with a Modifier card."),
                    step("Watch out", "Other players can challenge the Heroes you play."));
            return panel("How to play", null, rules,
                    button("Close", "primary", () -> close.accept(false)),
                    button("Open the rulebook", "quiet", () -> close.accept(true)));
        });
        if (more) Rulebook.open();
    }

    private static Node step(String name, String text) {
        return new VBox(2, styled(new Label(name), "fact-name"), RichText.rules(text, 560));
    }

    /** What a player can do from the pause menu. */
    public enum PauseChoice { RESUME, RESTART, CHANGE_PLAYERS, QUIT }

    /** Shows the pause menu. Leaving the game is confirmed first. */
    public static PauseChoice pause() {
        while (true) {
            PauseChoice choice = Overlay.ask(PauseChoice.RESUME, close -> {
                VBox list = new VBox(10,
                        wide(button("Resume", "primary", () -> close.accept(PauseChoice.RESUME))),
                        wide(button("How to play", "quiet", Dialogs::help)),
                        wide(button("Rulebook", "quiet", Rulebook::open)),
                        wide(button("Settings", "quiet", Dialogs::settings)),
                        wide(button("Restart game", "quiet", () -> close.accept(PauseChoice.RESTART))),
                        wide(button("Change players", "quiet", () -> close.accept(PauseChoice.CHANGE_PLAYERS))),
                        wide(button("Quit", "quiet", () -> close.accept(PauseChoice.QUIT))));
                return panel("Paused", null, list);
            });
            boolean leave = switch (choice) {
                case RESUME -> true;
                case RESTART -> confirmLeaving("Restart the game?", "Restart game", "Everyone keeps their name, and new cards are dealt.");
                case CHANGE_PLAYERS -> confirmLeaving("Change players?", "Change players", "You go back to the start screen.");
                case QUIT -> confirmLeaving("Quit the game?", "Quit", "The game closes.");
            };
            if (leave) return choice;
        }
    }

    private static boolean confirmLeaving(String title, String action, String result) {
        return Overlay.ask(false, close -> panel(title, result + " The current game cannot be recovered.", null,
                button("Keep playing", "primary", () -> close.accept(false)),
                button(action, "quiet", () -> close.accept(true))));
    }

    private static Button wide(Button button) {
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    public static void settings() {
        Overlay.ask(true, close -> {
            CheckBox mute = new CheckBox("Mute all sound");
            mute.setSelected(Settings.muted());
            mute.selectedProperty().addListener((o, was, now) -> Settings.setMuted(now));
            CheckBox fast = new CheckBox("Skip animations");
            fast.setSelected(Settings.fastRolls());
            fast.selectedProperty().addListener((o, was, now) -> Settings.setFastRolls(now));

            CheckBox large = new CheckBox("Large text");
            large.setSelected(Settings.largeText());
            large.selectedProperty().addListener((o, was, now) -> Settings.setLargeText(now));

            Slider effects = slider(Settings.effects(), Settings::setEffects);
            // Play a sample when the slider is let go.
            effects.setOnMouseReleased(e -> SoundManager.play(Sound.EQUIP));
            VBox rows = new VBox(14,
                    styled(new Label("Sound effects"), "fact-name"), effects,
                    styled(new Label("Music"), "fact-name"), slider(Settings.music(), Settings::setMusic), mute, fast, large);
            return panel("Settings", null, rows, button("Close", "primary", () -> close.accept(true)));
        });
    }

    private static Slider slider(double value, DoubleConsumer onChange) {
        Slider slider = new Slider(0, 1, value);
        slider.setPrefWidth(320);
        slider.valueProperty().addListener((o, was, now) -> onChange.accept(now.doubleValue()));
        return slider;
    }

    // ==========================================
    // Building Blocks
    // ==========================================

    public static Button button(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setDefaultButton("primary".equals(styleClass));
        button.setOnAction(e -> {
            SoundManager.play(Sound.CLICK);
            action.run();
        });
        return button;
    }

    static Region panel(String title, String message, Node content, Button... buttons) {
        VBox panel = new VBox(16, styled(new Label(title), "title"));
        panel.getStyleClass().add("panel");
        panel.setMinWidth(420);
        if (message != null) panel.getChildren().add(wrapped(message, 520));
        if (content != null) panel.getChildren().add(content);
        if (buttons.length > 0) {
            HBox row = new HBox(10, buttons);
            row.setAlignment(Pos.CENTER_LEFT);
            panel.getChildren().add(row);
        }
        return panel;
    }

    private static Node cardGrid(List<Node> cards) {
        int columns = Math.min(7, Math.max(cards.size(), 1));
        FlowPane grid = new FlowPane(GAP, GAP);
        grid.getChildren().setAll(cards);
        grid.setPrefWrapLength(columns * (CARD + GAP));
        grid.getStyleClass().add("card-grid");
        if (cards.size() <= 14) return grid;

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefSize(columns * (CARD + GAP) + 34, 3 * (CARD * CardView.RATIO + GAP));
        return scroll;
    }

    private static Node centered(Node node) {
        HBox box = new HBox(node);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private static Node fact(String name, String text) {
        return new VBox(2, styled(new Label(name), "fact-name"), RichText.rules(text, 330));
    }

    private static Node classFact(String name, UnitClass unitClass) {
        return new VBox(4, styled(new Label(name), "fact-name"), new Label(unitClass.toString(), ClassIcon.of(unitClass, 26)));
    }

    static Node classLegend() {
        HBox row = new HBox(14);
        for (UnitClass unitClass : UnitClass.values()) {
            row.getChildren().add(new Label(unitClass.toString(), ClassIcon.of(unitClass, 22)));
        }
        return new VBox(5, styled(new Label("Classes"), "fact-name"), row);
    }

    private static Label wrapped(String text, double width) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(width);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    private static <T extends Node> T styled(T node, String styleClass) {
        node.getStyleClass().add(styleClass);
        return node;
    }
}
