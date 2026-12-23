package nongui.gameutils;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.GameEvent;
import nongui.gamelogic.GameInteraction.ModifierPlay;

/**
 * The modifier step after a roll. The whole table is asked together, again and
 * again, until nobody wants to change the roll any more.
 */
public final class ModifierUtils {

    private ModifierUtils() {}

    /**
     * @param roll   The total before any Modifier cards.
     * @param roller The player who rolled.
     * @return The total after every Modifier card that was played.
     */
    public static int applyModifiers(int roll, Player roller) {
        while (anyoneHasModifier()) {
            ModifierPlay play = GameEngine.ui().chooseModifier(roller);
            if (play == null) break;

            Player player = play.player();
            ModifierCard card = play.card();
            int effect = card.getEffect(play.effect());
            // Tank leader: raise the bonus or deepen the penalty by one.
            if (player.getOwnedLeader().getUnitClass() == UnitClass.Tank) {
                effect += play.effect() == 0 ? 1 : -1;
            }

            player.removeCardFromHand(card);
            GameEngine.deck.discardCard(card);
            roll += effect;
            roller.setCurrentRoll(roll);
            GameEngine.ui().onEvent(GameEvent.MODIFIER_PLAYED);
            GameEngine.ui().showStatus(player.getName() + " changed " + roller.getName() + "'s roll by "
                    + (effect > 0 ? "+" : "") + effect + " with " + card.getName() + ".");
        }
        return roll;
    }

    private static boolean anyoneHasModifier() {
        for (Player player : GameEngine.players) {
            for (BaseCard card : player.getCardsInHand()) {
                if (card instanceof ModifierCard) return true;
            }
        }
        return false;
    }
}
