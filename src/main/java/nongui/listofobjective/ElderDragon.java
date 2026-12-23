package nongui.listofobjective;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Elder Dragon" Objective Card.
 * <p>
 * The Aspect of Dragon transcends all, granting absolute authority.
 * Requirement: Requires at least 4 Hero cards on your board.
 * Prize: MAX Action Points +1 (Permanent).
 * Punishment: Sacrifice (DISCARD) 1 of your Hero cards.
 */
public class ElderDragon extends Objective {

    /**
     * Constructs a new Elder Dragon objective with its requirements and penalties.
     */
    public ElderDragon() {
        super(
                "Elder Dragon",
                "The Aspect of Dragon transcends all, granting absolute authority.",
                10,
                20
        );
        setRequirementDescription("At least 4 Heroes in your party.");
        setPrizeDescription("You have 1 more action point every turn.");
        setPunishmentDescription("Sacrifice a Hero.");
    }

    @Override
    public boolean canTry(Player player) {
        int count = 0;
        for (HeroCard h : player.getOwnedHero()) {
            if (h != null) {
                count++;
            }
        }
        return count >= 4;
    }

    @Override
    public void grantPrize(Player player) {
        GameEngine.ui().showStatus("Prize: " + getPrizeDescription());

        player.setMaxActionPoint(player.getMaxActionPoint() + 1);
        player.setActionPoint(player.getMaxActionPoint());
    }

    @Override
    public void grantPunishment(Player player) {
        GameplayUtils.sacrificeHero(player, 1, getName());
    }
}
