package nongui.gameutils;

import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.listofcards.itemcard.BuffItem.BlueBuff;
import nongui.listofcards.itemcard.BuffItem.TearOfTheGoddess;
import nongui.listofcards.itemcard.CurseItem.DarkSeal;
import nongui.listofcards.itemcard.CurseItem.FrozenHeart;

import java.util.Random;
import java.util.function.IntSupplier;

/**
 * All dice rolls: two dice, plus leader, item and objective bonuses, plus Modifier cards.
 */
public final class DiceUtils {

    private static final Random RANDOM = new Random();

    /** Supplies each die value. Replaceable so tests can fix the rolls. */
    private static IntSupplier die = () -> RANDOM.nextInt(6) + 1;

    private DiceUtils() {}

    /** Replaces the die, or restores the random one when given null. */
    public static void setDie(IntSupplier newDie) {
        die = newDie != null ? newDie : () -> RANDOM.nextInt(6) + 1;
    }

    /**
     * Rolls to defeat an objective.
     *
     * @return The total after bonuses and Modifier cards.
     */
    public static int rollForObjective(Player player, String objective, int target) {
        Bonuses bonuses = new Bonuses().add(player.getRollBonus(), "turn bonus");
        if (player.getOwnedLeader().getUnitClass() == UnitClass.Maskman) bonuses.add(1, "leader");
        return roll(player, objective, target, bonuses);
    }

    /**
     * Rolls for one side of a challenge.
     *
     * @return The total after bonuses and Modifier cards.
     */
    public static int rollForChallenge(Player player) {
        Bonuses bonuses = new Bonuses()
                .add(player.getRollBonus(), "turn bonus")
                .add(player.getPermanentChallengeBonus(), "Infernal Drake");
        if (player.getOwnedLeader().getUnitClass() == UnitClass.Fighter) bonuses.add(2, "leader");
        return roll(player, "Challenge", 0, bonuses);
    }

    /**
     * Rolls to use a Hero's ability, and applies Items that react to the result.
     *
     * @return true if the final total reaches the target.
     */
    public static boolean rollForAbility(HeroCard hero, int target) {
        Player owner = hero.getOwner();
        Bonuses bonuses = new Bonuses()
                .add(owner.getRollBonus(), "turn bonus")
                .add(owner.getPermanentAbilityBonus(), "Blue Sentinel");
        if (owner.getOwnedLeader().getUnitClass() == UnitClass.Support) bonuses.add(1, "leader");
        if (hero.getItem() instanceof BlueBuff) bonuses.add(2, "Blue Buff");
        if (hero.getItem() instanceof FrozenHeart) bonuses.add(-2, "Frozen Heart");

        int total = roll(owner, hero.getName(), target, bonuses);
        boolean success = total >= target;
        GameEngine.ui().showRollResult(owner, hero.getName(), total, target, success);

        if (!success && hero.getItem() instanceof TearOfTheGoddess) {
            GameEngine.ui().showStatus("Tear of the Goddess: " + owner.getName() + " draws a card.");
            owner.drawRandomCard();
        } else if (success && hero.getItem() instanceof DarkSeal) {
            GameplayUtils.discardCards(owner, 1, "Dark Seal");
        }
        return success;
    }

    private static int roll(Player player, String purpose, int target, Bonuses bonuses) {
        int dice1 = die.getAsInt();
        int dice2 = die.getAsInt();
        int total = dice1 + dice2 + bonuses.total;
        player.setCurrentRoll(total);

        String breakdown = dice1 + " + " + dice2 + bonuses.text + " = " + total;
        GameEngine.ui().showRoll(player, purpose, dice1, dice2, breakdown, total, target);

        total = ModifierUtils.TriggerModifier(total, player);
        player.setCurrentRoll(total);
        return total;
    }

    /** Adds up bonuses and remembers where they came from. */
    private static final class Bonuses {
        private int total = 0;
        private final StringBuilder text = new StringBuilder();

        Bonuses add(int value, String source) {
            if (value != 0) {
                total += value;
                text.append(value > 0 ? " + " : " - ").append(Math.abs(value)).append(" (").append(source).append(")");
            }
            return this;
        }
    }
}
