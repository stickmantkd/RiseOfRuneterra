package gui;

import gui.SoundManager.Sound;
import gui.board.BoardView;
import gui.board.GameLog;
import gui.dialog.Dialogs;
import gui.dialog.DiceOverlay;
import gui.dialog.Overlay;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.GameEvent;
import nongui.gamelogic.GameInteraction;

import java.util.List;

/**
 * Connects the game rules to the JavaFX board and dialogs.
 */
public class JavaFxInteraction implements GameInteraction {

    // The roll being decided, so the modifier step can explain it.
    private String rollPurpose = "";
    private int rollTarget;
    private int modifierEffect;

    private Player challenged;
    private BaseCard challengedCard;

    @Override
    public int choose(Player chooser, String title, String message, List<String> options) {
        return Dialogs.chooseText(chooser, title, message, options);
    }

    @Override
    public int chooseCard(Player chooser, String title, String message, List<? extends BaseCard> cards, boolean required) {
        boolean secret = chooser != GameEngine.getCurrentPlayer() && chooser.getCardsInHand().containsAll(cards);
        return Dialogs.chooseCard(chooser, title, message, cards, secret, required);
    }

    @Override
    public boolean confirm(Player player, String title, String message) {
        return Dialogs.confirm(player, title, message);
    }

    @Override
    public boolean confirmChallenge(Player challenger, Player challenged, BaseCard card) {
        return Dialogs.challenge(challenger, challenged, card);
    }

    @Override
    public int chooseModifier(Player acting, Player target) {
        Dialogs.ModifierChoice choice = Dialogs.modifier(acting, target, rollPurpose, rollTarget);
        modifierEffect = choice.effect();
        return choice.handIndex();
    }

    /** The card and its effect are chosen in one step, see {@link #chooseModifier}. */
    @Override
    public int chooseModifierEffect(Player acting, ModifierCard modifier) {
        return modifierEffect;
    }

    @Override
    public void showChallenge(Player challenger, Player challenged, BaseCard card) {
        this.challenged = challenged;
        this.challengedCard = card;
        SoundManager.play(Sound.CHALLENGE);
        GameLog.add(challenger.getName() + " challenges " + card.getName() + ".");
    }

    @Override
    public void showChallengeResult(boolean success, Player challenger, String message) {
        GameLog.add(message);
        Dialogs.challengeResult(success, challenger, challenged, challengedCard, message);
    }

    @Override
    public void showRoll(Player roller, String purpose, int dice1, int dice2, String breakdown, int total, int target) {
        rollPurpose = purpose;
        rollTarget = target;
        GameLog.add(roller.getName() + " rolls for " + purpose + ": " + breakdown + ".");
        DiceOverlay.show(roller, purpose, dice1, dice2, breakdown, target);
    }

    @Override
    public void showRollResult(Player roller, String purpose, int total, int target, boolean success) {
        SoundManager.play(success ? Sound.SUCCESS : Sound.FAIL);
        Overlay.toast(purpose + (success ? " succeeded: " : " failed: ") + "rolled " + total + ", needed " + target,
                success ? "good" : "bad");
    }

    @Override
    public void showMessage(String title, String message) {
        Overlay.toast(title + ". " + message, "info");
    }

    @Override
    public void showStatus(String message) {
        GameLog.add(message);
    }

    @Override
    public void onEvent(GameEvent event) {
        if (!GameEngine.isGameActive()) return; // no sounds while dealing the first hands
        SoundManager.play(switch (event) {
            case CARD_DRAWN -> Sound.DRAW;
            case CARD_PLAYED -> Sound.PLAY;
            case CARD_DISCARDED -> Sound.DISCARD;
            case ITEM_EQUIPPED -> Sound.EQUIP;
            case MODIFIER_PLAYED -> Sound.MODIFIER;
            case HERO_DESTROYED -> Sound.DESTROY;
            case HERO_STOLEN -> Sound.STEAL;
            case TURN_STARTED -> Sound.TURN;
        });
    }

    @Override
    public void refresh() {
        BoardView.refresh();
    }
}
