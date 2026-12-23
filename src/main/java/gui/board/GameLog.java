package gui.board;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** The latest game messages, newest first. */
public final class GameLog {

    private static final int MAX_MESSAGES = 60;
    static final ObservableList<String> MESSAGES = FXCollections.observableArrayList();

    private GameLog() {}

    public static void add(String message) {
        MESSAGES.add(0, message);
        if (MESSAGES.size() > MAX_MESSAGES) MESSAGES.remove(MAX_MESSAGES);
    }

    public static void clear() {
        MESSAGES.clear();
    }
}
