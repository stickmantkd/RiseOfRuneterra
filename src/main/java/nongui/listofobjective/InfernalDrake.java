package nongui.listofobjective;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Infernal Drake" Objective Card.
 * <p>
 * The flames of war fuel your power and destruction.
 * Requirement: Requires at least 1 Hero and 1 Fighter.
 * Prize: Each time you roll for a Challenge card, +1 to your roll.
 * Punishment: DISCARD 2 cards.
 */
public class InfernalDrake extends Objective {

    /**
     * Constructs a new Infernal Drake objective with its requirements and penalties.
     */
    public InfernalDrake() {
        super(
                "Infernal Drake",
                "The flames of war fuel your power and destruction.",
                8,
                12
        );
        setRequirementDescription("Requires at least 1 Hero and 1 Fighter.");
        setPrizeDescription("8+ | Each time you roll for a Challenge card, +1 to your roll.");
        setPunishmentDescription("7- | DISCARD 2 cards.");
    }

    @Override
    public boolean canTry(Player player) {
        boolean hasFighter = false;
        int heroCount = 0;

        for (HeroCard hero : player.getOwnedHero()) {
            if (hero != null) {
                heroCount++;
                if (hero.getUnitClass() == UnitClass.Fighter) {
                    hasFighter = true;
                }
            }
        }
        return heroCount >= 1 && hasFighter;
    }

    @Override
    public UnitClass getRequiredClass() {
        return UnitClass.Fighter;
    }

    @Override
    public void grantPrize(Player player) {
        GameEngine.ui().showStatus("Prize: " + getPrizeDescription());
        player.addPermanentChallengeBonus(1);
    }

    @Override
    public void grantPunishment(Player player) {
        GameplayUtils.discardCards(player, 2, getName());
    }
}
