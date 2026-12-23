package nongui.listofcards.itemcard.ChangeClass;

import nongui.baseentity.cards.Itemcard.ClassChangingItemCard;
import nongui.baseentity.properties.UnitClass;

/**
 * Represents the "Giants Belt" Item Card.
 * <p>
 * A belt that once held the trousers of a mountain giant.
 * Change class to Tank.
 */
public class GiantsBelt extends ClassChangingItemCard {

    /**
     * Constructs a new Giants Belt with its identity, effect text, and target class.
     */
    public GiantsBelt() {
        super(
                "Giants Belt",
                "A belt that once held the trousers of a mountain giant.",
                "This Hero becomes a Tank.",
                UnitClass.Tank
        );
    }
}
