package nongui.listofcards.magiccard;

import nongui.gamelogic.Purpose;
import nongui.baseentity.Player;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.gamelogic.GameChoice;
import nongui.gameutils.GameplayUtils;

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
                "Discard 2 cards, then steal a Hero from another player."
        );
    }

    @Override
    protected boolean cast(Player player) {
        // Pick the target before paying, so cancelling costs nothing.
        GameChoice.Target target = GameChoice.selectHero(player, Purpose.STEAL_HERO, "Charm", "Choose a Hero to steal", GameplayUtils.opponentsWithHeroes(player));
        if (target == null) return false;

        GameplayUtils.discardCards(player, 2, "Charm");
        GameplayUtils.stealHero(player, target.owner(), target.slot());
        return true;
    }

    @Override
    public String whyUnplayable(Player player) {
        if (otherCards(player) < 2) return "You need 2 other cards in hand to discard.";
        if (!player.hasHeroSpace()) return "Your party is full, so there is no room for a stolen Hero.";
        if (GameplayUtils.opponentsWithHeroes(player).isEmpty()) return "No other player has a Hero to steal.";
        return null;
    }
}
