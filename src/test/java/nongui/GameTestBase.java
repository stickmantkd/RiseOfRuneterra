package nongui;

import nongui.baseentity.BaseCard;
import nongui.baseentity.LeaderCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.HeadlessInteraction;
import nongui.gamelogic.Purpose;
import nongui.gameutils.DiceUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** Starts a fresh game without a screen, with empty hands and scripted dice. */
abstract class GameTestBase {

    Player p1, p2;

    /** Answers for the next choices. Once empty, the first option is chosen. */
    final Deque<Integer> choices = new ArrayDeque<>();

    class ScriptedPlayer extends HeadlessInteraction {
        @Override
        public int choose(Player chooser, Purpose purpose, String title, String message, List<String> options) {
            return choices.isEmpty() ? super.choose(chooser, purpose, title, message, options) : choices.poll();
        }
    }

    @BeforeEach
    void startGame() {
        GameEngine.setInteraction(new ScriptedPlayer());
        GameEngine.reStartGame();
        for (Player p : GameEngine.players) {
            p.getCardsInHand().clear();
            p.setOwnedLeader(new LeaderCard("Test", "", UnitClass.Support)); // no effect on these rolls
        }
        p1 = GameEngine.players[0];
        p2 = GameEngine.players[1];
    }

    @AfterEach
    void restoreDice() {
        DiceUtils.setDie(null);
        GameEngine.setInteraction(new HeadlessInteraction());
    }

    static void dice(int... values) {
        int[] next = {0};
        DiceUtils.setDie(() -> values[next[0]++ % values.length]);
    }

    static <T extends HeroCard> T place(Player owner, T hero) {
        hero.setOwner(owner);
        owner.addHeroCard(hero);
        return hero;
    }

    static List<BaseCard> discardPile() {
        return GameEngine.deck.getDiscardPile();
    }
}
