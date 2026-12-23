package nongui.listofobjective;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Freljordian Yeti" Objective Card.
 * <p>
 * A massive, relentless beast from the Howling Abyss.
 * Requirement: Requires at least 1 Hero and 1 Marksman.
 * Prize: Each time you DRAW an Item card, you may play it immediately.
 * Punishment: DISCARD 2 cards.
 */
public class FreljordianYeti extends Objective {

    /**
     * Constructs a new Freljordian Yeti objective with its requirements and penalties.
     */
    public FreljordianYeti() {
        super(
                "Freljordian Yeti",
                "A massive, relentless beast from the Howling Abyss.",
                8,
                12
        );
        setRequirementDescription("Requires at least 1 Hero and 1 Marksman.");
        setPrizeDescription("8+ | Each time you DRAW an Item card, you may play it immediately.");
        setPunishmentDescription("7- | DISCARD 2 cards.");
    }

    @Override
    public boolean canTry(Player player) {
        boolean hasMarksman = false;
        int heroCount = 0;

        for (HeroCard hero : player.getOwnedHero()) {
            if (hero != null) {
                heroCount++;
                if (hero.getUnitClass() == UnitClass.Maskman) {
                    hasMarksman = true;
                }
            }
        }
        return heroCount >= 1 && hasMarksman;
    }

    @Override
    public UnitClass getRequiredClass() {
        return UnitClass.Maskman;
    }

    @Override
    public void grantPrize(Player player) {
        GameEngine.ui().showStatus("Prize: " + getPrizeDescription());
        player.setCanPlayItemInstantly(true);
    }

    @Override
    public void grantPunishment(Player player) {
        GameplayUtils.discardCards(player, 2, getName());
    }
}
