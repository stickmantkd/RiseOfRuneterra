package nongui.seat;

import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;

/**
 * A Hero on the table, which every player can see.
 *
 * @param seat         The seat of its owner.
 * @param slot         Its place in the owner's party.
 * @param abilityReady Whether its ability can still be used this turn.
 * @param item         The name of its Item, or null.
 */
public record HeroInfo(int seat, int slot, String name, UnitClass unitClass, int rollTarget, boolean abilityReady, String item) {

    static HeroInfo of(int seat, int slot, Player owner) {
        HeroCard hero = owner.getHeroCard(slot);
        return new HeroInfo(seat, slot, hero.getName(), hero.getUnitClass(), hero.getRollTarget(), hero.canUseAbility(),
                hero.getItem() == null ? null : hero.getItem().getName());
    }
}
