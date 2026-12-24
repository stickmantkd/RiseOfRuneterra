# Writing a bot

A bot is one Java class that answers two questions. The game does the rest.

## Add your own

1. Create a class in `src/main/java/nongui/bot` that implements [`SeatController`](src/main/java/nongui/seat/SeatController.java). [`ExampleBot`](src/main/java/nongui/bot/ExampleBot.java) is the smallest one possible.
2. Add it to [`Bots`](src/main/java/nongui/bot/Bots.java). It then appears on the start screen.

```java
package nongui.bot;

import nongui.seat.*;

/** Attacks an objective when it can. Otherwise it plays Heroes, then draws. */
public class HunterBot implements SeatController {

    @Override
    public Action chooseAction(GameView view) {
        for (Action action : view.actions()) {
            if (action instanceof Action.AttackObjective) return action;
        }
        for (Action action : view.actions()) {
            if (action instanceof Action.PlayCard play
                    && view.hand().get(play.handIndex()).kind() == CardInfo.Kind.HERO) return action;
        }
        return new Action.Draw();
    }

    @Override
    public int choose(GameView view, Choice choice) {
        switch (choice.purpose()) {
            case DESTROY_HERO -> {
                // Never destroy your own Hero.
                for (int i = 0; i < choice.options().size(); i++) {
                    if (choice.options().get(i).seat() != view.seat()) return i;
                }
                return DECLINE;
            }
            case CHANGE_ROLL -> {
                // Save your own failed roll, if one card is enough.
                Choice.Roll roll = choice.roll();
                if (roll.seat() != view.seat() || roll.target() == 0 || roll.succeeds()) return DECLINE;
                for (int i = 0; i < choice.options().size(); i++) {
                    if (roll.total() + choice.options().get(i).value() >= roll.target()) return i;
                }
                return DECLINE;
            }
            case CHALLENGE -> { return DECLINE; }
            default -> { return 0; }
        }
    }
}
```

## The two questions

- **`chooseAction`** is asked on your turn, once per action. Return one of `view.actions()`, which lists only legal actions.
- **`choose`** is asked when a card or roll needs a decision, also during other players' turns. Return the number of an option, or `DECLINE` when `choice.required()` is false.

`choice.purpose()` says what the decision is for, such as `STEAL_HERO` or `EQUIP_ITEM`. `choice.source()` names the card that caused it. All purposes are listed in [`Purpose`](src/main/java/nongui/gamelogic/Purpose.java).

## What a bot can see

[`GameView`](src/main/java/nongui/seat/GameView.java) has your own hand, every party, the objectives, the discard pile, and how many cards the other players hold. It never has their cards or the order of the deck. Use only the view, not `GameEngine`, so your bot plays fair and will also work online later.

## Test bots against each other

This plays 1,000 games without a screen and counts the wins:

```java
int[] wins = new int[2];
for (int i = 0; i < 1000; i++) {
    int winner = BotRunner.playGame(List.of(new HunterBot(), new ExampleBot()), 1000);
    if (winner >= 0) wins[winner]++;
}
System.out.println("Hunter " + wins[0] + ", Example " + wins[1]);
```

- `playGame` returns the winner's seat, or -1 if nobody won within the number of turns.
- Player 1 always starts, so swap the seats halfway for a fair comparison.
- Games run one after another. The engine can only hold one game at a time.

## If a bot makes a mistake

In `playGame`, an illegal answer throws an error, so you notice it. On screen, the error is printed and the game goes on with a safe answer. A bot that repeats actions that change nothing loses the rest of its turn.
