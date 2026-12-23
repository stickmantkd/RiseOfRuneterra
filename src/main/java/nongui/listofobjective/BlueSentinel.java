package nongui.listofobjective;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Blue Sentinel" Objective Card.
 * <p>
 * The Crest of Insight grants you ultimate clarity and magical prowess.
 * Requirement: Requires at least 1 Hero and 1 Support.
 * Prize: Each time you roll for a Hero card's effect, +1 to your roll.
 * Punishment: DISCARD 2 cards.
 */
public class BlueSentinel extends Objective {

    /**
     * Constructs a new Blue Sentinel objective with its requirements and penalties.
     */
    public BlueSentinel() {
        super(
                "Blue Sentinel",
                "The Crest of Insight grants you ultimate clarity and magical prowess.",
                8,
                12
        );
        setRequirementDescription("Requires at least 1 Hero and 1 Support.");
        setPrizeDescription("8+ | Each time you roll for a Hero card's effect, +1 to your roll.");
        setPunishmentDescription("7- | DISCARD 2 cards.");
    }

    @Override
    public boolean canTry(Player player) {
        boolean hasSupport = false;
        int heroCount = 0;

        for (HeroCard hero : player.getOwnedHero()) {
            if (hero != null) {
                heroCount++;
                if (hero.getUnitClass() == UnitClass.Support) {
                    hasSupport = true;
                }
            }
        }
        return heroCount >= 1 && hasSupport;
    }

    @Override
    public UnitClass getRequiredClass() {
        return UnitClass.Support;
    }

    @Override
    public void grantPrize(Player player) {
        GameEngine.ui().showStatus("Prize: " + getPrizeDescription());
        player.addPermanentAbilityBonus(1);
    }

    @Override
    public void grantPunishment(Player player) {
        GameplayUtils.discardCards(player, 2, getName());
    }
}
