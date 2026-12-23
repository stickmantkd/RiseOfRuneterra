package nongui.listofcards.magiccard;

import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.Itemcard.ItemCard;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.gamelogic.GameEngine;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "Howling Gale" Magic Card.
 * <p>
 * And you thought it was just a breeze!
 * Effect: Return an Item card equipped to any player's Hero card to that player's hand, then DRAW a card.
 */
public class HowlingGale extends MagicCard {

    /**
     * Constructs a new Howling Gale card with its identity and effect text.
     */
    public HowlingGale() {
        super(
                "Howling Gale",
                "And you thought it was just a breeze!",
                "Return an Item card equipped to any player's Hero card to that player's hand, then DRAW a card."
        );
    }

    @Override
    protected boolean cast(Player player) {
        List<HeroCard> equipped = new ArrayList<>();
        List<Player> owners = new ArrayList<>();
        List<String> options = new ArrayList<>();
        for (Player owner : GameEngine.players) {
            for (HeroCard hero : owner.getOwnedHero()) {
                if (hero != null && hero.getItem() != null) {
                    equipped.add(hero);
                    owners.add(owner);
                    options.add(owner.getName() + ": " + hero.getName() + " (" + hero.getItem().getName() + ")");
                }
            }
        }
        if (equipped.isEmpty()) return fail("There are no equipped Items to return.");

        int choice = GameEngine.ui().choose(player, "Howling Gale", "Choose an Item to return to its Hero's owner", options);
        if (choice == -1) return false;

        ItemCard item = equipped.get(choice).getItem();
        equipped.get(choice).unEquipItem();
        owners.get(choice).addCardToHand(item);
        player.drawRandomCard();
        GameEngine.ui().refresh();
        return true;
    }
}
