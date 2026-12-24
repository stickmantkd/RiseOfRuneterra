package nongui.listofcards.herocard.Assassin;

import nongui.gamelogic.Purpose;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Shaco" Hero Card.
 * <p>
 * <b>Ability: Hallucinate</b><br>
 * Requirement: Roll 9+ (Note: Description says 7+, but internal logic is set to 9)<br>
 * Effect: Steals a Hero Card from another player's board and places it
 * onto the owner's board.
 * <p>
 * <i>Note: This ability requires an empty slot on the owner's board to function.</i>
 */
public class Shaco extends HeroCard {

    /**
     * Constructs Shaco with his base stats and deceptive flavor text.
     */
    public Shaco(){
        super(
                "Shaco",
                "The joke's on you!",
                // Adjusted description to match actual code logic (Stealing a Hero)
                "Hallucinate: Steal a Hero from another player.",
                UnitClass.Assassin,
                9
        );
    }

    /**
     * Executes Shaco's ability to steal a hero from an opponent.
     * <p>
     * Logic Flow:
     * 1. Check for available space in owner's party.
     * 2. Identify players with non-empty boards.
     * 3. Prompt user to select a target player and then a specific hero.
     * 4. Transfer ownership of the selected hero.
     * * @param player The player who activated Shaco's ability.
     */
    @Override
    public void useAbility(Player player) {
        if (!player.hasHeroSpace()) {
            GameEngine.ui().showMessage("Hallucinate", "Your party is full, so no Hero can be stolen.");
            return;
        }
        GameChoice.Target target = GameChoice.selectHero(player, Purpose.STEAL_HERO, "Hallucinate", "Choose a Hero to steal", GameplayUtils.opponentsWithHeroes(player));
        if (target != null) GameplayUtils.stealHero(player, target.owner(), target.slot());
    }
}
