package nongui.listofcards.herocard.Fighter;

import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Fiora" Hero Card.
 * <p>
 * <b>Ability: Riposte</b><br>
 * Requirement: Roll 8+<br>
 * Effect: Target any player and select one Hero card from their board to be DESTROYED.
 * <p>
 * <i>Fiora excels at removing key threats directly from the battlefield.</i>
 */
public class Fiora extends HeroCard {

    /**
     * Constructs Fiora with her base stats and duelist flavor text.
     */
    public Fiora() {
        super(
                "Fiora",
                "I demand satisfaction.",
                "Riposte: Roll 8+. DESTROY a Hero card.",
                UnitClass.Fighter,
                8
        );
    }

    /**
     * Executes Fiora's Riposte ability.
     * <p>
     * Logic Flow:
     * 1. Player selects a target opponent.
     * 2. System validates if the target has heroes on the board.
     * 3. Player selects a specific hero to destroy.
     * 4. The hero is removed from the board and sent to the discard pile.
     * * @param player The player who activated Fiora's ability.
     */
    @Override
    public void useAbility(Player player) {
        Player target = GameChoice.selectPlayer(player, GameplayUtils.playersWithHeroes(), "Choose whose Hero to DESTROY");
        if (target == null) return;

        int heroIndex = GameChoice.selectHeroCard(player, target, "Choose a Hero to DESTROY");
        if (heroIndex == -1) return;

        GameplayUtils.destroyHero(target, heroIndex);
    }
}
