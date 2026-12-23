package nongui.listofcards.magiccard;

import nongui.baseentity.Player;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Pick a Card" Magic Card.
 * <p>
 * Lady Luck is smilin'.
 * Effect: DRAW 3 cards and DISCARD a card.
 */
public class PickACard extends MagicCard {

    /**
     * Constructs a new Pick a Card card with its identity and effect text.
     */
    public PickACard() {
        super(
                "Pick a Card",
                "Lady Luck is smilin'.",
                "Draw 3 cards, then discard a card."
        );
    }

    @Override
    protected boolean cast(Player player) {
        for (int i = 0; i < 3; i++) player.drawRandomCard();
        GameplayUtils.discardCards(player, 1, "Pick a Card");
        return true;
    }
}
