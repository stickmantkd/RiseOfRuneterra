package gui.screen;

import gui.card.CardView;
import gui.dialog.Dialogs;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Shows who won and how. */
public final class VictoryScreen extends VBox {

    public VictoryScreen(Player winner, Runnable playAgain, Runnable newPlayers, Runnable quit) {
        super(26);
        getStyleClass().add("victory");
        setAlignment(Pos.CENTER);

        Label title = new Label(winner.getName() + " wins");
        title.getStyleClass().add("game-title");
        boolean byObjectives = winner.isWinningByObjectives();
        Label how = new Label(byObjectives ? "Three objectives defeated." : "A party with all six classes.");

        HBox cards = new HBox(14, CardView.of(winner.getOwnedLeader(), 150));
        cards.setAlignment(Pos.CENTER);
        if (byObjectives) {
            for (Objective objective : winner.getOwnedObjectives()) {
                if (objective != null) cards.getChildren().add(CardView.of(objective, 150));
            }
        } else {
            for (HeroCard hero : winner.getOwnedHero()) cards.getChildren().add(CardView.of(hero, 150));
        }

        HBox buttons = new HBox(10, Dialogs.button("Play again", "primary", playAgain),
                Dialogs.button("Change players", "quiet", newPlayers), Dialogs.button("Quit", "quiet", quit));
        buttons.setAlignment(Pos.CENTER);
        getChildren().addAll(title, how, cards, buttons);
    }
}
