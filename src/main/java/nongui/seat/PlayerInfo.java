package nongui.seat;

import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.properties.UnitClass;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * What everyone can see about a player. It has the number of cards in hand, never the cards.
 *
 * @param rollBonus            Added to all of the player's rolls this turn.
 * @param cannotBeChallenged   Whether the Heroes they play are protected.
 * @param defeatedObjectives   The names of the objectives they have defeated.
 */
public record PlayerInfo(int seat, String name, String leader, UnitClass leaderClass, int handSize, int rollBonus,
                         boolean cannotBeChallenged, List<String> defeatedObjectives, List<HeroInfo> heroes) {

    static PlayerInfo of(int seat, Player player) {
        List<String> defeated = new ArrayList<>();
        for (Objective objective : player.getOwnedObjectives()) {
            if (objective != null) defeated.add(objective.getName());
        }
        List<HeroInfo> heroes = new ArrayList<>();
        for (int slot = 0; slot < player.getOwnedHero().length; slot++) {
            if (player.getHeroCard(slot) != null) heroes.add(HeroInfo.of(seat, slot, player));
        }
        return new PlayerInfo(seat, player.getName(), player.getOwnedLeader().getName(), player.getOwnedLeader().getUnitClass(),
                player.getCardsInHand().size(), player.getRollBonus(), player.isUnchallengeable(), List.copyOf(defeated), List.copyOf(heroes));
    }

    /** The classes in the party, including the leader's. Six of them win the game. */
    public Set<UnitClass> classes() {
        Set<UnitClass> classes = EnumSet.of(leaderClass);
        for (HeroInfo hero : heroes) classes.add(hero.unitClass());
        return classes;
    }
}
