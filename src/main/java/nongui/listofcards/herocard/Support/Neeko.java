package nongui.listofcards.herocard.Support;

import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Neeko" Hero Card.
 * <p>
 * <b>Ability: Inherent Glamour</b><br>
 * Requirement: Roll 6+<br>
 * Effect: Choose an opponent and steal one of their Hero cards.
 * In exchange, Neeko leaves your party and joins the target player's party.
 * <p>
 * <i>Neeko trick opponents by taking their best ally and leaving herself in their place.</i>
 */
public class Neeko extends HeroCard {
    public Neeko() {
        super(
                "Neeko",
                "Neeko is not a sad tomato. She is a strong tomato!",
                "Inherent Glamour: Roll 6+. Choose a player. STEAL a Hero from that player and move this card to their Party.",
                UnitClass.Support,
                6
        );
    }

    /**
     * Executes the Inherent Glamour ability.
     * <p>
     * Logic Flow:
     * 1. Target Selection: Find opponents with at least one hero.
     * 2. Identity Theft: Select a specific hero from the opponent's board.
     * 3. Swap Process:
     * - Neeko is removed from the owner's board.
     * - The stolen hero is removed from the target's board.
     * - The stolen hero is added to the owner's board.
     * - Neeko is added to the target's board.
     * * @param player The player who activated Neeko's ability.
     */
    @Override
    public void useAbility(Player player) {
        Player target = GameChoice.selectPlayer(player, GameplayUtils.opponentsWithHeroes(player), "Choose a player to SWAP Heroes with");
        if (target == null) return;

        int heroIndex = GameChoice.selectHeroCard(player, target, "Choose a Hero to take");
        if (heroIndex == -1) return;

        // Neeko leaves first so the stolen Hero always has a free slot.
        for (int i = 0; i < player.getOwnedHero().length; i++) {
            if (player.getHeroCard(i) == this) player.removeHeroCard(i);
        }
        GameplayUtils.stealHero(player, target, heroIndex);
        target.addHeroCard(this);
        setOwner(target);
        GameEngine.ui().refresh();
    }
}
