package nongui.listofcards.itemcard.CurseItem;

import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.Itemcard.ItemCard;

/**
 * Represents the "Dark Seal" Item Card.
 * <p>
 * The seal drinks deeper than your victories—it drinks you.
 * If you successfully roll to use this Hero card's effect, DISCARD a card.
 */
public class DarkSeal extends ItemCard {

    /**
     * Constructs a new Dark Seal with its identity and curse effect text.
     */
    public DarkSeal() {
        super(
                "Dark Seal",
                "The seal drinks deeper than your victories—it drinks you.",
                "When a roll for this Hero's ability succeeds, its owner discards a card."
        );
    }

    @Override
    public void onEquip(HeroCard hero) {
        // Empty by design
    }

    @Override
    public void onUnEquip(HeroCard hero) {
        // Empty by design
    }
}
