package nongui.listofobjective;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Red Brambleback" Objective Card.
 * <p>
 * The Crest of Cinders empowers your strikes with burning fury.
 * Requirement: Requires at least 1 Hero and 1 Tank.
 * Prize: Each time you DRAW a Modifier card, you may reveal it and DRAW a second card.
 * Punishment: DISCARD 2 cards.
 */
public class RedBrambleback extends Objective {

    /**
     * Constructs a new Red Brambleback objective with its requirements and penalties.
     */
    public RedBrambleback() {
        super(
                "Red Brambleback",
                "The Crest of Cinders empowers your strikes with burning fury.",
                8,
                12
        );
        setRequirementDescription("Requires at least 1 Hero and 1 Tank.");
        setPrizeDescription("8+ | Each time you DRAW a Modifier card, you may reveal it and DRAW a second card.");
        setPunishmentDescription("7- | DISCARD 2 cards.");
    }

    @Override
    public boolean canTry(Player player) {
        boolean hasTank = false;
        int heroCount = 0;

        for (HeroCard hero : player.getOwnedHero()) {
            if (hero != null) {
                heroCount++;
                if (hero.getUnitClass() == UnitClass.Tank) {
                    hasTank = true;
                }
            }
        }
        return heroCount >= 1 && hasTank;
    }

    @Override
    public UnitClass getRequiredClass() {
        return UnitClass.Tank;
    }

    @Override
    public void grantPrize(Player player) {
        GameEngine.ui().showStatus("Prize: " + getPrizeDescription());
        player.setHasRedBuff(true);
    }

    @Override
    public void grantPunishment(Player player) {
        GameplayUtils.discardCards(player, 2, getName());
    }
}
