package nongui;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.ChallengeCard.ChallengeCard;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.gamelogic.GameEngine;
import nongui.gameutils.DiceUtils;
import nongui.listofcards.herocard.Assassin.Akali;
import nongui.listofcards.herocard.Fighter.Fiora;
import nongui.listofcards.herocard.Mage.Zoe;
import nongui.listofcards.herocard.Maskman.Jinx;
import nongui.listofcards.herocard.Support.Bard;
import nongui.listofcards.herocard.Tank.Braum;
import nongui.listofcards.herocard.Tank.Ornn;
import nongui.listofcards.magiccard.BattleFury;
import nongui.listofobjective.BlueSentinel;
import nongui.listofobjective.RiftHerald;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest extends GameTestBase {

    private static int cardsInGame() {
        int total = GameEngine.deck.getGameDeck().size() + discardPile().size();
        for (Player p : GameEngine.players) total += p.getCardsInHand().size();
        return total;
    }

    @Test
    void restartingGivesACompleteFreshGame() {
        GameEngine.reStartGame();
        GameEngine.reStartGame();

        assertEquals(107, cardsInGame());
        assertEquals(5, GameEngine.objectiveDeck.getObjectiveDeck().size());
        for (Player p : GameEngine.players) assertEquals(5, p.getCardsInHand().size());
    }

    @Test
    void twoToSixPlayersEachGetTheirOwnLeader() {
        for (int count = GameEngine.MIN_PLAYERS; count <= GameEngine.MAX_PLAYERS; count++) {
            GameEngine.reStartGame(count);
            assertEquals(count, GameEngine.players.length);
            assertEquals(107, cardsInGame());
            Set<String> leaders = new HashSet<>();
            for (Player p : GameEngine.players) leaders.add(p.getOwnedLeader().getName());
            assertEquals(count, leaders.size());
        }
        assertThrows(IllegalArgumentException.class, () -> GameEngine.reStartGame(1));
        assertThrows(IllegalArgumentException.class, () -> GameEngine.reStartGame(7));
        GameEngine.reStartGame(4);
    }

    @Test
    void heroStaysInHandWhenThePartyIsFull() {
        for (int i = 0; i < 5; i++) place(p1, new Braum());
        HeroCard extra = new Ornn();
        p1.addCardToHand(extra);

        GameEngine.playCard(p1, 0);

        assertTrue(p1.getCardsInHand().contains(extra));
        assertEquals(3, p1.getActionPoint());
    }

    @Test
    void turnBonusCountsOnceInAChallenge() {
        p1.setRollBonus(2);
        dice(3, 4);
        assertEquals(9, DiceUtils.rollForChallenge(p1));
    }

    @Test
    void rollAboveTwelveStillDefeatsAnObjective() {
        BlueSentinel sentinel = new BlueSentinel();
        GameEngine.objectives[0] = sentinel;
        place(p1, new Bard());
        p1.setRollBonus(5);
        dice(6, 6);

        GameEngine.tryObjective(p1, 0);

        assertEquals(1, p1.getOwnedObjectiveCount());
        assertNotSame(sentinel, GameEngine.objectives[0]);
        assertEquals(1, p1.getActionPoint());
    }

    @Test
    void lowRollFailsAnObjectiveAndPunishes() {
        GameEngine.objectives[0] = new BlueSentinel();
        place(p1, new Bard());
        for (int i = 0; i < 3; i++) p1.addCardToHand(new ChallengeCard());
        dice(1, 1);

        GameEngine.tryObjective(p1, 0);

        assertEquals(0, p1.getOwnedObjectiveCount());
        assertEquals(1, p1.getCardsInHand().size());
    }

    @Test
    void emptyDeckIsRefilledFromTheDiscardPile() {
        GameEngine.deck.clear();
        BaseCard only = new BattleFury();
        GameEngine.deck.discardCard(only);

        assertSame(only, GameEngine.deck.drawCard());
        assertNull(GameEngine.deck.drawCard());
    }

    @Test
    void successfulChallengeDiscardsTheHeroAndTheChallengeCard() {
        challengeWith(6, 6, 1, 1);
        assertTrue(p1.boardIsEmpty());
        assertEquals(2, discardPile().size());
        assertEquals(2, p1.getActionPoint());
    }

    @Test
    void failedChallengeLetsTheHeroIn() {
        challengeWith(1, 1, 6, 6);
        assertFalse(p1.boardIsEmpty());
        assertEquals(1, discardPile().size());
    }

    @Test
    void riftHeraldPreventsChallenges() {
        new RiftHerald().grantPrize(p1);
        challengeWith(6, 6, 1, 1);
        assertFalse(p1.boardIsEmpty());
        assertEquals(1, p2.getCardsInHand().size());
    }

    /** Player 1 plays a Hero and player 2 always tries to challenge it. */
    private void challengeWith(int... rolls) {
        GameEngine.setInteraction(new ScriptedPlayer() {
            @Override
            public boolean confirmChallenge(Player challenger, Player challenged, BaseCard card) { return true; }
        });
        p2.addCardToHand(new ChallengeCard());
        p1.addCardToHand(new Braum());
        dice(rolls);
        GameEngine.playCard(p1, 0);
    }

    @Test
    void newHandReplacesEveryCard() {
        BaseCard old = new BattleFury();
        p1.addCardToHand(old);
        GameEngine.drawNewHand(p1);
        assertEquals(5, p1.getCardsInHand().size());
        assertTrue(discardPile().contains(old));
        assertEquals(0, p1.getActionPoint());
    }

    @Test
    void newHandNeedsThreePoints() {
        p1.addCardToHand(new BattleFury());
        p1.decreaseActionPoint(1);
        GameEngine.drawNewHand(p1);
        assertEquals(1, p1.getCardsInHand().size());
        assertEquals(2, p1.getActionPoint());
    }

    @Test
    void endingTheTurnGivesUpTheRemainingPoints() {
        GameEngine.drawCard(p1);
        GameEngine.endTurn(p1);
        assertEquals(0, p1.getActionPoint());
        GameEngine.nextTurn();
        assertSame(p2, GameEngine.getCurrentPlayer());
        assertEquals(3, p2.getActionPoint());
    }

    @Test
    void turnBonusesEndWithTheTurn() {
        p1.setRollBonus(5);
        p1.setUnchallengeable(true);
        GameEngine.nextTurn();
        assertEquals(0, p1.getRollBonus());
        assertFalse(p1.isUnchallengeable());
        assertSame(p2, GameEngine.getCurrentPlayer());
    }

    @Test
    void fiveOtherClassesWinTheGame() {
        for (HeroCard hero : new HeroCard[]{new Akali(), new Fiora(), new Zoe(), new Jinx()}) place(p1, hero);
        assertFalse(p1.isWinning());
        place(p1, new Braum()); // the leader is the sixth class, Support
        assertTrue(p1.isWinning());
    }
}
