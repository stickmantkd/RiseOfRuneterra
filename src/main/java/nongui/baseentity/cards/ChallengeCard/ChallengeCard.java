package nongui.baseentity.cards.ChallengeCard;

import nongui.baseentity.Player;
import nongui.baseentity.TriggerCard;

/**
 * Represents a Challenge Card in the game.
 * This is a specific type of TriggerCard used to interrupt or "challenge"
 * another player when they attempt to play a Hero, Item, or Magic card.
 */
public class ChallengeCard extends TriggerCard {

    // ==========================================
    // Constructor
    // ==========================================

    /**
     * Constructs a new ChallengeCard with predefined name, flavor text, and abilities.
     */
    public ChallengeCard() {
        super(
                "Challenge Card",
                "Save your words; we speak with blades.",
                "Play this when another player plays a Hero. You both roll. If your roll is equal or higher, their Hero is discarded.",
                "Challenge Card"
        );
    }

    // ==========================================
    // Core Logic
    // ==========================================

    /**
     * Executes the specific trigger logic when the Challenge Card is activated.
     * * @param source The player who is playing the Challenge Card.
     * @param target The player who is being challenged.
     */
    public void trigger(Player source, Player target) {
        // Challenge-specific trigger logic
    }
}
