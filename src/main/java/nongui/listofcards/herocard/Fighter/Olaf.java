package nongui.listofcards.herocard.Fighter;

import nongui.gamelogic.Purpose;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.GameplayUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "Olaf" Hero Card.
 * <p>
 * <b>Ability: Ragnarok</b><br>
 * Requirement: Roll 10+<br>
 * Effect: Discard up to 3 cards from your hand. For each card discarded,
 * you may DESTROY one Hero card from any opponent's board.
 * <p>
 * <i>Olaf turns his own resources into pure destructive power.</i>
 */
public class Olaf extends HeroCard {

    /**
     * Constructs Olaf with his base stats and berserker flavor text.
     */
    public Olaf(){
        super(
                "Olaf",
                "Leave nothing behind!",
                "Ragnarok: Discard up to 3 cards. For each one, destroy any Hero.",
                UnitClass.Fighter,
                10
        );
    }

    /**
     * Executes the Ragnarok ability.
     * <p>
     * Logic Flow:
     * 1. Determine maximum possible discards (capped at 3).
     * 2. Prompt user for the number of cards to sacrifice via ChoiceDialog.
     * 3. Perform discards from owner's hand.
     * 4. For each successful discard, target and destroy an opponent's hero.
     * * @param player The player who activated Olaf's ability.
     */
    @Override
    public void useAbility(Player player) {
        int maxDiscard = Math.min(3, player.getCardsInHand().size());
        if (maxDiscard == 0) return;

        List<String> amounts = new ArrayList<>();
        for (int i = 0; i <= maxDiscard; i++) amounts.add(String.valueOf(i));
        int amount = GameEngine.ui().choose(player, Purpose.HOW_MANY_TO_DISCARD, "Ragnarok", "How many cards will you discard?", amounts);

        int discarded = 0;
        while (discarded < amount) {
            int cardIndex = GameChoice.selectCard(player, Purpose.DISCARD, "Ragnarok",
                    "Choose a card to discard (" + (discarded + 1) + " of " + amount + ")", player.getCardsInHand());
            if (cardIndex == -1) break;
            GameEngine.deck.discardCard(player.getCardInHand(cardIndex));
            discarded++;
        }

        // Each discarded card destroys one Hero.
        for (int i = 0; i < discarded && !GameplayUtils.playersWithHeroes().isEmpty(); i++) {
            GameChoice.Target target = GameChoice.selectHero(player, Purpose.DESTROY_HERO, "Ragnarok",
                    "Choose a Hero to destroy (" + (i + 1) + " of " + discarded + ")", GameplayUtils.playersWithHeroes());
            if (target != null) GameplayUtils.destroyHero(target.owner(), target.slot());
        }
    }
}
