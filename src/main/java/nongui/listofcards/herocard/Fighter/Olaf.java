package nongui.listofcards.herocard.Fighter;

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
                "Ragnarok: Roll 10+. DISCARD up to 3 cards. For each card discarded, DESTROY a Hero card.",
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
        int amount = GameEngine.ui().choose(player, "Ragnarok", "How many cards will you DISCARD?", amounts);

        int discarded = 0;
        while (discarded < amount) {
            int cardIndex = GameChoice.selectCard(player, "Ragnarok",
                    "Choose a card to DISCARD (" + (discarded + 1) + "/" + amount + ")", player.getCardsInHand());
            if (cardIndex == -1) break;
            GameEngine.deck.discardCard(player.getCardInHand(cardIndex));
            discarded++;
        }

        // Each discarded card destroys one enemy Hero.
        for (int i = 0; i < discarded; i++) {
            Player target = GameChoice.selectPlayer(player, GameplayUtils.opponentsWithHeroes(player),
                    "Choose whose Hero to DESTROY (" + (i + 1) + "/" + discarded + ")");
            if (target == null) continue;

            int heroIndex = GameChoice.selectHeroCard(player, target, "Choose a Hero to DESTROY");
            if (heroIndex != -1) GameplayUtils.destroyHero(target, heroIndex);
        }
    }
}
