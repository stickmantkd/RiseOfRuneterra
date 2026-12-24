package gui;

import nongui.gamelogic.Purpose;
import gui.SoundManager.Sound;
import gui.board.BoardView;
import gui.board.GameLog;
import gui.board.Targeting;
import gui.dialog.Dialogs;
import gui.dialog.DiceOverlay;
import gui.dialog.ModifierDialog;
import gui.dialog.Overlay;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.GameEvent;
import nongui.seat.SeatInteraction;
import nongui.gamelogic.GameInteraction;

import java.util.Arrays;
import java.util.List;

/**
 * Connects the game rules to the JavaFX board and dialogs.
 */
public class JavaFxInteraction implements GameInteraction {

    // The roll being decided, so the modifier step can explain it.
    private String rollPurpose = "";
    private int rollTarget;

    private Player challenged;
    private BaseCard challengedCard;

    @Override
    public int choose(Player chooser, Purpose purpose, String title, String message, List<String> options) {
        return Dialogs.chooseText(chooser, title, message, options);
    }

    @Override
    public int chooseCard(Player chooser, Purpose purpose, String title, String message, List<? extends BaseCard> cards, boolean required) {
        boolean secret = chooser != GameEngine.getCurrentPlayer() && SeatInteraction.humans().size() > 1 && chooser.getCardsInHand().containsAll(cards);
        return Dialogs.chooseCard(chooser, title, message, cards, secret, required);
    }

    @Override
    public int chooseHero(Player chooser, Purpose purpose, String title, String message, List<HeroCard> heroes, boolean required) {
        return Targeting.ask(chooser, title, message, heroes, required);
    }

    @Override
    public boolean confirm(Player player, Purpose purpose, String title, String message, BaseCard card) {
        return Dialogs.confirm(player, title, message);
    }

    @Override
    public boolean confirmChallenge(Player challenger, Player challenged, BaseCard card) {
        return Dialogs.challenge(challenger, challenged, card);
    }

    @Override
    public ModifierPlay chooseModifier(Player roller) {
        return ModifierDialog.ask(roller, rollPurpose, rollTarget);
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
        GameLog.addDetail(roller.getName() + " rolls for " + purpose + ": " + breakdown + ".");
        DiceOverlay.show(roller, purpose, dice1, dice2, breakdown, target);
    }

    @Override
    public void showRollResult(Player roller, String purpose, int total, int target, boolean success) {
        // The objective itself reports who won.
        String line = roller.getName() + "'s " + purpose + (success ? " ability worked (" : " ability failed (") + total + ", needed " + target + ").";
        if (Arrays.stream(GameEngine.objectives).noneMatch(o -> o != null && o.getName().equals(purpose))) GameLog.add(line);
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
    public void showDetail(String message) {
        GameLog.addDetail(message);
    }

    @Override
    public void onEvent(GameEvent event) {
        if (event == GameEvent.TURN_STARTED) GameLog.startTurn(GameEngine.getCurrentPlayer());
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
