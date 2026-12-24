package nongui.bot;

import nongui.seat.Action;
import nongui.seat.Choice;
import nongui.seat.GameView;
import nongui.seat.SeatController;

/**
 * The smallest possible bot, as a starting point for real ones. It plays the first
 * card it can, otherwise draws, and only answers questions it must answer.
 */
public class ExampleBot implements SeatController {

    @Override
    public Action chooseAction(GameView view) {
        for (Action action : view.actions()) {
            if (action instanceof Action.PlayCard) return action;
        }
        return view.actions().get(0); // drawing is always first
    }

    @Override
    public int choose(GameView view, Choice choice) {
        return switch (choice.purpose()) {
            case CHALLENGE, CHANGE_ROLL -> DECLINE;
            default -> 0; // the first option
        };
    }
}
