package nongui.listofobjective;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Rift Herald" Objective Card.
 * <p>
 * Shelly is ready to charge and shatter their defenses.
 * Requirement: Requires at least 1 Hero and 1 Assassin.
 * Prize: Item cards you play cannot be challenged.
 * Punishment: DISCARD 2 cards.
 */
public class RiftHerald extends Objective {

    /**
     * Constructs a new Rift Herald objective with its requirements and penalties.
     */
    public RiftHerald() {
        super(
                "Rift Herald",
                "Shelly is ready to charge and shatter their defenses.",
                8,
                12
        );
        setRequirementDescription("Requires at least 1 Hero and 1 Assassin.");
        setPrizeDescription("8+ | Cards you play cannot be challenged.");
        setPunishmentDescription("7- | DISCARD 2 cards.");
    }

    @Override
    public boolean canTry(Player player) {
        boolean hasAssassin = false;
        int heroCount = 0;

        for (HeroCard hero : player.getOwnedHero()) {
            if (hero != null) {
                heroCount++;
                if (hero.getUnitClass() == UnitClass.Assassin) {
                    hasAssassin = true;
                }
            }
        }
        return heroCount >= 1 && hasAssassin;
    }

    @Override
    public UnitClass getRequiredClass() {
        return UnitClass.Assassin;
    }

    @Override
    public void grantPrize(Player player) {
        GameEngine.ui().showStatus("Prize: " + getPrizeDescription());
        player.setPermanentlyUnchallengeable(true);
    }

    @Override
    public void grantPunishment(Player player) {
        GameplayUtils.discardCards(player, 2, getName());
    }
}
