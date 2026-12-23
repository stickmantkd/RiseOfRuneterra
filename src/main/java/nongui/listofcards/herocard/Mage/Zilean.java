package nongui.listofcards.herocard.Mage;

import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Zilean" Hero Card.
 * <p>
 * <b>Ability: Rewind</b><br>
 * Requirement: Roll 5+<br>
 * Effect: Search the discard pile for a Magic card and add it back to your hand.
 * <p>
 * <i>Zilean allows players to recycle powerful spells, making him a cornerstone for Mage-heavy decks.</i>
 */
public class Zilean extends HeroCard {

    /**
     * Constructs Zilean with his base stats and time-bending flavor text.
     */
    public Zilean() {
        super(
                "Zilean",
                "I knew you would do that.",
                "Rewind: Roll 5+. Search the discard pile for a Magic card and add it to your hand.",
                UnitClass.Mage,
                5
        );
    }

    /**
     * Executes the Rewind ability.
     * <p>
     * Logic Flow:
     * 1. Access the global discard pile from GameEngine.
     * 2. Filter the pile to identify only MagicCard instances.
     * 3. Prompt the player with a ChoiceDialog to select a card from the past.
     * 4. Remove the selected card from the discard pile and add it to the player's hand.
     * * @param player The player who activated Zilean's ability.
     */
    @Override
    public void useAbility(Player player) {
        GameplayUtils.recoverFromDiscard(player, MagicCard.class, "Rewind", "Choose a Magic card to take back");
    }
}
