package nongui.bot;

import nongui.seat.SeatController;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The bots that can be chosen on the start screen. Add new ones here. */
public final class Bots {

    private static final Map<String, Supplier<SeatController>> ALL = new LinkedHashMap<>();

    static {
        ALL.put("Example bot", ExampleBot::new);
    }

    private Bots() {}

    /** Names mapped to a way of making a new bot. Every seat gets its own. */
    public static Map<String, Supplier<SeatController>> all() {
        return Collections.unmodifiableMap(ALL);
    }
}
