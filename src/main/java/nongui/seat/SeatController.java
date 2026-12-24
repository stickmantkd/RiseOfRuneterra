package nongui.seat;

/**
 * Plays one seat: a bot, or later a player on another computer. People at this
 * computer don't need one, because the game asks them on the screen.
 */
public interface SeatController {

    /** The answer for "no", "pass" and "cancel". */
    int DECLINE = -1;

    /**
     * Called on your turn, once for each action, until your action points are used up.
     *
     * @return One of {@link GameView#actions()}.
     */
    Action chooseAction(GameView view);

    /**
     * Called when a card, ability or roll needs a decision. This can also happen
     * during other players' turns.
     *
     * @return The index in {@link Choice#options()}, or {@link #DECLINE} if the choice is not required.
     */
    int choose(GameView view, Choice choice);
}
