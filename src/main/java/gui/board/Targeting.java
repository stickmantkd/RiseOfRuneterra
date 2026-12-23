package gui.board;

import gui.dialog.Overlay;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import javafx.application.Platform;

import java.util.List;

/**
 * Lets a player choose a Hero by clicking it on the table. Valid Heroes light up,
 * everything else is dimmed, and a bar explains the choice.
 */
public final class Targeting {

    private static List<HeroCard> valid;
    private static boolean required;
    private static Object loop;

    private Targeting() {}

    public static boolean isActive() { return valid != null; }

    static boolean isValid(HeroCard hero) { return valid != null && valid.contains(hero); }

    /** Waits until a Hero is clicked. Returns its index in the list, or -1 if cancelled. */
    public static int ask(Player chooser, String title, String message, List<HeroCard> heroes, boolean mustChoose) {
        valid = heroes;
        required = mustChoose;
        loop = new Object();
        Overlay.showBar(chooser.getName(), title + ": " + message, mustChoose ? null : Targeting::cancel);
        BoardView.redrawNow();

        HeroCard hero = (HeroCard) Platform.enterNestedEventLoop(loop);

        valid = null;
        Overlay.hideBar();
        BoardView.redrawNow();
        return heroes.indexOf(hero);
    }

    static void pick(HeroCard hero) {
        finish(hero);
    }

    /** Stops choosing, if the card allows it. */
    public static void cancel() {
        if (isActive() && !required) finish(null);
    }

    private static void finish(HeroCard hero) {
        if (loop == null) return;
        Object current = loop;
        loop = null; // a second click must not answer twice
        Platform.exitNestedEventLoop(current, hero);
    }
}
