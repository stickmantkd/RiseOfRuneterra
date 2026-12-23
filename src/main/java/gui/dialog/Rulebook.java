package gui.dialog;

import gui.RichText;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The detailed rules, with advice and answers to unclear cases. */
public final class Rulebook {

    private static final double TEXT_WIDTH = 590;

    /** One rule: a short name and its explanation. */
    private record Rule(String name, String text) { }

    private static final Map<String, List<Rule>> CHAPTERS = new LinkedHashMap<>();

    static {
        CHAPTERS.put("Winning", List.of(
                new Rule("Three objectives", "You win as soon as you have defeated 3 objectives."),
                new Rule("Six classes", "You also win with all six classes in your party. Your leader counts as one, so you need 5 Heroes of the other five classes."),
                new Rule("When it is checked", "The game checks after each action of the player whose turn it is. If another player's card completes your party, you win after the first action of your own turn."),
                new Rule("Full party", "A party has 5 Hero places. A repeated class blocks the class win until you make room for the missing one.")));
        CHAPTERS.put("Your turn", List.of(
                new Rule("Action points", "You have 3 action points each turn. The turn ends when they are used up, or when you press End turn. Points are not saved for later."),
                new Rule("For 1 point", "Draw a card, play a Hero, Item or Magic card, or use the ability of a Hero in your party."),
                new Rule("For 2 points", "Attack an objective. The points are spent whether you win or lose."),
                new Rule("For 3 points", "Discard your whole hand and draw 5 new cards. You can do this with an empty hand too."),
                new Rule("Free actions", "When a card says you may play something for free, it costs no action points."),
                new Rule("Shortcuts", "D draws a card, E ends your turn, M mutes the sound, H opens the quick guide, F11 switches full screen, and Esc opens the menu or closes a panel."),
                new Rule("Cancelling", "If you cancel before choosing a target, a Magic or Item card returns to your hand and costs nothing. An ability that was already rolled is used up.")));
        CHAPTERS.put("Cards", List.of(
                new Rule("Heroes", "A Hero joins your party and rolls for its ability at once, for free. Later, you can use the ability once per turn for 1 action point, even if the roll fails."),
                new Rule("Items", "An Item goes on any Hero without one, in any party. Put helpful Items on your own Heroes and harmful ones on your opponents'. An Item cannot be replaced."),
                new Rule("Magic", "A Magic card works once, without a roll, and then goes to the discard pile."),
                new Rule("Modifiers and challenges", "These cards are not played as an action. The game asks when they can be used."),
                new Rule("Leaders", "Your leader's ability always works. Leaders are not Heroes: they cannot be stolen, destroyed or sacrificed, and they do not count for an objective's requirement."),
                new Rule("Empty deck", "When the deck runs out, the discard pile is shuffled into a new deck.")));
        CHAPTERS.put("Rolls", List.of(
                new Rule("Success", "Roll two dice and add your bonuses. You succeed if the total is equal to or higher than the number on the card. A total above 12 is fine."),
                new Rule("Changing a roll", "After each roll, the whole table is asked. Anyone may play any number of Modifier cards, on any roll. It ends when nobody wants to change it."),
                new Rule("Keeping cards secret", "Press your name, then hold the button to look at your Modifier cards. They are hidden again when you let go."),
                new Rule("Bonuses until the end of your turn", "These also count when you defend against a challenge during that turn. They add up.")));
        CHAPTERS.put("Challenges", List.of(
                new Rule("When", "Only Heroes can be challenged, when they are played from the hand. Items and Magic cards cannot."),
                new Rule("How it works", "The challenger spends a Challenge card and both players roll. If the challenger's roll is equal or higher, the Hero is discarded. The action point is still spent."),
                new Rule("Only once", "Each Hero can be challenged only once. The first player who accepts makes the challenge."),
                new Rule("Protection", "Braum protects you for one turn, and defeating Rift Herald protects you for the rest of the game.")));
        CHAPTERS.put("Objectives", List.of(
                new Rule("Requirement", "Three objectives are on the table. A class symbol means you need a Hero of that class. Your leader does not count. A green border means you can attack it now."),
                new Rule("Winning", "You keep the objective under your leader, and its prize works for the rest of the game. A new objective takes its place."),
                new Rule("Losing", "The objective stays on the table and strikes back."),
                new Rule("Safe forever", "Objectives you have defeated cannot be stolen or destroyed.")));
        CHAPTERS.put("Key words", List.of(
                new Rule("Draw", "Take a card from the deck into your hand."),
                new Rule("Discard", "Put a card from your hand on the discard pile."),
                new Rule("Sacrifice", "Put a Hero from your own party on the discard pile."),
                new Rule("Destroy", "Put any Hero on the discard pile, including your own. An Item on the Hero goes with it."),
                new Rule("Steal", "Move a Hero from another player's party into yours. Its Item comes with it. A stolen Hero was not destroyed or sacrificed."),
                new Rule("Any player, another player", "\"Any\" includes you and your Heroes. \"Another player\" does not.")));
        CHAPTERS.put("Advice", List.of(
                new Rule("Destroying your own Hero", "This can win the game. If your party is full but two Heroes share a class, destroy or sacrifice one to make room for the class you miss."),
                new Rule("Changing a class", "Items such as Giants Belt can give you a missing class, or spoil an opponent's party."),
                new Rule("Roll before you attack", "Use Ornn or Battle Fury first in your turn, then attack an objective with the bonus."),
                new Rule("Save Modifier cards", "They matter most on objectives and challenges. Look at the needed number before you spend one."),
                new Rule("Watch your opponents", "The slots under each leader show how many objectives a player has. Someone with 2 of 3 is one attack away from winning."),
                new Rule("A bad hand", "If you cannot play anything useful, a new hand costs 3 action points but gives you 5 cards. Drawing three times gives you 3 and keeps the old ones."),
                new Rule("Empty hand", "With no cards, you cannot be made to discard, but you also cannot challenge or change rolls.")));
    }

    private Rulebook() {}

    public static void open() {
        Overlay.ask(true, close -> {
            VBox page = new VBox(16);
            page.getStyleClass().add("rule-page");
            ScrollPane scroll = new ScrollPane(page);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scroll.setFitToWidth(true);
            scroll.setPrefSize(TEXT_WIDTH + 60, 480);

            VBox chapters = new VBox(6);
            chapters.setMinWidth(150);
            ToggleGroup group = new ToggleGroup();
            List<ToggleButton> buttons = new ArrayList<>();
            CHAPTERS.forEach((name, rules) -> {
                ToggleButton button = new ToggleButton(name);
                button.setToggleGroup(group);
                button.setMaxWidth(Double.MAX_VALUE);
                button.setAlignment(Pos.CENTER_LEFT);
                button.setOnAction(e -> {
                    button.setSelected(true);
                    show(page, name, rules);
                    scroll.setVvalue(0);
                });
                buttons.add(button);
            });
            chapters.getChildren().setAll(buttons);
            buttons.get(0).fire();
            return Dialogs.panel("Rulebook", null, new HBox(20, chapters, scroll),
                    Dialogs.button("Close", "primary", () -> close.accept(true)));
        });
    }

    private static void show(VBox page, String chapter, List<Rule> rules) {
        List<Node> content = new ArrayList<>();
        if (chapter.equals("Winning")) content.add(Dialogs.classLegend());
        for (Rule rule : rules) {
            Label name = new Label(rule.name());
            name.getStyleClass().add("fact-name");
            content.add(new VBox(3, name, RichText.rules(rule.text(), TEXT_WIDTH)));
        }
        page.getChildren().setAll(content);
    }
}
