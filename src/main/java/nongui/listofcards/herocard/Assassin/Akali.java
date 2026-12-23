package nongui.listofcards.herocard.Assassin;

import nongui.baseentity.BaseCard;
import nongui.gamelogic.GameEngine;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.Player;
import nongui.baseentity.properties.UnitClass;

import java.util.Random;

import static nongui.gamelogic.GameEngine.players;

/**
 * Represents the "Akali" Hero Card.
 * <p>
 * <b>Ability: Perfect Execution</b><br>
 * Requirement: Roll 8+<br>
 * Effect: Checks all other players. If they have at least one Assassin-class hero on their board,
 * Akali steals one random card from their hand and adds it to the owner's hand.
 */
public class Akali extends HeroCard {

    /**
     * Constructs the Akali card with her base stats and description.
     */
    public Akali(){
        super(
                "Akali",
                "Fear the assassin with no master.",
                "Perfect Execution: Take a random card from the hand of each other player who has an Assassin Hero.",
                UnitClass.Assassin,
                8
        );
    }

    /**
     * Executes Akali's ability.
     * Iterates through all opponents, identifies those with Assassin heroes,
     * and performs a random hand-steal.
     * * @param player The player who activated Akali's ability.
     */
    @Override
    public void useAbility(Player player) {

        boolean stoleAnyCard = false;
        Random rand = new Random();

        // 1. Iterate through all players in the game
        for (Player targetPlayer : players) {
            // Skip the owner
            if (targetPlayer == player) {
                continue;
            }

            // 2. Check if this target player has any Assassin hero on their board
            boolean hasAssassin = false;
            for (HeroCard hero : targetPlayer.getOwnedHero()) {
                if (hero != null && hero.getUnitClass() == UnitClass.Assassin) {
                    hasAssassin = true;
                    break;
                }
            }

            // 3. Execution: If target has Assassin and cards to steal
            if (hasAssassin) {
                if (targetPlayer.handIsEmpty()) {
                } else {
                    // Randomly select a card index safely
                    int handSize = targetPlayer.getCardsInHand().size();
                    int randomCardIndex = rand.nextInt(handSize);

                    // Transfer the card
                    BaseCard stolenCard = targetPlayer.getCardInHand(randomCardIndex);
                    targetPlayer.getCardsInHand().remove(stolenCard); // Remove from victim
                    player.addCardToHand(stolenCard);               // Add to owner

                    GameEngine.ui().showStatus(player.getName() + " pulled a card from " + targetPlayer.getName() + ".");
                    stoleAnyCard = true;
                }
            }
        }

        if (!stoleAnyCard) {
            GameEngine.ui().showStatus("No other player with an Assassin had cards to pull.");
        }
    }
}
