package nongui.seat;

import nongui.baseentity.Player;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.HeadlessInteraction;

import java.util.List;

/** Carries out the turns of seats that have a {@link SeatController}. */
public final class BotRunner {

    /** After this many actions in a row that cost nothing, the turn ends. */
    private static final int MAX_IDLE_ACTIONS = 5;

    private static Player idlePlayer;
    private static int idleActions;

    private BotRunner() {}

    /** Lets the current seat's controller do one action. Does not pass the turn. */
    public static void step() {
        Player player = GameEngine.getCurrentPlayer();
        SeatInteraction seats = (SeatInteraction) GameEngine.ui();
        int before = player.getActionPoint();
        perform(player, seats.nextAction(player));

        // Cancelling a card costs nothing, so a bot could do it forever.
        if (player != idlePlayer || player.getActionPoint() != before) idleActions = 0;
        else idleActions++;
        idlePlayer = player;
        if (idleActions >= MAX_IDLE_ACTIONS) {
            idleActions = 0;
            GameEngine.endTurn(player);
            System.err.println(player.getName() + " repeated actions that change nothing, so the turn was ended.");
        }
    }

    /**
     * Plays a whole game without a screen, for tests and simulations.
     *
     * @param controllers One per seat, 2 to 6.
     * @param maxTurns    Stops the game when it takes too long.
     * @return The winner's seat, or -1 if nobody won in time.
     */
    public static int playGame(List<? extends SeatController> controllers, int maxTurns) {
        GameEngine.setInteraction(new SeatInteraction(new HeadlessInteraction(), List.copyOf(controllers), true));
        GameEngine.reStartGame(controllers.size());
        idlePlayer = null;
        for (int turn = 0; turn < maxTurns; ) {
            Player player = GameEngine.getCurrentPlayer();
            step();
            if (player.isWinning()) {
                int winner = GameEngine.getCurrentPlayerIndex();
                GameEngine.nextTurn(); // ends the game
                return winner;
            }
            if (player.getActionPoint() == 0) {
                GameEngine.nextTurn();
                turn++;
            }
        }
        return -1;
    }

    private static void perform(Player player, Action action) {
        switch (action) {
            case Action.Draw ignored -> GameEngine.drawCard(player);
            case Action.PlayCard play -> GameEngine.playCard(player, play.handIndex());
            case Action.UseAbility use -> GameEngine.useHeroAbility(player, use.slot());
            case Action.AttackObjective attack -> GameEngine.tryObjective(player, attack.slot());
            case Action.NewHand ignored -> GameEngine.drawNewHand(player);
            case Action.EndTurn ignored -> GameEngine.endTurn(player);
        }
    }
}
