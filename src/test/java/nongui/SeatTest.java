package nongui;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.bot.ExampleBot;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.HeadlessInteraction;
import nongui.gamelogic.Purpose;
import nongui.gameutils.DiceUtils;
import nongui.listofcards.herocard.Fighter.Olaf;
import nongui.listofcards.herocard.Fighter.Volibear;
import nongui.listofcards.herocard.Support.Bard;
import nongui.listofcards.herocard.Tank.Braum;
import nongui.listofcards.magiccard.BattleFury;
import nongui.listofcards.magiccard.Charm;
import nongui.listofcards.modifiercard.Deny;
import nongui.listofcards.modifiercard.ShapedStone;
import nongui.seat.Action;
import nongui.seat.BotRunner;
import nongui.seat.Choice;
import nongui.seat.GameView;
import nongui.seat.SeatController;
import nongui.seat.SeatInteraction;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SeatTest extends GameTestBase {

    /** Picks any legal answer, and checks that it is asked properly. */
    private static class RandomBot implements SeatController {
        final int seat;
        final Random random;

        RandomBot(int seat, Random random) {
            this.seat = seat;
            this.random = random;
        }

        @Override
        public Action chooseAction(GameView view) {
            assertEquals(seat, view.seat());
            assertEquals(seat, view.currentSeat());
            return view.actions().get(random.nextInt(view.actions().size()));
        }

        @Override
        public int choose(GameView view, Choice choice) {
            assertEquals(seat, view.seat());
            assertNotEquals(Purpose.ACT, choice.purpose());
            if (!choice.required() && random.nextInt(4) == 0) return DECLINE;
            return random.nextInt(choice.options().size());
        }
    }

    private static List<SeatController> randomBots(int count, Random random) {
        List<SeatController> bots = new ArrayList<>();
        for (int i = 0; i < count; i++) bots.add(new RandomBot(i, random));
        return bots;
    }

    /** Player 1 is a person, player 2 is played by the given controller. */
    private void seatTwo(SeatController controller, boolean strict) {
        GameEngine.setInteraction(new SeatInteraction(new ScriptedPlayer(), Arrays.asList(null, controller), strict));
    }

    // --- Fairness ---

    @Test
    void aViewDoesNotChangeWithHiddenCards() {
        p1.addCardToHand(new Braum());
        p2.addCardToHand(new Olaf());
        p2.addCardToHand(new Deny());
        GameView before = GameView.of(p1);

        // Other cards in an opponent's hand and another deck order must look exactly the same.
        p2.getCardsInHand().clear();
        p2.addCardToHand(new Charm());
        p2.addCardToHand(new Bard());
        GameEngine.deck.shuffle();
        BaseCard top = GameEngine.deck.getGameDeck().removeFirst();
        GameEngine.deck.addToDeck(top);

        assertEquals(before, GameView.of(p1));
        assertEquals(2, before.players().get(1).handSize());
        assertFalse(before.toString().contains("Olaf"));
        assertTrue(GameView.of(p2).actions().isEmpty(), "It is not player 2's turn");
    }

    @Test
    void aViewIsACopy() {
        p1.addCardToHand(new Braum());
        GameView view = GameView.of(p1);
        p1.getCardsInHand().clear();
        assertEquals(1, view.hand().size());
        assertThrows(UnsupportedOperationException.class, () -> view.hand().clear());
        assertThrows(UnsupportedOperationException.class, () -> view.players().get(1).heroes().clear());
    }

    // --- Routing ---

    @Test
    void theAffectedPlayerDecidesDuringAnotherTurn() {
        List<Choice> asked = new ArrayList<>();
        seatTwo(new ExampleBot() {
            @Override
            public int choose(GameView view, Choice choice) {
                assertEquals(1, view.seat());
                asked.add(choice);
                return choice.options().size() - 1;
            }
        }, true);
        BaseCard kept = new Braum();
        for (BaseCard card : new BaseCard[]{kept, new Bard(), new Charm()}) p2.addCardToHand(card);

        new Volibear().useAbility(p1); // player 1 picks player 2, who discards two cards

        assertEquals(2, asked.size());
        assertTrue(asked.stream().allMatch(c -> c.purpose() == Purpose.DISCARD && c.required()));
        assertEquals(List.of(kept), p2.getCardsInHand());
    }

    @Test
    void aBotSeesTheRollItCanChange() {
        seatTwo(new ExampleBot() {
            @Override
            public int choose(GameView view, Choice choice) {
                assertEquals(new Choice.Roll(0, choice.roll().total(), 8), choice.roll());
                for (int i = 0; i < choice.options().size(); i++) if (choice.options().get(i).value() == -1) return i;
                return DECLINE;
            }
        }, true);
        p2.addCardToHand(new ShapedStone()); // +3 or -1
        dice(4, 4);
        assertEquals(7, DiceUtils.rollForObjective(p1, "Test", 8));
        assertTrue(p2.handIsEmpty());
    }

    // --- Mistakes ---

    @Test
    void wrongAnswersDoNotBreakTheGame() {
        SeatController broken = new SeatController() {
            @Override
            public Action chooseAction(GameView view) { return new Action.PlayCard(99); }

            @Override
            public int choose(GameView view, Choice choice) { throw new IllegalStateException("Test error, expected in the log"); }
        };
        seatTwo(broken, false);
        p2.addCardToHand(new Bard());
        p2.addCardToHand(new BattleFury());
        new Volibear().useAbility(p1);
        assertTrue(p2.handIsEmpty(), "A required discard still happens");

        GameEngine.nextTurn();
        BotRunner.step();
        assertEquals(0, p2.getActionPoint(), "An illegal action ends the turn");

        seatTwo(broken, true);
        p2.refillActionPoint();
        assertThrows(IllegalStateException.class, BotRunner::step);
    }

    @Test
    void aBotCannotCancelForever() {
        seatTwo(new SeatController() {
            @Override
            public Action chooseAction(GameView view) { return new Action.PlayCard(0); }

            @Override
            public int choose(GameView view, Choice choice) { return DECLINE; }
        }, true);
        place(p1, new Braum());
        GameEngine.nextTurn();
        for (BaseCard card : new BaseCard[]{new Charm(), new Charm(), new Charm()}) p2.addCardToHand(card);
        for (int i = 0; i < 20 && p2.getActionPoint() > 0; i++) BotRunner.step();
        assertEquals(0, p2.getActionPoint());
        assertEquals(3, p2.getCardsInHand().size());
    }

    // --- Whole games ---

    @Test
    void everyOfferedActionWorks() {
        for (int seed = 0; seed < 60; seed++) {
            Random random = new Random(seed);
            int players = 2 + seed % 5;
            DiceUtils.setDie(() -> random.nextInt(6) + 1);
            GameEngine.setInteraction(new SeatInteraction(new HeadlessInteraction() {
                @Override
                public void showMessage(String title, String message) {
                    // Only a missing target may be reported. An offered action is never refused.
                    assertTrue(message.startsWith("There is no") || message.startsWith("Your party is full")
                            || message.startsWith("The discard pile has no"), title + ": " + message);
                }
            }, randomBots(players, random), true));
            GameEngine.reStartGame(players);
            for (int i = 0; i < 1500 && GameEngine.isGameActive(); i++) {
                Player player = GameEngine.getCurrentPlayer();
                BotRunner.step();
                if (player.isWinning() || player.getActionPoint() == 0) GameEngine.nextTurn();
            }
        }
        GameEngine.reStartGame(4);
    }

    @Test
    void botsCanPlayWholeGames() {
        int won = 0;
        for (int seed = 0; seed < 60; seed++) {
            Random random = new Random(seed);
            DiceUtils.setDie(() -> random.nextInt(6) + 1);
            List<SeatController> bots = randomBots(4, random);
            bots.set(0, new ExampleBot());
            int winner = BotRunner.playGame(bots, 1000);
            assertTrue(winner >= -1 && winner < 4);
            if (winner >= 0) won++;
        }
        assertTrue(won > 50, "Only " + won + " of 60 games were won");
    }
}
