package nongui.listofcards.magiccard;

import nongui.gamelogic.Purpose;
import nongui.baseentity.Player;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.gamelogic.GameChoice;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Final Spark" Magic Card.
 * <p>
 * DEMACIA!!!
 * Effect: DISCARD a card, then DESTROY a Hero card.
 */
public class FinalSpark extends MagicCard {

    /**
     * Constructs a new Final Spark card with its identity and effect text.
     */
    public FinalSpark() {
        super(
                "Final Spark",
                "DEMACIA!!!",
                "Discard a card, then destroy any Hero."
        );
    }

    @Override
    protected boolean cast(Player player) {
        // Pick the target before paying, so cancelling costs nothing.
        GameChoice.Target target = GameChoice.selectHero(player, Purpose.DESTROY_HERO, "Final Spark", "Choose a Hero to destroy", GameplayUtils.playersWithHeroes());
        if (target == null) return false;

        GameplayUtils.discardCards(player, 1, "Final Spark");
        GameplayUtils.destroyHero(target.owner(), target.slot());
        return true;
    }

    @Override
    public String whyUnplayable(Player player) {
        if (otherCards(player) < 1) return "You need another card in hand to discard.";
        if (GameplayUtils.playersWithHeroes().isEmpty()) return "There are no Heroes to destroy.";
        return null;
    }
}
