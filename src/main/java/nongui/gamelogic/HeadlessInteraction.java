package nongui.gamelogic;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;

import java.util.List;

/**
 * Runs the game without a screen. It picks the first option, never challenges,
 * always passes on modifiers and shows nothing. Override single methods to
 * change one decision.
 */
public class HeadlessInteraction implements GameInteraction {

    @Override
    public int choose(Player chooser, Purpose purpose, String title, String message, List<String> options) {
        return options.isEmpty() ? -1 : 0;
    }

    @Override
    public boolean confirm(Player player, Purpose purpose, String title, String message, BaseCard card) { return false; }

    @Override
    public boolean confirmChallenge(Player challenger, Player challenged, BaseCard card) { return false; }

    @Override
    public ModifierPlay chooseModifier(Player roller) { return null; }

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
