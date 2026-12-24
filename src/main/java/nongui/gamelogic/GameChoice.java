package nongui.gamelogic;

import nongui.baseentity.ActionCard;
import nongui.baseentity.BaseCard;
import nongui.baseentity.Objective;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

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
    public static int selectCard(Player chooser, Purpose purpose, String title, String message, List<? extends BaseCard> cards) {
        return selectCard(chooser, purpose, title, message, cards, false);
    }

    /** Same as above. When {@code required} is true, the player is told they may not decline. */
    public static int selectCard(Player chooser, Purpose purpose, String title, String message, List<? extends BaseCard> cards, boolean required) {
        if (cards.isEmpty()) return -1;
        return GameEngine.ui().chooseCard(chooser, purpose, title, message, cards, required);
    }

    /**
     * Asks a player for a card from their own hand.
     *
     * @return The index in the player's hand, or -1 if cancelled.
     */
    public static int selectCardsInHand(Player player) {
        List<BaseCard> playable = new ArrayList<>();
        for (BaseCard card : player.getCardsInHand()) {
            if (card instanceof ActionCard action && action.whyUnplayable(player) == null) playable.add(card);
        }
        if (playable.isEmpty()) {
            GameEngine.ui().showMessage("Nothing to play", "None of your cards can be played right now.");
            return -1;
        }
        int choice = selectCard(player, Purpose.ACT, "Play a card", "Choose a card from your hand", playable);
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
        int choice = GameEngine.ui().choose(player, Purpose.ACT, "Try an objective", "Choose an objective to attempt", options);
        return choice == -1 ? -1 : slots.get(choice);
    }

    /**
     * Asks a player to pick another player.
     *
     * @return The chosen player, or null if cancelled or there are no candidates.
     */
    public static Player selectPlayer(Player chooser, Purpose purpose, List<Player> candidates, String message) {
        if (candidates.isEmpty()) {
            GameEngine.ui().showMessage("No target", "There is no valid player to choose.");
            return null;
        }
        int choice = GameEngine.ui().choosePlayer(chooser, purpose, "Choose a player", message, candidates);
        return choice == -1 ? null : candidates.get(choice);
    }

    /** A Hero on the table: whose party it is in, and which slot. */
    public record Target(Player owner, int slot) {
        public HeroCard hero() { return owner.getHeroCard(slot); }
    }

    /**
     * Asks a player to pick one Hero from any of the given parties.
     *
     * @param purpose  What will happen to the Hero.
     * @param title    The card or ability that needs a target.
     * @param allowed  Which Heroes may be picked.
     * @param required true if the player may not decline.
     * @return The chosen Hero, or null if cancelled or there is nothing to choose.
     */
    public static Target selectHero(Player chooser, Purpose purpose, String title, String message, List<Player> owners,
                                    Predicate<HeroCard> allowed, boolean required) {
        List<HeroCard> heroes = new ArrayList<>();
        List<Target> targets = new ArrayList<>();
        for (Player owner : owners) {
            for (int i = 0; i < owner.getOwnedHero().length; i++) {
                HeroCard hero = owner.getHeroCard(i);
                if (hero != null && allowed.test(hero)) {
                    heroes.add(hero);
                    targets.add(new Target(owner, i));
                }
            }
        }
        if (heroes.isEmpty()) {
            GameEngine.ui().showMessage(title, "There is no Hero to choose.");
            return null;
        }
        int choice = GameEngine.ui().chooseHero(chooser, purpose, title, message, heroes, required);
        return choice == -1 ? null : targets.get(choice);
    }

    /** Asks a player to pick any Hero from the given parties, or cancel. */
    public static Target selectHero(Player chooser, Purpose purpose, String title, String message, List<Player> owners) {
        return selectHero(chooser, purpose, title, message, owners, hero -> true, false);
    }
}
