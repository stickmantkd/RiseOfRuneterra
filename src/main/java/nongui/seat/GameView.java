package nongui.seat;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.gamelogic.GameEngine;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything one player may know about the game at this moment, and nothing more.
 * <p>
 * It is a copy without links to the real game. It never contains other players'
 * cards or the order of the deck, so a bot cannot cheat by accident, and the same
 * view could be sent to a player on another computer.
 *
 * @param seat         Whose view this is.
 * @param currentSeat  Whose turn it is.
 * @param actionPoints The action points left in the current turn.
 * @param hand         Your own cards.
 * @param players      Every player by seat, including you.
 * @param objectives   The objectives on the table.
 * @param discardPile  The discarded cards, which are public.
 * @param deckSize     The number of cards left in the deck.
 * @param actions      What you can do now. Empty when it is not your turn.
 */
public record GameView(int seat, int currentSeat, int actionPoints, List<CardInfo> hand, List<PlayerInfo> players,
                       List<ObjectiveInfo> objectives, List<CardInfo> discardPile, int deckSize, List<Action> actions) {

    public static GameView of(Player viewer) {
        int seat = seatOf(viewer);
        List<PlayerInfo> players = new ArrayList<>();
        for (int i = 0; i < GameEngine.players.length; i++) players.add(PlayerInfo.of(i, GameEngine.players[i]));

        List<ObjectiveInfo> objectives = new ArrayList<>();
        for (int i = 0; i < GameEngine.objectives.length; i++) {
            if (GameEngine.objectives[i] != null) objectives.add(ObjectiveInfo.of(i, GameEngine.objectives[i], viewer));
        }
        return new GameView(seat, GameEngine.getCurrentPlayerIndex(), GameEngine.getCurrentPlayer().getActionPoint(),
                viewer.getCardsInHand().stream().map(CardInfo::of).toList(), List.copyOf(players), List.copyOf(objectives),
                GameEngine.deck.getDiscardPile().stream().map(CardInfo::of).toList(), GameEngine.deck.getGameDeck().size(),
                actionsFor(viewer));
    }

    /** The viewing player. */
    public PlayerInfo me() { return players.get(seat); }

    /** Everyone else, in turn order after you. */
    public List<PlayerInfo> opponents() {
        List<PlayerInfo> result = new ArrayList<>();
        for (int i = 1; i < players.size(); i++) result.add(players.get((seat + i) % players.size()));
        return result;
    }

    private static List<Action> actionsFor(Player player) {
        if (player != GameEngine.getCurrentPlayer() || !GameEngine.isGameActive()) return List.of();
        int points = player.getActionPoint();
        List<Action> actions = new ArrayList<>();
        if (points >= 1) {
            actions.add(new Action.Draw());
            List<BaseCard> hand = player.getCardsInHand();
            for (int i = 0; i < hand.size(); i++) {
                if (CardInfo.isPlayable(hand.get(i), player)) actions.add(new Action.PlayCard(i));
            }
            for (int i = 0; i < player.getOwnedHero().length; i++) {
                if (player.getHeroCard(i) != null && player.getHeroCard(i).canUseAbility()) actions.add(new Action.UseAbility(i));
            }
        }
        if (points >= 2) {
            for (int i = 0; i < GameEngine.objectives.length; i++) {
                if (GameEngine.objectives[i] != null && GameEngine.objectives[i].canTry(player)) actions.add(new Action.AttackObjective(i));
            }
        }
        if (points >= GameEngine.NEW_HAND_COST) actions.add(new Action.NewHand());
        actions.add(new Action.EndTurn());
        return List.copyOf(actions);
    }

    static int seatOf(Player player) {
        for (int i = 0; i < GameEngine.players.length; i++) {
            if (GameEngine.players[i] == player) return i;
        }
        throw new IllegalArgumentException("Not in this game: " + player.getName());
    }
}
