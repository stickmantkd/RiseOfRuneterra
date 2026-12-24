package nongui.listofcards.herocard.Maskman;

import nongui.gamelogic.Purpose;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Caitlyn" Hero Card.
 * <p>
 * <b>Ability: Ace in the Hole</b><br>
 * Requirement: Roll 9+<br>
 * Effect: Target an opponent to DESTROY one of their Hero cards, then DRAW a card.
 * <p>
 * <i>Caitlyn provides high-impact removal paired with card advantage,
 * making her a high-priority threat on the board.</i>
 */
public class Caitlyn extends HeroCard {

    /**
     * Constructs Caitlyn with her base stats and law-enforcement flavor text.
     */
    public Caitlyn(){
        super(
                "Caitlyn",
                "Meet the long gun of the law.",
                "Ace in the Hole: Destroy any Hero, then draw a card.",
                UnitClass.Maskman,
                9
        );
    }

    /**
     * Executes the Ace in the Hole ability.
     * <p>
     * Logic Flow:
     * 1. Target identification: Identify opponents with at least one hero on board.
     * 2. Destruction: If targets exist, prompt the player to select a victim and a specific hero to destroy.
     * 3. Resolution: Remove the hero and move it to the discard pile.
     * 4. Draw Phase: Regardless of whether a hero was destroyed, the owner draws 1 card.
     * * @param player The player who activated Caitlyn's ability.
     */
    @Override
    public void useAbility(Player player) {
        GameChoice.Target target = GameChoice.selectHero(player, Purpose.DESTROY_HERO, "Ace in the Hole", "Choose a Hero to destroy", GameplayUtils.playersWithHeroes());
        if (target != null) GameplayUtils.destroyHero(target.owner(), target.slot());

        // The draw happens even when no Hero was destroyed.
        player.drawRandomCard();
    }
}
