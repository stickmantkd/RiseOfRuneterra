package nongui;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.HeadlessInteraction;
import nongui.gameutils.DiceUtils;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Plays many games with random choices to catch crashes and lost or copied cards. */
class FullGameTest {

    private static final int GAMES = 200;
    private static final int MAX_ACTIONS = 2000;

    @Test
    void randomGamesNeverCrashOrLoseCards() {
        int finished = 0;
        for (int seed = 0; seed < GAMES; seed++) {
            Random random = new Random(seed);
            GameEngine.setInteraction(new RandomChoices(random));
            DiceUtils.setDie(() -> random.nextInt(6) + 1);
            GameEngine.reStartGame(GameEngine.MIN_PLAYERS + seed % (GameEngine.MAX_PLAYERS - GameEngine.MIN_PLAYERS + 1));

            for (int action = 0; action < MAX_ACTIONS && GameEngine.isGameActive(); action++) {
                Player current = GameEngine.getCurrentPlayer();
                act(current, random);
                assertEquals(107, uniqueCards(), "Cards lost or copied, seed " + seed + ", action " + action);
                if (current.isWinning() || current.getActionPoint() == 0) GameEngine.nextTurn();
            }
            if (!GameEngine.isGameActive()) finished++;
        }
        GameEngine.reStartGame(4);
        DiceUtils.setDie(null);
        GameEngine.setInteraction(new HeadlessInteraction());
        assertTrue(finished > 0, "No random game was ever won");
    }

    private static void act(Player player, Random random) {
        switch (random.nextInt(4)) {
            case 0 -> GameEngine.drawCard(player);
            case 1 -> { if (!player.handIsEmpty()) GameEngine.playCard(player, random.nextInt(player.getCardsInHand().size())); }
            case 2 -> GameEngine.useHeroAbility(player, random.nextInt(5));
            default -> GameEngine.tryObjective(player, random.nextInt(3));
        }
    }

    private static int uniqueCards() {
        Set<BaseCard> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        int total = 0;
        total += addAll(seen, GameEngine.deck.getGameDeck()) + addAll(seen, GameEngine.deck.getDiscardPile());
        for (Player p : GameEngine.players) {
            total += addAll(seen, p.getCardsInHand());
            for (HeroCard hero : p.getOwnedHero()) {
                if (hero == null) continue;
                total += addAll(seen, List.of(hero));
                if (hero.getItem() != null) total += addAll(seen, List.of(hero.getItem()));
            }
        }
        assertEquals(total, seen.size(), "A card is in two places");
        return total;
    }

    private static int addAll(Set<BaseCard> seen, List<? extends BaseCard> cards) {
        seen.addAll(cards);
        return cards.size();
    }

    private static class RandomChoices extends HeadlessInteraction {
        private final Random random;

        RandomChoices(Random random) { this.random = random; }

        @Override
        public int choose(Player chooser, String title, String message, List<String> options) {
            return random.nextInt(options.size() + 1) - 1; // -1 means cancel
        }

        @Override
        public boolean confirm(Player player, String title, String message) { return random.nextBoolean(); }

        @Override
        public boolean confirmChallenge(Player challenger, Player challenged, BaseCard card) { return random.nextBoolean(); }

        @Override
        public int chooseModifier(Player acting, Player target) {
            for (int i = 0; i < acting.getCardsInHand().size(); i++) {
                if (acting.getCardsInHand().get(i) instanceof ModifierCard && random.nextInt(3) == 0) return i;
            }
            return -1;
        }

        @Override
        public int chooseModifierEffect(Player acting, ModifierCard modifier) { return random.nextInt(3) - 1; }
    }
}
