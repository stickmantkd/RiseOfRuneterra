package nongui.gameutils;

import nongui.gamelogic.Purpose;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.Itemcard.ItemCard;
import nongui.gamelogic.GameChoice;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.GameEvent;

import java.util.ArrayList;
import java.util.List;

import static nongui.gameutils.GenerationsUtils.drawObjective;

/**
 * Shared card effects: discarding, destroying, stealing and recovering cards.
 */
public final class GameplayUtils {

    private GameplayUtils() {}

    // ==========================================
    // Finding Targets
    // ==========================================

    /** All players who have at least one Hero. */
    public static List<Player> playersWithHeroes() {
        List<Player> result = new ArrayList<>();
        for (Player p : GameEngine.players) {
            if (!p.boardIsEmpty()) result.add(p);
        }
        return result;
    }

    /** All other players who have at least one Hero. */
    public static List<Player> opponentsWithHeroes(Player player) {
        List<Player> result = playersWithHeroes();
        result.remove(player);
        return result;
    }

    /** All players who have at least one card in hand. */
    public static List<Player> playersWithCards() {
        List<Player> result = new ArrayList<>();
        for (Player p : GameEngine.players) {
            if (!p.handIsEmpty()) result.add(p);
        }
        return result;
    }

    /** All other players who have at least one card in hand. */
    public static List<Player> opponentsWithCards(Player player) {
        List<Player> result = playersWithCards();
        result.remove(player);
        return result;
    }

    // ==========================================
    // Moving Cards
    // ==========================================

    /**
     * Makes a player discard cards. This is mandatory, so cancelling discards the first card.
     *
     * @param reason The card or objective that caused the discard.
     */
    public static void discardCards(Player player, int count, String reason) {
        for (int i = 0; i < count && !player.handIsEmpty(); i++) {
            int choice = GameChoice.selectCard(player, Purpose.DISCARD, reason,
                    "Choose a card to discard (" + (i + 1) + " of " + count + ")", player.getCardsInHand(), true);
            BaseCard card = player.getCardInHand(Math.max(choice, 0));
            GameEngine.deck.discardCard(card);
            GameEngine.ui().showStatus(player.getName() + " discarded " + card.getName() + ".");
            GameEngine.ui().onEvent(GameEvent.CARD_DISCARDED);
        }
        GameEngine.ui().refresh();
    }

    /**
     * Makes a player destroy their own Heroes. This is mandatory, so cancelling picks the first Hero.
     *
     * @param reason The card or objective that caused the sacrifice.
     */
    public static void sacrificeHero(Player player, int count, String reason) {
        for (int i = 0; i < count && !player.boardIsEmpty(); i++) {
            GameChoice.Target target = GameChoice.selectHero(player, Purpose.SACRIFICE_HERO, reason, "Choose one of your Heroes to sacrifice", List.of(player), hero -> true, true);
            int slot = target == null ? -1 : target.slot();
            for (int j = 0; slot == -1; j++) {
                if (player.getHeroCard(j) != null) slot = j;
            }
            destroyHero(player, slot);
        }
    }

    /** Sends a Hero, and any Item it holds, to the discard pile. */
    public static void destroyHero(Player owner, int slot) {
        HeroCard hero = owner.getHeroCard(slot);
        if (hero == null) return;

        ItemCard item = hero.getItem();
        if (item != null) {
            hero.unEquipItem();
            GameEngine.deck.discardCard(item);
        }
        owner.removeHeroCard(slot);

        // Reset the card so it is fresh if it is drawn again.
        hero.setOwner(null);
        hero.setCanUseAbility(true);
        GameEngine.deck.discardCard(hero);
        GameEngine.ui().onEvent(GameEvent.HERO_DESTROYED);
        GameEngine.ui().showStatus(owner.getName() + " lost " + hero.getName() + ".");
        GameEngine.ui().refresh();
    }

    /** Moves a Hero, with its Item, into the thief's party. Does nothing if the party is full. */
    public static void stealHero(Player thief, Player victim, int slot) {
        HeroCard hero = victim.getHeroCard(slot);
        if (hero == null || !thief.hasHeroSpace()) return;

        victim.removeHeroCard(slot);
        thief.addHeroCard(hero);
        hero.setOwner(thief);
        GameEngine.ui().onEvent(GameEvent.HERO_STOLEN);
        GameEngine.ui().showStatus(thief.getName() + " took " + hero.getName() + " from " + victim.getName() + ".");
        GameEngine.ui().refresh();
    }

    /** Lets a player take one card of the given type back from the discard pile. */
    public static void recoverFromDiscard(Player player, Class<? extends BaseCard> type, String title, String message) {
        List<BaseCard> options = new ArrayList<>();
        for (BaseCard card : GameEngine.deck.getDiscardPile()) {
            if (type.isInstance(card)) options.add(card);
        }
        if (options.isEmpty()) {
            GameEngine.ui().showMessage(title, "The discard pile has no matching card.");
            return;
        }

        int choice = GameChoice.selectCard(player, Purpose.TAKE_FROM_DISCARD_PILE, title, message, options);
        if (choice == -1) return;

        GameEngine.deck.getDiscardPile().remove(options.get(choice));
        player.addCardToHand(options.get(choice));
        GameEngine.ui().refresh();
    }

    // ==========================================
    // Objectives
    // ==========================================

    /** Replaces a completed objective. The slot stays empty once the objective deck runs out. */
    public static void rotateObjective(int slot) {
        Objective next = drawObjective();
        GameEngine.objectives[slot] = next;
    }
}
