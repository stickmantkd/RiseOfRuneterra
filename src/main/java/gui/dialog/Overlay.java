package gui.dialog;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Shows panels on top of the board, inside the game window, and waits for an answer.
 */
public final class Overlay {

    private static StackPane layer;
    private static Node background;
    private static HBox bar;
    private static Label toast;
    private static SequentialTransition toastTimer;

    private Overlay() {}

    /**
     * @param overlayLayer   The empty layer that panels are added to.
     * @param blockedContent The content that must not react while a panel is open.
     */
    public static void attach(StackPane overlayLayer, Node blockedContent) {
        layer = overlayLayer;
        background = blockedContent;
        layer.setPickOnBounds(false);
    }

    public static boolean isOpen() {
        return layer != null && layer.getChildren().stream().anyMatch(n -> n.getStyleClass().contains("scrim"));
    }

    /**
     * Shows a panel and waits until it is answered.
     *
     * @param onEscape The answer when Esc is pressed, or null if Esc does nothing.
     * @param build    Builds the panel. It receives a function that closes it with an answer.
     */
    @SuppressWarnings("unchecked")
    public static <T> T ask(T onEscape, Function<Consumer<T>, Region> build) {
        Object loop = new Object();
        StackPane scrim = new StackPane();
        scrim.getStyleClass().add("scrim");
        boolean[] closed = {false};

        Consumer<T> close = answer -> {
            if (closed[0]) return;
            closed[0] = true;
            layer.getChildren().remove(scrim);
            background.setDisable(isOpen());
            Platform.exitNestedEventLoop(loop, answer);
        };

        Region panel = build.apply(close);
        panel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        scrim.getChildren().add(panel);
        scrim.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE && onEscape != null) {
                e.consume();
                close.accept(onEscape);
            }
        });
        // Keyboard focus stays in the top panel.
        layer.getChildren().forEach(n -> { if (n.getStyleClass().contains("scrim")) n.setDisable(true); });
        layer.getChildren().add(scrim);
        background.setDisable(true);
        scrim.setFocusTraversable(true);
        Node first = panel.lookup(".primary");
        (first != null ? first : scrim).requestFocus();

        T answer = (T) Platform.enterNestedEventLoop(loop);

        // Hand control back to the panel below, if there is one.
        for (int i = layer.getChildren().size() - 1; i >= 0; i--) {
            Node node = layer.getChildren().get(i);
            if (node.getStyleClass().contains("scrim")) {
                node.setDisable(false);
                break;
            }
        }
        return answer;
    }

    /**
     * Shows a bar at the bottom of the window while a player chooses on the board.
     *
     * @param onCancel Runs when Cancel is pressed, or null to leave out the button.
     */
    public static void showBar(String player, String message, Runnable onCancel) {
        hideBar();
        Label name = new Label(player);
        name.getStyleClass().add("fact-name");
        bar = new HBox(16, name, new Label(message));
        bar.setAlignment(Pos.CENTER);
        bar.getStyleClass().add("choice-bar");
        if (onCancel != null) bar.getChildren().add(Dialogs.button("Cancel", "quiet", onCancel));
        bar.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(bar, Pos.BOTTOM_CENTER);
        layer.getChildren().add(bar);
    }

    public static void hideBar() {
        if (bar != null) layer.getChildren().remove(bar);
        bar = null;
    }

    /** Shows a short message that disappears by itself. */
    public static void toast(String message, String styleClass) {
        if (layer == null) return;
        if (toast != null) {
            toastTimer.stop();
            layer.getChildren().remove(toast);
        }
        Label label = new Label(message);
        label.getStyleClass().addAll("toast", styleClass);
        label.setMouseTransparent(true);
        label.setWrapText(true);
        label.setMaxWidth(560);
        StackPane.setAlignment(label, Pos.TOP_CENTER);
        layer.getChildren().add(label);

        FadeTransition fade = new FadeTransition(Duration.millis(300), label);
        fade.setToValue(0);
        // Longer messages stay longer.
        toastTimer = new SequentialTransition(new PauseTransition(Duration.millis(1600 + message.length() * 25L)), fade);
        toastTimer.setOnFinished(e -> layer.getChildren().remove(label));
        toastTimer.play();
        toast = label;
    }
}
