package nongui.listofcards.itemcard.ChangeClass;

import nongui.baseentity.cards.Itemcard.ClassChangingItemCard;
import nongui.baseentity.properties.UnitClass;

/**
 * Represents the "Needlessly Large Rod" Item Card.
 * <p>
 * Pure magical power condensed into a heavy staff.
 * Change class to Mage.
 */
public class NeedlesslyLargeRod extends ClassChangingItemCard {

    /**
     * Constructs a new Needlessly Large Rod with its identity, effect text, and target class.
     */
    public NeedlesslyLargeRod() {
        super(
                "Needlessly Large Rod",
                "Pure magical power condensed into a heavy staff.",
                "This Hero becomes a Mage.",
                UnitClass.Mage
        );
    }
}
