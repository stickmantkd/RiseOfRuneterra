package nongui.listofcards.herocard.Tank;

import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gameutils.GameplayUtils;

/**
 * Represents the "Nautilus" Hero Card.
 * <p>
 * <b>Ability: Dredge Line</b><br>
 * Requirement: Roll 6+<br>
 * Effect: Search the discard pile for a Modifier card and add it to your hand.
 * <p>
 * <i>Nautilus reaches into the depths of the discard pile to recover essential tactical modifiers.</i>
 */
public class Nautilus extends HeroCard {

    /**
     * Constructs Nautilus with his base stats and deep-sea flavor text.
     */
    public Nautilus() {
        super(
                "Nautilus",
                "Beware the depths.",
                "Dredge Line: Roll 6+. Search the discard pile for a Modifier card and add it to your hand.",
                UnitClass.Tank,
                6
        );
    }

    /**
     * Executes the Dredge Line ability.
     * <p>
     * Logic Flow:
     * 1. Scans the global discard pile for instances of ModifierCard.
     * 2. If none are found, informs the player via an Alert.
     * 3. If found, displays a ChoiceDialog for the player to select one.
     * 4. Transfers the selected card from the discard pile to the player's hand.
     * * @param player The player who activated Nautilus's ability.
     */
    @Override
    public void useAbility(Player player) {
        GameplayUtils.recoverFromDiscard(player, ModifierCard.class, "Dredge Line", "Choose a Modifier card to take back");
    }
}
