package nongui.seat;

/** One thing a player can do on their turn. */
public sealed interface Action {

    /** Draws a card for 1 action point. */
    record Draw() implements Action { }

    /** Plays the card at this place in your hand for 1 action point. */
    record PlayCard(int handIndex) implements Action { }

    /** Uses the ability of the Hero in this slot of your party for 1 action point. */
    record UseAbility(int slot) implements Action { }

    /** Attacks the objective in this slot for 2 action points. */
    record AttackObjective(int slot) implements Action { }

    /** Discards your hand and draws 5 cards for 3 action points. */
    record NewHand() implements Action { }

    /** Gives up the remaining action points. */
    record EndTurn() implements Action { }
}
