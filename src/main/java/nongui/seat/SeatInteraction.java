package nongui.seat;

import nongui.baseentity.BaseCard;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.baseentity.cards.ModifierCard.ModifierCard;
import nongui.baseentity.properties.UnitClass;
import nongui.gamelogic.GameEngine;
import nongui.gamelogic.GameEvent;
import nongui.gamelogic.GameInteraction;
import nongui.gamelogic.Purpose;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Sends every decision to the seat it belongs to. People are asked at the table,
 * which is the screen. All other seats are asked through their {@link SeatController}.
 */
public final class SeatInteraction implements GameInteraction {

    private final GameInteraction table;
    private final List<SeatController> controllers;
    private final boolean strict;
    private int rollTarget;

    /**
     * @param table       Asks people and shows events.
     * @param controllers One per seat, or null for a person.
     * @param strict      true to throw an error when a controller answers wrongly. Otherwise
     *                    the error is printed and a safe answer is used, so the game goes on.
     */
    public SeatInteraction(GameInteraction table, List<SeatController> controllers, boolean strict) {
        this.table = table;
        this.controllers = Collections.unmodifiableList(new ArrayList<>(controllers)); // List.copyOf forbids null
        this.strict = strict;
    }

    // ==========================================
    // Seats
    // ==========================================

    /** Whether a person at this computer plays for this player. */
    public static boolean isHuman(Player player) {
        return !(GameEngine.ui() instanceof SeatInteraction seats) || seats.controllerOf(player) == null;
    }

    public static List<Player> humans() {
        List<Player> result = new ArrayList<>();
        for (Player player : GameEngine.players) {
            if (isHuman(player)) result.add(player);
        }
        return result;
    }

    private SeatController controllerOf(Player player) {
        int seat = GameView.seatOf(player);
        return seat < controllers.size() ? controllers.get(seat) : null;
    }

    /** Asks the current seat's controller for its next action. Always returns a legal one. */
    Action nextAction(Player player) {
        GameView view = GameView.of(player);
        return safely(() -> {
            Action action = controllerOf(player).chooseAction(view);
            if (!view.actions().contains(action)) throw new IllegalStateException("Not a legal action: " + action);
            return action;
        }, new Action.EndTurn());
    }

    // ==========================================
    // Decisions
    // ==========================================

    private int ask(Player player, Choice choice) {
        if (choice.options().isEmpty()) return SeatController.DECLINE;
        return safely(() -> {
            int answer = controllerOf(player).choose(GameView.of(player), choice);
            boolean declined = answer == SeatController.DECLINE && !choice.required();
            if (!declined && (answer < 0 || answer >= choice.options().size())) {
                throw new IllegalStateException("Not a valid answer to " + choice.purpose() + ": " + answer);
            }
            return answer;
        }, choice.required() ? 0 : SeatController.DECLINE);
    }

    private <T> T safely(Supplier<T> question, T fallback) {
        try {
            return question.get();
        } catch (RuntimeException e) {
            if (strict) throw e;
            e.printStackTrace();
            return fallback;
        }
    }

    @Override
    public int choose(Player chooser, Purpose purpose, String title, String message, List<String> options) {
        if (isPerson(chooser)) return table.choose(chooser, purpose, title, message, options);
        List<Choice.Option> answers = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) answers.add(new Choice.Option(options.get(i), null, null, -1, i));
        return ask(chooser, new Choice(purpose, title, message, answers, false, null));
    }

    @Override
    public int choosePlayer(Player chooser, Purpose purpose, String title, String message, List<Player> players) {
        if (isPerson(chooser)) return table.choosePlayer(chooser, purpose, title, message, players);
        List<Choice.Option> answers = players.stream()
                .map(p -> new Choice.Option(p.getName(), null, null, GameView.seatOf(p), 0)).toList();
        return ask(chooser, new Choice(purpose, title, message, answers, false, null));
    }

    @Override
    public int chooseCard(Player chooser, Purpose purpose, String title, String message, List<? extends BaseCard> cards, boolean required) {
        if (isPerson(chooser)) return table.chooseCard(chooser, purpose, title, message, cards, required);
        List<Choice.Option> answers = new ArrayList<>();
        for (BaseCard card : cards) answers.add(new Choice.Option(card.getName(), CardInfo.of(card), null, -1, 0));
        return ask(chooser, new Choice(purpose, title, message, answers, required, null));
    }

    @Override
    public int chooseHero(Player chooser, Purpose purpose, String title, String message, List<HeroCard> heroes, boolean required) {
        if (isPerson(chooser)) return table.chooseHero(chooser, purpose, title, message, heroes, required);
        List<Choice.Option> answers = new ArrayList<>();
        for (HeroCard hero : heroes) {
            HeroInfo info = infoOf(hero);
            answers.add(new Choice.Option(hero.getName(), null, info, info.seat(), 0));
        }
        return ask(chooser, new Choice(purpose, title, message, answers, required, null));
    }

    private static HeroInfo infoOf(HeroCard hero) {
        for (int seat = 0; seat < GameEngine.players.length; seat++) {
            Player owner = GameEngine.players[seat];
            for (int slot = 0; slot < owner.getOwnedHero().length; slot++) {
                if (owner.getHeroCard(slot) == hero) return HeroInfo.of(seat, slot, owner);
            }
        }
        throw new IllegalArgumentException("Not on the table: " + hero.getName());
    }

    @Override
    public boolean confirm(Player player, Purpose purpose, String title, String message, BaseCard card) {
        if (isPerson(player)) return table.confirm(player, purpose, title, message, card);
        Choice.Option yes = new Choice.Option("Yes", CardInfo.of(card), null, -1, 0);
        return ask(player, new Choice(purpose, title, message, List.of(yes), false, null)) == 0;
    }

    @Override
    public boolean confirmChallenge(Player challenger, Player challenged, BaseCard card) {
        if (isPerson(challenger)) return table.confirmChallenge(challenger, challenged, card);
        Choice.Option yes = new Choice.Option("Challenge", CardInfo.of(card), null, GameView.seatOf(challenged), 0);
        return ask(challenger, new Choice(Purpose.CHALLENGE, card.getName(),
                "Challenge " + challenged.getName() + "'s " + card.getName() + "?", List.of(yes), false, null)) == 0;
    }

    /** Bots answer first, one at a time. Then the people at the table are asked together. */
    @Override
    public ModifierPlay chooseModifier(Player roller) {
        int first = GameView.seatOf(roller);
        for (int i = 0; i < GameEngine.players.length; i++) {
            Player player = GameEngine.players[(first + i) % GameEngine.players.length];
            if (isPerson(player)) continue;
            ModifierPlay play = askForModifier(player, roller);
            if (play != null) return play;
        }
        boolean personHasModifier = humans().stream()
                .anyMatch(p -> p.getCardsInHand().stream().anyMatch(ModifierCard.class::isInstance));
        return personHasModifier ? table.chooseModifier(roller) : null;
    }

    private ModifierPlay askForModifier(Player player, Player roller) {
        // The Tank leader makes every Modifier card stronger by one.
        int extra = player.getOwnedLeader().getUnitClass() == UnitClass.Tank ? 1 : 0;
        List<Choice.Option> options = new ArrayList<>();
        List<ModifierPlay> plays = new ArrayList<>();
        for (BaseCard card : player.getCardsInHand()) {
            if (!(card instanceof ModifierCard modifier)) continue;
            for (int effect = 0; effect <= 1; effect++) {
                if (modifier.getEffect(effect) == 0) continue;
                int value = modifier.getEffect(effect) + (effect == 0 ? extra : -extra);
                options.add(new Choice.Option((value > 0 ? "+" : "") + value + " with " + card.getName(), CardInfo.of(card), null, -1, value));
                plays.add(new ModifierPlay(player, modifier, effect));
            }
        }
        Choice.Roll roll = new Choice.Roll(GameView.seatOf(roller), roller.getCurrentRoll(), rollTarget);
        int answer = ask(player, new Choice(Purpose.CHANGE_ROLL, "Roll", "Change " + roller.getName() + "'s roll?", options, false, roll));
        return answer == SeatController.DECLINE ? null : plays.get(answer);
    }

    private boolean isPerson(Player player) {
        return controllerOf(player) == null;
    }

    // ==========================================
    // Events: always shown at the table
    // ==========================================

    @Override
    public void showChallenge(Player challenger, Player challenged, BaseCard card) { table.showChallenge(challenger, challenged, card); }

    @Override
    public void showChallengeResult(boolean success, Player challenger, String message) { table.showChallengeResult(success, challenger, message); }

    @Override
    public void showRoll(Player roller, String purpose, int dice1, int dice2, String breakdown, int total, int target) {
        rollTarget = target;
        table.showRoll(roller, purpose, dice1, dice2, breakdown, total, target);
    }

    @Override
    public void showRollResult(Player roller, String purpose, int total, int target, boolean success) {
        table.showRollResult(roller, purpose, total, target, success);
    }

    @Override
    public void showMessage(String title, String message) { table.showMessage(title, message); }

    @Override
    public void showStatus(String message) { table.showStatus(message); }

    @Override
    public void showDetail(String message) { table.showDetail(message); }

    @Override
    public void onEvent(GameEvent event) { table.onEvent(event); }

    @Override
    public void refresh() { table.refresh(); }
}
