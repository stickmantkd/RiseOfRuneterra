package nongui.listofobjective;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Baron Nashor" Objective Card.
 * <p>
 * His barony is rather small. Just large enough to accommodate only him, really.
 * Requirement: Have 3 Heroes.
 * Prize: Draw 5 cards.
 * Punishment: Sacrifice 1 Hero.
 */
public class BaronNashor extends Objective {

    /**
     * Constructs a new Baron Nashor objective with its requirements and penalties.
     */
    public BaronNashor() {
        super(
                "Baron Nashor",
                "His barony is rather small. Just large enough to accommodate only him, really.",
                10,
                12
        );
        setRequirementDescription("Requires at least 3 Heroes.");
        setPrizeDescription("10+ | DRAW 5 cards.");
        setPunishmentDescription("9- | SACRIFICE 1 Hero.");
    }

    @Override
    public boolean canTry(Player player) {
        int count = 0;
        for (HeroCard h : player.getOwnedHero()) {
            if (h != null) {
                count++;
            }
        }
        return count >= 3;
    }

    @Override
    public void grantPrize(Player player) {
        for (int i = 0; i < 5; i++) {
            player.drawRandomCard();
        }
    }

    @Override
    public void grantPunishment(Player player) {
        GameplayUtils.sacrificeHero(player, 1, getName());
    }
}
