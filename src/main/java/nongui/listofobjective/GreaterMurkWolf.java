package nongui.listofobjective;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Greater Murk Wolf" Objective Card.
 * <p>
 * A vicious, two-headed apex predator stalking the jungle.
 * Requirement: Requires at least 1 Hero and 1 Mage.
 * Prize: Each time you DRAW a Magic card, you may play it immediately.
 * Punishment: DISCARD 2 cards.
 */
public class GreaterMurkWolf extends Objective {

    /**
     * Constructs a new Greater Murk Wolf objective with its requirements and penalties.
     */
    public GreaterMurkWolf() {
        super(
                "Greater Murk Wolf",
                "A vicious, two-headed apex predator stalking the jungle.",
                8,
                12
        );
        setRequirementDescription("Requires at least 1 Hero and 1 Mage.");
        setPrizeDescription("8+ | Each time you DRAW a Magic card, you may play it immediately.");
        setPunishmentDescription("7- | DISCARD 2 cards.");
    }

    @Override
    public boolean canTry(Player player) {
        boolean hasMage = false;
        int heroCount = 0;

        for (HeroCard hero : player.getOwnedHero()) {
            if (hero != null) {
                heroCount++;
                if (hero.getUnitClass() == UnitClass.Mage) {
                    hasMage = true;
                }
            }
        }
        return heroCount >= 1 && hasMage;
    }

    @Override
    public UnitClass getRequiredClass() {
        return UnitClass.Mage;
    }

    @Override
    public void grantPrize(Player player) {
        GameEngine.ui().showStatus("Prize: " + getPrizeDescription());
        player.setCanPlayMagicInstantly(true);
    }

    @Override
    public void grantPunishment(Player player) {
        GameplayUtils.discardCards(player, 2, getName());
    }
}
