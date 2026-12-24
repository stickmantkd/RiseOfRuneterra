package nongui.listofcards.herocard.Mage;

import nongui.gamelogic.Purpose;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.MagicCard.MagicCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;

/**
 * Represents the "Zoe" Hero Card.
 * <p>
 * <b>Ability: Spell Thief</b><br>
 * Requirement: Roll 6+<br>
 * Effect: Draw a card. If it's a Magic card, you can choose to play it immediately for free
 * and then draw an additional card. If it's not a Magic card, simply add it to your hand.
 * <p>
 * <i>Zoe's unpredictability makes her a nightmare for opponents who rely on steady pacing.</i>
 */
public class Zoe extends HeroCard {

    /**
     * Constructs Zoe with her base stats and sparkly flavor text.
     */
    public Zoe(){
        super(
                "Zoe",
                "More sparkles! More!",
                "Spell Thief: Draw a card. If it is a Magic card, you may play it for free, and you draw another card.",
                UnitClass.Mage,
                6
        );
    }

    /**
     * Executes the Spell Thief ability.
     * <p>
     * Logic Flow:
     * 1. Draw a random card (simulated via GenerationsUtils).
     * 2. Type Check: If MagicCard, prompt the player via ChoiceDialog to play or keep.
     * 3. Instant Play: If chosen, trigger playCard() immediately.
     * 4. Bonus: If the first card was Magic, draw a second card regardless of whether the first was played.
     * 5. Fallback: If not Magic, add to hand and end ability.
     * * @param player The player who activated Zoe's ability.
     */
    @Override
    public void useAbility(Player player) {
        BaseCard drawn = GameEngine.deck.drawCard();
        if (drawn == null) return;

        if (!(drawn instanceof MagicCard magic)) {
            player.addCardToHand(drawn);
            return;
        }

        boolean playNow = magic.whyUnplayable(player) == null && GameEngine.ui().confirm(player, Purpose.PLAY_FREE, "Spell Thief", "You drew " + magic.getName() + ". Play it now for free?", magic);
        if (!playNow || !magic.playCard(player)) {
            player.addCardToHand(magic);
        }
        player.drawRandomCard();
        GameEngine.ui().refresh();
    }
}
