package nongui.listofcards.herocard.Assassin;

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
                "Hallucinate: Roll 9+. STEAL a Hero card from another player's board.",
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

        Player target = GameChoice.selectPlayer(player, GameplayUtils.opponentsWithHeroes(player), "Choose a player to STEAL a Hero from");
        if (target == null) return;

        int heroIndex = GameChoice.selectHeroCard(player, target, "Choose a Hero to STEAL");
        if (heroIndex == -1) return;

        GameplayUtils.stealHero(player, target, heroIndex);
    }
}
