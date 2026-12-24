package nongui.listofcards.herocard.Fighter;

import nongui.gamelogic.Purpose;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Volibear" Hero Card.
 * <p>
 * <b>Ability: Thundering Smash</b><br>
 * Requirement: Roll 5+<br>
 * Effect: Target another player. That player must choose and DISCARD 2 cards from their hand.
 * <p>
 * <i>Volibear brings the storm to suppress his enemies' options early on.</i>
 */
public class Volibear extends HeroCard {

    /**
     * Constructs Volibear with his base stats and thunderous flavor text.
     */
    public Volibear(){
        super(
                "Volibear",
                "I am the storm!",
                "Thundering Smash: Choose any player. They discard 2 cards.",
                UnitClass.Fighter,
                5
        );
    }

    /**
     * Executes the Thundering Smash ability.
     * <p>
     * Logic Flow:
     * 1. Filter out the current player to identify valid opponents.
     * 2. Prompt the current player to select a target opponent.
     * 3. Force the target opponent to select and discard up to 2 cards via GameChoice.
     * * @param player The player who activated Volibear's ability.
     */
    @Override
    public void useAbility(Player player) {
        Player target = GameChoice.selectPlayer(player, Purpose.MAKE_DISCARD, GameplayUtils.playersWithCards(), "Choose a player who discards 2 cards");
        if (target == null) return;

        GameplayUtils.discardCards(target, 2, "Thundering Smash");
    }
}
