package nongui.listofcards.herocard.Maskman;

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
                "Ace in the Hole: Roll 9+. DESTROY a Hero card and DRAW a card.",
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
        Player target = GameChoice.selectPlayer(player, GameplayUtils.opponentsWithHeroes(player), "Choose whose Hero to DESTROY");
        if (target != null) {
            int heroIndex = GameChoice.selectHeroCard(player, target, "Choose a Hero to DESTROY");
            if (heroIndex != -1) GameplayUtils.destroyHero(target, heroIndex);
        }

        // The draw happens even when no Hero was destroyed.
        player.drawRandomCard();
    }
}
