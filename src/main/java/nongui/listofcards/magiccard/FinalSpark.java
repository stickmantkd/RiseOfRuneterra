package nongui.listofcards.magiccard;

import nongui.baseentity.Player;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.gamelogic.GameChoice;
import nongui.gameutils.GameplayUtils;
import java.util.List;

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
                "DISCARD a card, then DESTROY a Hero card."
        );
    }

    @Override
    protected boolean cast(Player player) {
        List<Player> targets = GameplayUtils.playersWithHeroes();
        if (player.handIsEmpty()) return fail("You need another card in hand to discard.");
        if (targets.isEmpty()) return fail("There are no Heroes to destroy.");

        // Pick the target before paying, so cancelling costs nothing.
        Player target = GameChoice.selectPlayer(player, targets, "Choose whose Hero to DESTROY");
        if (target == null) return false;
        int heroIndex = GameChoice.selectHeroCard(player, target, "Choose a Hero to DESTROY");
        if (heroIndex == -1) return false;

        GameplayUtils.discardCards(player, 1, "Final Spark");
        GameplayUtils.destroyHero(target, heroIndex);
        return true;
    }
}
