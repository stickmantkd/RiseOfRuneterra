package nongui.listofcards.herocard.Assassin;

import nongui.gamelogic.Purpose;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents the "Talon" Hero Card.
 * <p>
 * <b>Ability: Cutthroat</b><br>
 * Requirement: Roll 6+<br>
 * Effect: Steals up to 2 random cards from a selected opponent's hand.
 * If 2 cards are stolen, the player must choose one to discard, keeping the other.
 */
public class Talon extends HeroCard {

    /**
     * Constructs Talon with his base stats and lethal description.
     */
    public Talon(){
        super(
                "Talon",
                "Live by the blade, die by the blade.",
                "Cutthroat: Take 2 random cards from another player's hand, then discard one of them. If they have only one card, you keep it.",
                UnitClass.Assassin,
                6
        );
    }

    /**
     * Executes Talon's ability to raid an opponent's hand.
     * <p>
     * Logic Flow:
     * 1. Target selection (Opponent with cards).
     * 2. Randomly pull up to 2 cards.
     * 3. Interaction: If 2 cards pulled, prompt user to discard one via GUI.
     * 4. Resolution: Add remaining card(s) to owner's hand.
     * * @param player The player who activated Talon's ability.
     */
    @Override
    public void useAbility(Player player) {
        Player target = GameChoice.selectPlayer(player, Purpose.TAKE_CARDS_FROM, GameplayUtils.opponentsWithCards(player), "Choose a player to pull cards from");
        if (target == null) return;

        Random random = new Random();
        List<BaseCard> pulled = new ArrayList<>();
        while (pulled.size() < 2 && !target.handIsEmpty()) {
            pulled.add(target.getCardInHand(random.nextInt(target.getCardsInHand().size())));
        }

        // The discard is only required when two cards were pulled.
        if (pulled.size() == 2) {
            int choice = GameChoice.selectCard(player, Purpose.DISCARD, "Cutthroat", "Choose one of the cards to discard", pulled);
            GameEngine.deck.discardCard(pulled.remove(Math.max(choice, 0)));
        }
        GameEngine.ui().showStatus(player.getName() + " pulled cards from " + target.getName() + "'s hand.");
        pulled.forEach(player::addCardToHand);
        GameEngine.ui().refresh();
    }
}
