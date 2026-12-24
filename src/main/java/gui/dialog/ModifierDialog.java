package gui.dialog;

import gui.card.CardView;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.seat.SeatInteraction;
import nongui.gamelogic.GameInteraction.ModifierPlay;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * One prompt per roll for the whole table. Players look at their cards by holding a
 * button, so nobody else has to see them.
 */
public final class ModifierDialog {

    private ModifierDialog() {}

    /** @return The card to play, or null once nobody wants to change the roll. */
    public static ModifierPlay ask(Player roller, String purpose, int target) {
        while (true) {
            Player player = askTable(roller, purpose, target);
            if (player == null) return null;
            ModifierPlay play = askPlayer(player, roller, target);
            if (play != null) return play;
        }
    }

    /**
     * Every person is listed, even without a Modifier card, so the prompt does not
     * reveal who holds one.
     */
    private static Player askTable(Player roller, String purpose, int target) {
        // An array, because null is a real answer here: nobody.
        Player[] answer = Overlay.ask(new Player[1], close -> {
            Label total = new Label(String.valueOf(roller.getCurrentRoll()));
            total.getStyleClass().add("roll-total");
            Label result = new Label(resultNow(roller, target));
            result.getStyleClass().add(target == 0 ? "hint" : roller.getCurrentRoll() >= target ? "passing" : "failing");
            VBox score = new VBox(2, total, result);
            score.setAlignment(Pos.CENTER);

            FlowPane players = new FlowPane(8, 8);
            players.setPrefWrapLength(500);
            for (Player player : SeatInteraction.humans()) { // bots were asked before
                players.getChildren().add(Dialogs.button(player.getName(), "option", () -> close.accept(new Player[]{player})));
            }
            VBox content = new VBox(18, score, new Label("Who wants to change it? Press your name."), players);
            return Dialogs.panel(roller.getName() + "'s roll: " + purpose, null, content,
                    Dialogs.button("Nobody, continue", "primary", () -> close.accept(new Player[1])));
        });
        return answer[0];
    }

    private static String resultNow(Player roller, int target) {
        if (target == 0) return "The higher roll wins the challenge";
        return roller.getCurrentRoll() >= target ? "Succeeds: needs " + target + " or more" : "Fails: needs " + target + " or more";
    }

    /** @return The card to play, or null to go back to the table prompt. */
    private static ModifierPlay askPlayer(Player player, Player roller, int target) {
        List<ModifierCard> cards = new ArrayList<>();
        for (BaseCard card : player.getCardsInHand()) {
            if (card instanceof ModifierCard modifier) cards.add(modifier);
        }
        int[] picked = Overlay.ask(new int[]{-1}, close -> {
            Button back = Dialogs.button("Back", "quiet", () -> close.accept(new int[]{-1}));
            if (cards.isEmpty()) {
                return Dialogs.panel(player.getName(), "You have no Modifier cards.", null, back);
            }
            FlowPane row = new FlowPane(Dialogs.GAP, Dialogs.GAP);
            row.setAlignment(Pos.CENTER);
            row.setPrefWrapLength(5 * (Dialogs.CARD + Dialogs.GAP));
            List<Node> covers = new ArrayList<>();
            for (int i = 0; i < cards.size(); i++) {
                int index = i;
                CardView cover = CardView.faceDown(Dialogs.CARD);
                covers.add(cover);
                VBox column = new VBox(8, new StackPane(CardView.of(cards.get(i), Dialogs.CARD), cover),
                        Dialogs.button("Use card " + (i + 1), "option", () -> close.accept(new int[]{index})));
                column.setAlignment(Pos.CENTER);
                row.getChildren().add(column);
            }
            Button peek = Dialogs.button("Hold to see your cards", "primary", () -> { });
            peek.setDefaultButton(false);
            peek.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> covers.forEach(c -> c.setVisible(false)));
            peek.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> covers.forEach(c -> c.setVisible(true)));
            peek.addEventFilter(KeyEvent.KEY_PRESSED, e -> { if (e.getCode() == KeyCode.SPACE) covers.forEach(c -> c.setVisible(false)); });
            peek.addEventFilter(KeyEvent.KEY_RELEASED, e -> covers.forEach(c -> c.setVisible(true)));
            // Leaving the window while holding must not leave the cards visible.
            peek.focusedProperty().addListener((o, was, focused) -> { if (!focused) covers.forEach(c -> c.setVisible(true)); });
            return Dialogs.panel(player.getName(), "Hold the button to look at your Modifier cards, then choose one by its number.", row, peek, back);
        });
        return picked[0] == -1 ? null : askEffect(player, cards.get(picked[0]), roller, target);
    }

    /** The chosen card is about to be played, so it is shown openly. */
    private static ModifierPlay askEffect(Player player, ModifierCard card, Player roller, int target) {
        int effect = Overlay.ask(-1, close -> {
            HBox sides = new HBox(10);
            sides.setAlignment(Pos.CENTER);
            // A side worth 0 does nothing, so it is not offered.
            if (card.getPositiveModifier() != 0) sides.getChildren().add(side("+" + card.getPositiveModifier(), "raise", () -> close.accept(0)));
            if (card.getNegativeModifier() != 0) sides.getChildren().add(side("−" + Math.abs(card.getNegativeModifier()), "lower", () -> close.accept(1)));
            VBox content = new VBox(14, CardView.of(card, 150), sides);
            content.setAlignment(Pos.CENTER);
            String need = target == 0 ? "" : " It needs " + target + " or more.";
            return Dialogs.panel(player.getName() + ": use " + card.getName(),
                    roller.getName() + "'s roll is " + roller.getCurrentRoll() + "." + need, content,
                    Dialogs.button("Back", "quiet", () -> close.accept(-1)));
        });
        return effect == -1 ? null : new ModifierPlay(player, card, effect);
    }

    private static Button side(String text, String styleClass, Runnable action) {
        return Dialogs.button(text, styleClass, action);
    }
}
