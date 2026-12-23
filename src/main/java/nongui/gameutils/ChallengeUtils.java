package nongui.gameutils;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.ChallengeCard.ChallengeCard;
import nongui.gamelogic.GameEngine;

/**
 * Resolves the Challenge phase: who may challenge, the two rolls, and the result.
 */
public final class ChallengeUtils {

    private ChallengeUtils() {}

    /**
     * Offers every other player the chance to challenge a card. Only one challenge
     * can be made per card, and the challenger wins ties.
     *
     * @param challenged The player trying to play the card.
     * @param card       The card being played.
     * @return true if the challenge succeeded and the card was discarded.
     */
    public static boolean resolveChallenge(Player challenged, BaseCard card) {
        if (challenged.isUnchallengeable()) return false;

        for (Player challenger : GameEngine.players) {
            if (challenger == challenged) continue;

            ChallengeCard challengeCard = findChallengeCard(challenger);
            if (challengeCard == null) continue;
            if (!GameEngine.ui().confirmChallenge(challenger, challenged, card)) continue;

            challenger.removeCardFromHand(challengeCard);
            GameEngine.deck.discardCard(challengeCard);
            GameEngine.ui().showChallenge(challenger, challenged, card);

            int challengerRoll = DiceUtils.rollForChallenge(challenger);
            int challengedRoll = DiceUtils.rollForChallenge(challenged);
            boolean success = challengerRoll >= challengedRoll;

            if (success) GameEngine.deck.discardCard(card);
            GameEngine.ui().showChallengeResult(success, challenger, success
                    ? card.getName() + " was discarded."
                    : challenged.getName() + " successfully played " + card.getName() + ".");
            return success;
        }
        return false;
    }

    private static ChallengeCard findChallengeCard(Player player) {
        for (BaseCard card : player.getCardsInHand()) {
            if (card instanceof ChallengeCard challengeCard) return challengeCard;
        }
        return null;
    }
}
