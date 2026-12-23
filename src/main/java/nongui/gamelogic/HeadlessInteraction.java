package nongui.gamelogic;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.ModifierCard.ModifierCard;

import java.util.List;

/**
 * Runs the game without a screen. It picks the first option, never challenges,
 * always passes on modifiers and shows nothing. Override single methods to
 * change one decision.
 */
public class HeadlessInteraction implements GameInteraction {

    @Override
    public int choose(Player chooser, String title, String message, List<String> options) {
        return options.isEmpty() ? -1 : 0;
    }

    @Override
    public boolean confirm(Player player, String title, String message) { return false; }

    @Override
    public boolean confirmChallenge(Player challenger, Player challenged, BaseCard card) { return false; }

    @Override
    public int chooseModifier(Player acting, Player target) { return -1; }

    @Override
    public int chooseModifierEffect(Player acting, ModifierCard modifier) { return 0; }

    @Override
    public void showChallenge(Player challenger, Player challenged, BaseCard card) { }

    @Override
    public void showChallengeResult(boolean success, Player challenger, String message) { }

    @Override
    public void showRoll(Player roller, String purpose, int dice1, int dice2, String breakdown, int total, int target) { }

    @Override
    public void showRollResult(Player roller, String purpose, int total, int target, boolean success) { }

    @Override
    public void showMessage(String title, String message) { }

    @Override
    public void showStatus(String message) { }

    @Override
    public void refresh() { }
}
