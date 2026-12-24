package nongui.listofcards.magiccard;

import nongui.gamelogic.Purpose;
import nongui.baseentity.Player;
import nongui.baseentity.cards.Itemcard.ItemCard;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;
import java.util.Arrays;

/**
 * Represents the "Howling Gale" Magic Card.
 * <p>
 * And you thought it was just a breeze!
 * Effect: Return an Item card equipped to any player's Hero card to that player's hand, then DRAW a card.
 */
public class HowlingGale extends MagicCard {

    /**
     * Constructs a new Howling Gale card with its identity and effect text.
     */
    public HowlingGale() {
        super(
                "Howling Gale",
                "And you thought it was just a breeze!",
                "Return an equipped Item to the hand of the Hero's owner, then draw a card."
        );
    }

    @Override
    protected boolean cast(Player player) {
        GameChoice.Target target = GameChoice.selectHero(player, Purpose.RETURN_ITEM, "Howling Gale", "Choose a Hero whose Item returns to its owner's hand",
                GameplayUtils.playersWithHeroes(), hero -> hero.getItem() != null, false);
        if (target == null) return false;

        ItemCard item = target.hero().getItem();
        target.hero().unEquipItem();
        target.owner().addCardToHand(item);
        GameEngine.ui().showStatus(item.getName() + " returned to " + target.owner().getName() + "'s hand.");
        player.drawRandomCard();
        GameEngine.ui().refresh();
        return true;
    }

    @Override
    public String whyUnplayable(Player player) {
        boolean anyItem = GameplayUtils.playersWithHeroes().stream()
                .flatMap(owner -> Arrays.stream(owner.getOwnedHero())).anyMatch(hero -> hero != null && hero.getItem() != null);
        return anyItem ? null : "No Hero has an Item to return.";
    }
}
