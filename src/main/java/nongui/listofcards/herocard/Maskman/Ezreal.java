package nongui.listofcards.herocard.Maskman;

import nongui.gamelogic.Purpose;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.Itemcard.ItemCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "Ezreal" Hero Card.
 * <p>
 * <b>Ability: Prodigal Explorer</b><br>
 * Requirement: Roll 8+<br>
 * Effect: DRAW 2 cards. If at least one of the drawn cards is an Item card,
 * you may choose to play one of those Item cards immediately for free.
 * <p>
 * <i>Ezreal excels at rapid equipment scaling, allowing players to gear up heroes mid-turn.</i>
 */
public class Ezreal extends HeroCard {

    /**
     * Constructs Ezreal with his base stats and explorer's spirit flavor text.
     */
    public Ezreal() {
        super(
                "Ezreal",
                "Time for a true display of skill!",
                "Prodigal Explorer: Draw 2 cards. If you drew an Item, you may play one for free.",
                UnitClass.Maskman,
                8
        );
    }

    /**
     * Executes the Prodigal Explorer ability.
     * <p>
     * Logic Flow:
     * 1. Records initial hand size to track newly drawn cards.
     * 2. Draws 2 random cards from the deck.
     * 3. Scans newly drawn cards for ItemCard instances.
     * 4. Interaction: If an Item is found, prompts the player via ChoiceDialog to play it immediately.
     * 5. Resolution: If played, triggers the Item's playCard() logic; otherwise, keeps cards in hand.
     * * @param player The player who activated Ezreal's ability.
     */
    @Override
    public void useAbility(Player player) {
        List<BaseCard> before = new ArrayList<>(player.getCardsInHand());
        player.drawRandomCard();
        player.drawRandomCard();

        List<BaseCard> items = new ArrayList<>();
        for (BaseCard card : player.getCardsInHand()) {
            if (card instanceof ItemCard item && !before.contains(card) && item.whyUnplayable(player) == null) items.add(card);
        }
        if (items.isEmpty()) return;

        int choice = GameChoice.selectCard(player, Purpose.PLAY_FREE, "Prodigal Explorer", "Play one drawn Item now? Cancel to keep it.", items);
        if (choice == -1) return;

        ItemCard chosen = (ItemCard) items.get(choice);
        player.removeCardFromHand(chosen);
        if (!chosen.playCard(player)) player.addCardToHand(chosen);
    }
}
