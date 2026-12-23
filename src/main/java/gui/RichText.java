package gui;

import nongui.baseentity.Player;
import nongui.gamelogic.GameEngine;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.Arrays;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Text with player names or rule words emphasized. */
public final class RichText {

    /** The rule words explained in the rulebook. */
    private static final Pattern RULE_WORDS =
            Pattern.compile("\\b(draws?|discard(?:s|ed)?(?! pile)|destroy(?:s|ed)?|steals?|sacrific(?:es?|ed)|challenged?)\\b", Pattern.CASE_INSENSITIVE);

    private RichText() {}

    /** Emphasizes player names, for the game log. */
    public static TextFlow names(String text, double width) {
        String names = Arrays.stream(GameEngine.players).map(Player::getName)
                .sorted(Comparator.comparingInt(String::length).reversed()) // "Ann B" before "Ann"
                .map(Pattern::quote).collect(Collectors.joining("|"));
        return flow(text, Pattern.compile("(?<!\\w)(" + names + ")(?!\\w)"), width);
    }

    /** Emphasizes rule words such as destroy and steal, for card text. */
    public static TextFlow rules(String text, double width) {
        return flow(text, RULE_WORDS, width);
    }

    private static TextFlow flow(String text, Pattern strong, double width) {
        TextFlow flow = new TextFlow();
        flow.setMaxWidth(width);
        flow.setPrefWidth(width);
        Matcher matcher = strong.matcher(text);
        int end = 0;
        while (matcher.find()) {
            add(flow, text.substring(end, matcher.start()), "rich");
            add(flow, matcher.group(), "rich-strong");
            end = matcher.end();
        }
        add(flow, text.substring(end), "rich");
        return flow;
    }

    private static void add(TextFlow flow, String part, String styleClass) {
        if (part.isEmpty()) return;
        Text text = new Text(part);
        text.getStyleClass().add(styleClass);
        flow.getChildren().add(text);
    }
}
