package nongui.gamelogic;

import nongui.baseentity.ActionCard;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns common game choices (cards, players, heroes, objectives) into option
 * lists for the active {@link GameInteraction}.
 */
public final class GameChoice {

    private GameChoice() {}

    /**
     * Asks a player to pick one of the given cards.
     *
     * @return The index in {@code cards}, or -1 if cancelled or empty.
     */
    public static int selectCard(Player chooser, String title, String message, List<? extends BaseCard> cards) {
        return selectCard(chooser, title, message, cards, false);
    }

    /** Same as above. When {@code required} is true, the player is told they may not decline. */
    public static int selectCard(Player chooser, String title, String message, List<? extends BaseCard> cards, boolean required) {
        if (cards.isEmpty()) return -1;
        return GameEngine.ui().chooseCard(chooser, title, message, cards, required);
    }

    /**
     * Asks a player for a card from their own hand.
     *
     * @return The index in the player's hand, or -1 if cancelled.
     */
    public static int selectCardsInHand(Player player) {
        List<BaseCard> playable = new ArrayList<>();
        for (BaseCard card : player.getCardsInHand()) {
            if (card instanceof ActionCard) playable.add(card);
        }
        if (playable.isEmpty()) {
            GameEngine.ui().showMessage("Nothing to play", "Your cards can only be used during rolls and challenges.");
            return -1;
        }
        int choice = selectCard(player, "Play a card", "Choose a card from your hand", playable);
        return choice == -1 ? -1 : player.getCardsInHand().indexOf(playable.get(choice));
    }

    /**
     * Asks a player for one of the visible objectives. Empty slots are skipped.
     *
     * @return The objective's slot, or -1 if cancelled.
     */
    public static int selectObjective(Player player) {
        List<String> options = new ArrayList<>();
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < GameEngine.objectives.length; i++) {
            Objective objective = GameEngine.objectives[i];
            if (objective != null) {
                options.add(objective.getName() + " (" + objective.getMinTargetRoll() + "+)");
                slots.add(i);
            }
        }
        if (options.isEmpty()) return -1;
        int choice = GameEngine.ui().choose(player, "Try an objective", "Choose an objective to attempt", options);
        return choice == -1 ? -1 : slots.get(choice);
    }

    /**
     * Asks a player to pick another player.
     *
     * @return The chosen player, or null if cancelled or there are no candidates.
     */
    public static Player selectPlayer(Player chooser, List<Player> candidates, String message) {
        if (candidates.isEmpty()) {
            GameEngine.ui().showMessage("No target", "There is no valid player to choose.");
            return null;
        }
        List<String> options = new ArrayList<>();
        for (Player candidate : candidates) options.add(candidate.getName());
        int choice = GameEngine.ui().choose(chooser, "Choose a player", message, options);
        return choice == -1 ? null : candidates.get(choice);
    }

    /**
     * Asks a player to pick a Hero from someone's party.
     *
     * @return The Hero's slot on the owner's board, or -1 if cancelled or empty.
     */
    public static int selectHeroCard(Player chooser, Player owner, String message) {
        return selectHeroCard(chooser, owner, message, false);
    }

    /** Same as above. When {@code required} is true, the player is told they may not decline. */
    public static int selectHeroCard(Player chooser, Player owner, String message, boolean required) {
        List<HeroCard> heroes = new ArrayList<>();
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < owner.getOwnedHero().length; i++) {
            if (owner.getHeroCard(i) != null) {
                heroes.add(owner.getHeroCard(i));
                slots.add(i);
            }
        }
        int choice = selectCard(chooser, owner.getName() + "'s party", message, heroes, required);
        return choice == -1 ? -1 : slots.get(choice);
    }
}
