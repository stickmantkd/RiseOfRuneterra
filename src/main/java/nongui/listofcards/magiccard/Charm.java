package nongui.listofcards.magiccard;

import nongui.baseentity.Player;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.gamelogic.GameChoice;
import nongui.gameutils.GameplayUtils;
import java.util.List;

/**
 * Represents the "Charm" Magic Card.
 * <p>
 * Don't you trust me?
 * Effect: DISCARD 2 cards, then STEAL a Hero card.
 */
public class Charm extends MagicCard {

    /**
     * Constructs a new Charm card with its identity and effect text.
     */
    public Charm() {
        super(
                "Charm",
                "Don't you trust me?",
                "DISCARD 2 cards, then STEAL a Hero card."
        );
    }

    @Override
    protected boolean cast(Player player) {
        List<Player> targets = GameplayUtils.opponentsWithHeroes(player);
        if (player.getCardsInHand().size() < 2) return fail("You need 2 other cards in hand to discard.");
        if (!player.hasHeroSpace()) return fail("Your party is full, so there is no room for a stolen Hero.");
        if (targets.isEmpty()) return fail("No other player has a Hero to steal.");

        // Pick the target before paying, so cancelling costs nothing.
        Player target = GameChoice.selectPlayer(player, targets, "Choose a player to STEAL a Hero from");
        if (target == null) return false;
        int heroIndex = GameChoice.selectHeroCard(player, target, "Choose a Hero to STEAL");
        if (heroIndex == -1) return false;

        GameplayUtils.discardCards(player, 2, "Charm");
        GameplayUtils.stealHero(player, target, heroIndex);
        return true;
    }
}
