package nongui;

import gui.card.ImageCache;
import nongui.baseentity.BaseCard;
import nongui.baseentity.LeaderCard;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.ChallengeCard.ChallengeCard;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.GameSetup;
import nongui.gameutils.DiceUtils;
import nongui.gameutils.GameplayUtils;
import nongui.listofcards.herocard.Assassin.*;
import nongui.listofcards.herocard.Fighter.Olaf;
import nongui.listofcards.herocard.Mage.*;
import nongui.listofcards.herocard.Maskman.Caitlyn;
import nongui.listofcards.herocard.Support.*;
import nongui.listofcards.herocard.Tank.*;
import nongui.listofcards.itemcard.BuffItem.BlueBuff;
import nongui.listofcards.itemcard.ChangeClass.BFSword;
import nongui.listofcards.magiccard.*;
import nongui.listofcards.modifiercard.Deny;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.URL;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CardEffectTest extends GameTestBase {

    @Test
    void olafDestroysTheChosenHero() {
        HeroCard first = place(p2, new Braum());
        HeroCard second = place(p2, new Zoe());
        p1.addCardToHand(new ChallengeCard());
        choices.addAll(List.of(1, 0, 1)); // discard one, that card, second Hero

        new Olaf().useAbility(p1);

        assertSame(first, p2.getHeroCard(0));
        assertTrue(discardPile().contains(second));
    }

    /** "A Hero" and "a player" include your own. */
    @Test
    void caitlynAndVeigarCanTargetYourOwnHero() {
        HeroCard mine = place(p1, new Braum());
        new Caitlyn().useAbility(p1); // the only Hero in play is player 1's
        assertTrue(discardPile().contains(mine));

        HeroCard second = place(p1, new Bard());
        new Veigar().useAbility(p1);
        assertTrue(discardPile().contains(second));
    }

    @Test
    void cancellingShacoStealsNothing() {
        place(p2, new Braum());
        choices.add(-1);
        assertDoesNotThrow(() -> new Shaco().useAbility(p1));
        assertFalse(p2.boardIsEmpty());
    }

    @Test
    void shacoMovesTheHero() {
        HeroCard braum = place(p2, new Braum());
        new Shaco().useAbility(p1);
        assertSame(braum, p1.getHeroCard(0));
        assertSame(p1, braum.getOwner());
        assertTrue(p2.boardIsEmpty());
    }

    @Test
    void neekoSwapsPlacesEvenWithFullParties() {
        Neeko neeko = place(p1, new Neeko());
        for (int i = 0; i < 4; i++) place(p1, new Braum());
        HeroCard zoe = place(p2, new Zoe());
        for (int i = 0; i < 4; i++) place(p2, new Braum());

        neeko.useAbility(p1);

        assertTrue(List.of(p1.getOwnedHero()).contains(zoe));
        assertTrue(List.of(p2.getOwnedHero()).contains(neeko));
    }

    @Test
    void talonSendsTheSecondCardToTheDiscardPile() {
        p2.addCardToHand(new Charm());
        p2.addCardToHand(new Deny());
        new Talon().useAbility(p1);
        assertEquals(1, p1.getCardsInHand().size());
        assertEquals(1, discardPile().size());
        assertTrue(p2.handIsEmpty());
    }

    @Test
    void zileanRecoversAPlayedSpell() {
        BattleFury spell = new BattleFury();
        p1.addCardToHand(spell);
        GameEngine.playCard(p1, 0);
        assertTrue(discardPile().contains(spell));

        new Zilean().useAbility(p1);
        assertTrue(p1.getCardsInHand().contains(spell));
        assertFalse(discardPile().contains(spell));
    }

    @Test
    void zoeDrawsFromTheRealDeck() {
        GameEngine.deck.clear();
        BaseCard only = new Deny();
        GameEngine.deck.addToDeck(only);
        new Zoe().useAbility(p1);
        assertEquals(List.of(only), p1.getCardsInHand());
    }

    @Test
    void cardsExplainWhyTheyCannotBePlayed() {
        Charm charm = new Charm();
        p1.addCardToHand(charm);
        assertNotNull(charm.whyUnplayable(p1)); // no cards to discard
        p1.addCardToHand(new Deny());
        p1.addCardToHand(new Deny());
        assertNotNull(charm.whyUnplayable(p1)); // nobody has a Hero
        HeroCard hero = place(p2, new Braum());
        assertNull(charm.whyUnplayable(p1));

        assertNotNull(new HowlingGale().whyUnplayable(p1));
        assertNull(new BlueBuff().whyUnplayable(p1));
        hero.equipItem(new BlueBuff());
        assertNull(new HowlingGale().whyUnplayable(p1));
        assertNotNull(new BFSword().whyUnplayable(p1)); // the only Hero already has an Item
    }

    @Test
    void cancellingASpellCostsNothing() {
        place(p2, new Braum());
        for (BaseCard card : new BaseCard[]{new FinalSpark(), new Deny(), new Deny()}) p1.addCardToHand(card);
        choices.add(-1);
        GameEngine.playCard(p1, 0);
        assertEquals(3, p1.getCardsInHand().size());
        assertEquals(3, p1.getActionPoint());
        assertTrue(discardPile().isEmpty());
    }

    @Test
    void assassinLeaderOnlyDrawsWhenTheItemIsEquipped() {
        p1.setOwnedLeader(new LeaderCard("Test", "", UnitClass.Assassin));
        HeroCard hero = place(p1, new Braum());
        assertTrue(new BlueBuff().playCard(p1));
        assertEquals(1, p1.getCardsInHand().size());
        assertFalse(new BFSword().playCard(p1));
        assertEquals(1, p1.getCardsInHand().size());
        assertInstanceOf(BlueBuff.class, hero.getItem());
    }

    @Test
    void destroyedHeroLosesItsItemAndClassChange() {
        HeroCard hero = place(p1, new Braum());
        hero.equipItem(new BFSword());
        assertEquals(UnitClass.Fighter, hero.getUnitClass());

        GameplayUtils.destroyHero(p1, 0);

        assertEquals(UnitClass.Tank, hero.getUnitClass());
        assertNull(hero.getItem());
        assertEquals(2, discardPile().size());
    }

    @Test
    void modifierChangesTheRollAndTankLeaderAddsOne() {
        p2.setOwnedLeader(new LeaderCard("Test", "", UnitClass.Tank));
        ModifierCard deny = new Deny();
        p2.addCardToHand(deny);
        GameEngine.setInteraction(new ScriptedPlayer() {
            @Override
            public ModifierPlay chooseModifier(Player roller) { return p2.handIsEmpty() ? null : new ModifierPlay(p2, deny, 1); }
        });
        dice(6, 6);
        assertEquals(12 - 4 - 1, DiceUtils.rollForObjective(p1, "Test", 8));
        assertEquals(1, discardPile().size());
    }

    /** "Another player" and "any" must mean what the rulebook says. */
    @Test
    void cardTextIsPlainAndComplete() {
        for (BaseCard card : GameEngine.deck.getGameDeck()) {
            String text = card.getAbilityDescription();
            assertFalse(text.matches(".*\\b[A-Z]{4,}\\b.*"), card.getName() + ": " + text);
            if (!(card instanceof ModifierCard)) assertTrue(text.endsWith("."), card.getName() + ": " + text);
        }
    }

    /** The class symbol on an objective must match what it really accepts. */
    @Test
    void objectivesAcceptTheClassTheyShow() {
        GameSetup.initializeObjective();
        int checked = 0;
        for (Objective objective : GameEngine.objectiveDeck.getObjectiveDeck()) {
            if (objective.getRequiredClass() == null) continue;
            for (UnitClass unitClass : UnitClass.values()) {
                Player player = new Player("Test");
                HeroCard hero = place(player, new Braum());
                hero.setUnitClass(unitClass);
                assertEquals(unitClass == objective.getRequiredClass(), objective.canTry(player), objective.getName());
            }
            checked++;
        }
        assertTrue(checked >= 6);
    }

    /** The packaged jar is case-sensitive even on Windows, so exact names matter. */
    @Test
    void everyCardHasArtworkWithTheExactFileName() throws Exception {
        GameEngine.deck.clear();
        GameEngine.objectiveDeck.getObjectiveDeck().clear();
        GameSetup.initializeDeck();
        GameSetup.initializeObjective();
        for (BaseCard card : GameEngine.deck.getGameDeck()) {
            assertArtwork(ImageCache.cardPath(card.getType(), card.getName()));
        }
        for (Objective o : GameEngine.objectiveDeck.getObjectiveDeck()) assertArtwork(ImageCache.objectivePath(o.getName()));
        for (Player p : GameEngine.players) assertNotNull(p);
    }

    private static void assertArtwork(String path) throws Exception {
        URL url = CardEffectTest.class.getResource(path);
        assertNotNull(url, "Missing " + path);
        File file = new File(url.toURI());
        assertEquals(file.getName(), file.getCanonicalFile().getName(), "Wrong letter case: " + path);
    }
}
