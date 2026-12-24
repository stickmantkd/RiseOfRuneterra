package nongui.gamelogic;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.ModifierCard.ModifierCard;

import java.util.List;

/**
 * Everything the game rules need from the outside world: decisions made by a
 * player, and events worth showing.
 * <p>
 * The rules only talk to this interface, so they run the same way behind the
 * JavaFX board, in automated tests, or with any other kind of player.
 */
public interface GameInteraction {

    // --- Decisions ---

    /**
     * Asks a player to pick one option.
     *
     * @param purpose Why it is asked. People read the message instead.
     * @return The index of the chosen option, or -1 if the player cancelled.
     */
    int choose(Player chooser, Purpose purpose, String title, String message, List<String> options);

    /**
     * Asks a player to pick one card. Falls back to a plain list of names.
     *
     * @param required true if the player may not decline.
     * @return The index of the chosen card, or -1 if the player cancelled.
     */
    default int chooseCard(Player chooser, Purpose purpose, String title, String message, List<? extends BaseCard> cards, boolean required) {
        return choose(chooser, purpose, title, message, cards.stream().map(BaseCard::getName).toList());
    }

    /**
     * Asks a player to pick a Hero that is on the table. Falls back to choosing a card.
     *
     * @param required true if the player may not decline.
     * @return The index of the chosen Hero, or -1 if the player cancelled.
     */
    default int chooseHero(Player chooser, Purpose purpose, String title, String message, List<HeroCard> heroes, boolean required) {
        return chooseCard(chooser, purpose, title, message, heroes, required);
    }

    /**
     * Asks a player to pick a player. Falls back to a plain list of names.
     *
     * @return The index of the chosen player, or -1 if cancelled.
     */
    default int choosePlayer(Player chooser, Purpose purpose, String title, String message, List<Player> players) {
        return choose(chooser, purpose, title, message, players.stream().map(Player::getName).toList());
    }

    /** Asks a yes or no question about a card. */
    boolean confirm(Player player, Purpose purpose, String title, String message, BaseCard card);

    /** Asks whether a player wants to spend a Challenge card. */
    boolean confirmChallenge(Player challenger, Player challenged, BaseCard card);

    /**
     * A Modifier card someone wants to use on the current roll.
     *
     * @param effect 0 for the positive effect, 1 for the negative effect.
     */
    record ModifierPlay(Player player, ModifierCard card, int effect) { }

    /**
     * Asks the whole table whether anyone wants to change a roll. It is asked again
     * after every card played.
     *
     * @return The card to play, or null once nobody wants to change the roll.
     */
    ModifierPlay chooseModifier(Player roller);

    // --- Events ---

    void showChallenge(Player challenger, Player challenged, BaseCard card);

    void showChallengeResult(boolean success, Player challenger, String message);

    /**
     * Shows two dice, before any Modifier cards are played.
     *
     * @param purpose What the roll is for, such as a Hero's name.
     * @param target  The total needed, or 0 if the roll has no fixed target.
     */
    void showRoll(Player roller, String purpose, int dice1, int dice2, String breakdown, int total, int target);

    /** Shows whether a roll succeeded, after all Modifier cards. */
    void showRollResult(Player roller, String purpose, int total, int target, boolean success);

    void showMessage(String title, String message);

    void showStatus(String message);

    /** Reports a small event that only matters in the full log. */
    default void showDetail(String message) { showStatus(message); }

    /** Reports a game event, for sounds and animations. */
    default void onEvent(GameEvent event) { }

    /** Called when the visible game state has changed. */
    void refresh();
}
