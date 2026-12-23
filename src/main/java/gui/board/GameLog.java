package gui.board;

import nongui.baseentity.Player;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** What happened in the game, grouped by turn. */
public final class GameLog {

    private static final int MAX_TURNS = 24;

    /** @param detail true for small events that a recap leaves out, such as single dice. */
    record Line(String text, boolean detail) { }

    record TurnLog(Player player, List<Line> lines) { }

    /** Newest turn first. The lines inside a turn are in order. */
    static final List<TurnLog> TURNS = new ArrayList<>();
    /** Grows with every change, so views can follow the log. */
    static final IntegerProperty VERSION = new SimpleIntegerProperty();

    /** What a player missed. Events that name the player come separately, to be shown first. */
    public record Recap(List<String> aboutYou, List<String> others) {
        public boolean isEmpty() { return aboutYou.isEmpty() && others.isEmpty(); }
    }

    private GameLog() {}

    public static void clear() {
        TURNS.clear();
        changed();
    }

    public static void startTurn(Player player) {
        TURNS.add(0, new TurnLog(player, new ArrayList<>()));
        if (TURNS.size() > MAX_TURNS) TURNS.remove(MAX_TURNS);
        changed();
    }

    public static void add(String text) { add(text, false); }

    public static void addDetail(String text) { add(text, true); }

    private static void add(String text, boolean detail) {
        if (TURNS.isEmpty()) return;
        TURNS.get(0).lines().add(new Line(text, detail));
        changed();
    }

    /** Collects everything since the player's previous turn, oldest first. */
    public static Recap recapFor(Player player) {
        List<String> about = new ArrayList<>(), others = new ArrayList<>();
        int start = 0;
        for (int i = 0; i < TURNS.size(); i++) {
            if (i > 0 && TURNS.get(i).player() == player) break;
            start = i;
        }
        Pattern name = Pattern.compile("(?<!\\w)" + Pattern.quote(player.getName()) + "(?!\\w)");
        for (int i = start; i >= 0; i--) {
            if (TURNS.get(i).player() == player) continue;
            for (Line line : TURNS.get(i).lines()) {
                if (line.detail()) continue;
                (name.matcher(line.text()).find() ? about : others).add(line.text());
            }
        }
        return new Recap(about, others);
    }

    private static void changed() {
        VERSION.set(VERSION.get() + 1);
    }
}
