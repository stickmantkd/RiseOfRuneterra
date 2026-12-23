package gui.board;

import gui.GameUI;
import gui.dialog.Dialogs;
import nongui.baseentity.ActionCard;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;

/** The actions of the active player, and what happens after each one. */
public final class Turn {

    private static boolean busy;

    private Turn() {}

    // --- Actions from the menu ---

    public static void draw() {
        run(() -> GameEngine.drawCard(current()));
    }

    public static void choosePlay() {
        run(() -> {
            int index = GameChoice.selectCardsInHand(current());
            if (index >= 0) GameEngine.playCard(current(), index);
        });
    }

    public static void chooseAbility() {
        run(() -> {
            int slot = GameChoice.selectHeroCard(current(), current(), "Choose whose ability to use");
            if (slot >= 0) GameEngine.useHeroAbility(current(), slot);
        });
    }

    public static void chooseObjective() {
        run(() -> {
            int slot = GameChoice.selectObjective(current());
            if (slot >= 0) GameEngine.tryObjective(current(), slot);
        });
    }

    // --- Actions from clicking a card ---

    static void openHandCard(BaseCard card) {
        boolean playable = card instanceof ActionCard;
        String blocked = card instanceof HeroCard && !current().hasHeroSpace() ? "Your party is full." : null;
        run(() -> {
            if (!Dialogs.card(card, playable ? "Play for 1 AP" : null, blocked)) return;
            GameEngine.playCard(current(), current().getCardsInHand().indexOf(card));
        });
    }

    static void openOwnHero(int slot) {
        HeroCard hero = current().getHeroCard(slot);
        String blocked = hero.canUseAbility() ? null : "This ability is sealed or was already used this turn.";
        run(() -> {
            if (Dialogs.card(hero, "Use ability for 1 AP", blocked)) GameEngine.useHeroAbility(current(), slot);
        });
    }

    static void openObjective(int slot) {
        Objective objective = GameEngine.objectives[slot];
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
                BoardView.setHandHidden(true);
                GameEngine.nextTurn();
                handOver();
            }
        } finally {
            // Redraw before the next click, so a card that has left the hand cannot be clicked again.
            BoardView.redrawNow();
            busy = false;
        }
    }

    /** Hides the new player's hand until they say they are ready. */
    public static void handOver() {
        BoardView.setHandHidden(true);
        Dialogs.handOver(current(), "It is your turn. Make sure nobody else is looking.", "Show my hand");
        BoardView.setHandHidden(false);
    }

    private static Player current() {
        return GameEngine.getCurrentPlayer();
    }
}
