package nongui.seat;

import nongui.gamelogic.Purpose;

import java.util.List;

/**
 * A question the rules ask one player.
 *
 * @param purpose  Why it is asked.
 * @param source   The card, ability or objective that caused it.
 * @param message  The question in words.
 * @param options  The possible answers.
 * @param required Whether the player must pick one of them.
 * @param roll     The roll that can be changed, for {@link Purpose#CHANGE_ROLL}. Otherwise null.
 */
public record Choice(Purpose purpose, String source, String message, List<Option> options, boolean required, Roll roll) {

    /**
     * One possible answer. Only the parts that belong to the question are set.
     *
     * @param text  The answer in words.
     * @param card  The card it stands for, or null.
     * @param hero  The Hero it stands for, or null.
     * @param seat  The player it stands for, or -1.
     * @param value An amount: cards to discard, or how much a roll changes.
     */
    public record Option(String text, CardInfo card, HeroInfo hero, int seat, int value) { }

    /**
     * A roll that is not final yet.
     *
     * @param seat   Who rolled.
     * @param total  The current total.
     * @param target The total needed, or 0 in a challenge, where the higher roll wins.
     */
    public record Roll(int seat, int total, int target) {
        public boolean succeeds() { return target > 0 && total >= target; }
    }
}
