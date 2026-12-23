package nongui.gamelogic;

import nongui.baseentity.*;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.listofcards.itemcard.CurseItem.AbyssalMask;

import java.util.Arrays;

import static nongui.gamelogic.GameSetup.*;

/**
 * The core engine of the game.
 * Manages the global game state, including players, decks, objectives, and the turn cycle.
 * Handles the execution of player actions and synchronizes the state with the GUI.
 */
public class GameEngine {

    // ==========================================
    // Global Game State
    // ==========================================

    /** One leader is needed per player, and there are six leaders. */
    public static final int MIN_PLAYERS = 2, MAX_PLAYERS = 6;

    public static Player[] players = new Player[4];
    public static Objective[] objectives = new Objective[3]; // ✅ keep top 3 visible objectives
    public static ObjectiveDeck objectiveDeck = new ObjectiveDeck(); // ✅ full deck of objectives
    public static Deck deck = new Deck();

    private static int currentPlayerIndex = 0;
    private static boolean isGameActive = false;

    /** Where decisions come from and events are shown. Headless unless the GUI sets it. */
    private static GameInteraction interaction = new HeadlessInteraction();

    public static GameInteraction ui() { return interaction; }

    public static void setInteraction(GameInteraction newInteraction) { interaction = newInteraction; }

    // ==========================================
    // Initialization
    // ==========================================

    /**
     * Initializes and restarts the game.
     * Sets up players, decks, objectives, and assigns the first turn.
     */
    public static void reStartGame() {
        reStartGame(players.length);
    }

    /** Starts a new game with the given number of players. */
    public static void reStartGame(int playerCount) {
        if (playerCount < MIN_PLAYERS || playerCount > MAX_PLAYERS) {
            throw new IllegalArgumentException("The game needs " + MIN_PLAYERS + " to " + MAX_PLAYERS + " players");
        }
        players = new Player[playerCount];

        // Clear everything left over from a previous game
        isGameActive = false;
        deck.clear();
        objectiveDeck.getObjectiveDeck().clear();
        Arrays.fill(objectives, null);

        // Create players and objectives
        initializeDeck();
        initializePlayer();
        initializeObjective(); // seeds ObjectiveDeck and fills top 3 objectives

        // Set first player and mark game active
        currentPlayerIndex = 0;
        isGameActive = true;

        // Refresh GUI board
        ui().refresh();

    }

    // ==========================================
    // State Helpers
    // ==========================================

    /**
     * Retrieves the player whose turn it currently is.
     * @return The active Player object.
     */
    public static Player getCurrentPlayer() {
        // Return the player whose turn it currently is
        return players[currentPlayerIndex];
    }

    /**
     * Retrieves the index of the current active player.
     * @return The integer index (0-3) of the active player.
     */
    public static int getCurrentPlayerIndex() {
        // Return index of current player
        return currentPlayerIndex;
    }

    /**
     * Retrieves the currently visible objectives on the board.
     * @return An array of the top 3 Objectives.
     */
    public static Objective[] getObjectives() {
        // Return all objectives currently visible on the board
        return objectives;
    }

    /**
     * Checks if the game is currently ongoing.
     * @return true if the game is active, false if it has ended or hasn't started.
     */
    public static boolean isGameActive() {
        // Return whether game is still running
        return isGameActive;
    }

    // ==========================================
    // Turn Management
    // ==========================================

    /**
     * Advances the game to the next player's turn.
     * Checks for win conditions, refills action points, and resets temporary buffs/debuffs.
     */
    public static void nextTurn() {
        Player current = getCurrentPlayer();

        if (current.isWinning()) {
            ui().showStatus(current.getName() + " wins!");
            isGameActive = false;
            return;
        }

        // Bonuses that last "until the end of your turn" stop here.
        current.setRollBonus(0);
        current.setUnchallengeable(false);

        currentPlayerIndex = (currentPlayerIndex + 1) % players.length;

        Player next = getCurrentPlayer();
        next.refillActionPoint();

        for (HeroCard hero : next.getOwnedHero()) {
            if (hero != null) {
                // ถ้าติด Void Binding ให้เป็น false ตลอดไปจนกว่าจะถอดออก
                if (hero.getItem() instanceof AbyssalMask) {
                    hero.setCanUseAbility(false);
                } else {
                    hero.setCanUseAbility(true);
                }
            }
        }

        ui().onEvent(GameEvent.TURN_STARTED);
        ui().refresh();
    }

    // ==========================================
    // Player Actions
    // ==========================================

    /**
     * Allows the current player to draw a random card from the deck.
     * Costs 1 Action Point.
     * @param player The player performing the action.
     */
    public static void drawCard(Player player) {
        if (!isGameActive) return;

        if (player.getActionPoint() < 1) {
            return;
        }

        player.drawRandomCard();
        player.decreaseActionPoint(1);

        ui().showDetail(player.getName() + " drew a card.");
        ui().refresh();
    }

    /**
     * Allows the player to play an ActionCard from their hand onto the board.
     * Handles challenge interruptions and action point deduction.
     * @param player    The player playing the card.
     * @param handIndex The index of the card in the player's hand.
     */
    public static void playCard(Player player, int handIndex) {
        if (!isGameActive) return;
        if (player.handIsEmpty()) return;
        if (player.getActionPoint() < 1) {
            return;
        }

        // Check first, so an unplayable card never leaves the hand.
        BaseCard selectedCard = player.getCardsInHand().get(handIndex);
        if (!(selectedCard instanceof ActionCard actionCard)) {
            ui().showMessage("Can't play that", selectedCard.getName() + " can only be used during a roll or a challenge.");
            return;
        }
        String reason = actionCard.whyUnplayable(player);
        if (reason != null) {
            ui().showMessage(selectedCard.getName(), reason);
            return;
        }

        player.removeCardFromHand(selectedCard);
        ui().onEvent(GameEvent.CARD_PLAYED);
        boolean success = actionCard.playCard(player);

        if (success || selectedCard instanceof HeroCard) {
            // A Hero that lost a challenge is discarded, but still costs the action.
            if (success) ui().showStatus(player.getName() + " played " + selectedCard.getName() + ".");
            player.decreaseActionPoint(1);
        } else {
            player.addCardToHand(selectedCard);
        }

        ui().refresh();
    }

    /** What a new hand costs, and how many cards it has. */
    public static final int NEW_HAND_COST = 3, NEW_HAND_SIZE = 5;

    /**
     * Discards the player's whole hand, even if it is empty, and draws a new one.
     */
    public static void drawNewHand(Player player) {
        if (!isGameActive || player.getActionPoint() < NEW_HAND_COST) return;

        while (!player.handIsEmpty()) deck.discardCard(player.getCardInHand(0));
        ui().onEvent(GameEvent.CARD_DISCARDED);
        ui().showStatus(player.getName() + " discarded their hand and drew " + NEW_HAND_SIZE + " new cards.");
        player.decreaseActionPoint(NEW_HAND_COST);
        for (int i = 0; i < NEW_HAND_SIZE; i++) player.drawRandomCard();
        ui().refresh();
    }

    /**
     * Gives up the player's remaining action points, which ends their turn.
     */
    public static void endTurn(Player player) {
        if (!isGameActive) return;
        player.setActionPoint(0);
        ui().showDetail(player.getName() + " ended the turn early.");
        ui().refresh();
    }

    /**
     * Allows the player to activate a specific hero's ability.
     * Costs 1 Action Point.
     * @param player    The player owning the hero.
     * @param heroIndex The index of the hero on the player's board.
     */
    public static void useHeroAbility(Player player, int heroIndex) {
        if (!isGameActive) return;

        if (player.getActionPoint() < 1) {
            return;
        }

        HeroCard hero = player.getHeroCard(heroIndex);
        if (hero == null) {
            return;
        }

        if (!hero.tryUseAbility(player)) {
            ui().showMessage("Ability unavailable", hero.getName() + "'s ability is sealed or was already used this turn.");
            return;
        }

        player.decreaseActionPoint(1);
        ui().refresh();
    }

    /**
     * Allows the player to attempt to complete an objective on the board.
     * Costs 2 Action Points.
     * @param player         The player attempting the objective.
     * @param objectiveIndex The index of the objective on the board (0-2).
     */
    public static void tryObjective(Player player, int objectiveIndex) {
        if (!isGameActive) return;

        if (player.getActionPoint() < 2) {
            ui().showMessage("Not enough action points", "Trying an objective costs 2 action points.");
            return;
        }

        // ✅ Attempt objective from the visible objectives array
        Objective objective = objectives[objectiveIndex];
        if (objective == null || !objective.tryToComplete(objectiveIndex, player)){
            return;
        }

        player.decreaseActionPoint(2);

        ui().refresh();
    }
}
