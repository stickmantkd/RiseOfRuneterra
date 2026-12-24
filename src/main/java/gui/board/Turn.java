package gui.board;

import nongui.gamelogic.Purpose;
import gui.GameUI;
import gui.Settings;
import gui.dialog.Dialogs;
import gui.dialog.Overlay;
import nongui.baseentity.ActionCard;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import nongui.seat.BotRunner;
import nongui.seat.SeatInteraction;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.util.Duration;

import java.util.List;

/** The actions of the active player, and what happens after each one. */
public final class Turn {

    private static boolean busy;

    /** Gives people time to follow what a bot does. */
    private static final PauseTransition botPause = new PauseTransition();

    private Turn() {}

    /** Whether an action is still being carried out. */
    public static boolean isBusy() { return busy; }

    // --- Actions from the menu ---

    public static void draw() {
        if (!watching()) run(() -> GameEngine.drawCard(current()));
    }

    public static void choosePlay() {
        run(() -> {
            int index = GameChoice.selectCardsInHand(current());
            if (index >= 0) GameEngine.playCard(current(), index);
        });
    }

    public static void chooseAbility() {
        run(() -> {
            GameChoice.Target target = GameChoice.selectHero(current(), Purpose.ACT, "Use an ability", "Choose one of your Heroes",
                    List.of(current()), HeroCard::canUseAbility, false);
            if (target != null) GameEngine.useHeroAbility(current(), target.slot());
        });
    }

    public static void chooseObjective() {
        run(() -> {
            int slot = GameChoice.selectObjective(current());
            if (slot >= 0) GameEngine.tryObjective(current(), slot);
        });
    }

    public static void newHand() {
        run(() -> {
            int cards = current().getCardsInHand().size();
            String lose = cards == 0 ? "" : cards == 1 ? "Your card is discarded. " : "All " + cards + " cards in your hand are discarded. ";
            if (Dialogs.confirmAction("Draw a new hand?", lose + "You draw 5 new cards for 3 action points.", "Draw a new hand")) {
                GameEngine.drawNewHand(current());
            }
        });
    }

    public static void end() {
        if (!watching()) run(() -> {
            int left = current().getActionPoint();
            if (Dialogs.confirmAction("End your turn?", "You lose " + (left == 1 ? "1 action point" : left + " action points") + ". Points are not saved for later.", "End turn")) {
                GameEngine.endTurn(current());
            }
        });
    }

    // --- Actions from clicking a card ---

    static void openHandCard(BaseCard card) {
        if (watching()) {
            Dialogs.card(card, null, null);
            return;
        }
        boolean playable = card instanceof ActionCard;
        String blocked = card instanceof ActionCard action ? action.whyUnplayable(current()) : null;
        run(() -> {
            if (!Dialogs.card(card, playable ? "Play for 1 AP" : null, blocked)) return;
            GameEngine.playCard(current(), current().getCardsInHand().indexOf(card));
        });
    }

    static void openOwnHero(int slot) {
        HeroCard hero = BoardView.viewer().getHeroCard(slot);
        if (watching()) {
            Dialogs.card(hero, null, null);
            return;
        }
        String blocked = hero.canUseAbility() ? null : "This ability is sealed or was already used this turn.";
        run(() -> {
            if (Dialogs.card(hero, "Use ability for 1 AP", blocked)) GameEngine.useHeroAbility(current(), slot);
        });
    }

    static void openObjective(int slot) {
        Objective objective = GameEngine.objectives[slot];
        if (watching()) {
            Dialogs.objective(objective, null, null);
            return;
        }
        String blocked = !objective.canTry(current()) ? "Your party does not meet the requirement yet."
                : current().getActionPoint() < 2 ? "You need 2 action points." : null;
        run(() -> {
            if (Dialogs.objective(objective, "Attempt for 2 AP", blocked)) GameEngine.tryObjective(current(), slot);
        });
    }

    // --- After every action ---

    /** Runs one action at a time, then checks for a winner and passes the turn. */
    private static void run(Runnable action) {
        if (busy || !GameEngine.isGameActive()) return;
        busy = true;
        try {
            Player player = current();
            action.run();
            BoardView.refresh();

            if (player.isWinning()) {
                GameEngine.nextTurn(); // ends the game
                GameUI.showVictory(player);
            } else if (player.getActionPoint() == 0) {
                if (SeatInteraction.humans().size() > 1) BoardView.setHandHidden(true);
                GameEngine.nextTurn();
                handOver();
            }
        } finally {
            // Redraw before the next click, so a card that has left the hand cannot be clicked again.
            BoardView.redrawNow();
            busy = false;
            planBotStep();
        }
    }

    /** Lets a bot act after a short pause, if it is a bot's turn. */
    private static void planBotStep() {
        if (!GameEngine.isGameActive() || SeatInteraction.isHuman(current())) {
            botPause.stop();
            return;
        }
        botPause.setDuration(Duration.millis(Settings.fastRolls() ? 120 : 900));
        // Panels cannot open while an animation is being handled, so the step runs right after it.
        botPause.setOnFinished(e -> Platform.runLater(Turn::botStep));
        botPause.playFromStart();
    }

    private static void botStep() {
        if (!GameEngine.isGameActive() || SeatInteraction.isHuman(current())) return;
        if (busy || Overlay.isOpen()) planBotStep(); // someone is reading a card or the menu
        else run(BotRunner::step);
    }

    /** Stops a bot that is about to act, because the game was left. */
    public static void stopBots() {
        botPause.stop();
    }

    /**
     * Starts the current player's turn. A person first says they are ready, so nobody
     * else sees their hand. Bots simply start.
     */
    public static void handOver() {
        boolean human = SeatInteraction.isHuman(current());
        boolean shared = SeatInteraction.humans().size() > 1;
        if (human) {
            BoardView.setHandHidden(shared);
            GameLog.Recap recap = GameLog.recapFor(current());
            // Alone against bots, there is nobody to hide the hand from.
            if (shared || !recap.isEmpty()) Dialogs.nextTurn(current(), recap, shared);
        }
        BoardView.setHandHidden(!human && shared);
        planBotStep();
    }

    /** Whether the people at the table are waiting for a bot. */
    static boolean watching() {
        return !SeatInteraction.isHuman(current());
    }

    private static Player current() {
        return GameEngine.getCurrentPlayer();
    }
}
