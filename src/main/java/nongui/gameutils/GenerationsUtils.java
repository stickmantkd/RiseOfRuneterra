package nongui.gameutils;

import nongui.baseentity.LeaderCard;
import nongui.baseentity.Objective;
import nongui.baseentity.properties.UnitClass;

import static nongui.gamelogic.GameEngine.objectiveDeck;

/**
 * Utility class responsible for generating or drawing specific entities.
 * Acts as a factory for objectives, random cards (for testing), and leaders.
 */
public class GenerationsUtils {

    // ==========================================
    // Objective Generation
    // ==========================================

    /**
     * Draws the top objective from the global Objective Deck.
     * @return The first Objective in the deck, or null if the deck is empty.
     */
    public static Objective drawObjective() {
        if (objectiveDeck.isDeckEmpty()) {
            return null;
        }
        // ✅ Always draw from the top of the deck (index 0)
        return objectiveDeck.getObjectiveDeck().removeFirst();
    }

    // ==========================================
    // Random Generation (Testing/Prototyping)
    // ==========================================

    /**
     * Generates a placeholder Leader card.
     * Used typically when a valid leader is not yet assigned.
     * @return A LeaderCard instance with placeholder "dumbo" data.
     */
    public static LeaderCard generateRandomLeader(){
        // currently just generate a placeholder for testing
        return new LeaderCard("dumbo", "Dumbass", UnitClass.Fighter);
    }
}
