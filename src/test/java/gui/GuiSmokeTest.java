package gui;

import gui.board.Targeting;
import gui.dialog.Overlay;
import nongui.baseentity.Player;
import nongui.baseentity.cards.HeroCard.HeroCard;
import nongui.gamelogic.GameEngine;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Labeled;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Window;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Opens the real game and presses random buttons and cards. Needs a screen, so
 * it only runs with {@code gradlew guiTest}.
 */
@Tag("gui")
class GuiSmokeTest {

    private static final int SECONDS = 25;

    private static final Set<String> BROWSING =
            Set.of("", "Close", "Cancel", "Deck", "Discard pile", "Objectives", "How to play", "Change players", "Back", "Hold to see your cards", "Menu", "Resume");

    private final Random random = new Random(Long.getLong("ror.seed", 11));
    private final Map<String, Integer> pressed = new TreeMap<>();

    @Test
    void randomPlayNeverBreaksTheGame() throws Exception {
        List<Throwable> errors = new CopyOnWriteArrayList<>();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> errors.add(error));
        new Thread(() -> Application.launch(GameUI.class)).start();

        Scene scene = waitForScene();
        Settings.setFastRolls(random.nextBoolean()); // test with and without animations
        boolean large = random.nextBoolean();
        Platform.runLater(() -> Settings.setLargeText(large));
        // Some seats are played by bots. Seat 1 is always a person.
        boolean alone = random.nextBoolean();
        Platform.runLater(() -> {
            List<Node> kinds = new ArrayList<>(scene.getRoot().lookupAll(".combo-box"));
            for (int i = 1; i < kinds.size(); i++) {
                if (kinds.get(i) instanceof ComboBox<?> kind && (alone || random.nextBoolean())) kind.getSelectionModel().selectLast();
            }
        });
        Thread.sleep(200);
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(SECONDS);
        while (System.nanoTime() < end && errors.isEmpty()) {
            Platform.runLater(() -> press(scene, false));
            Thread.sleep(20);
        }

        // Every card still exists: count them when no choice is open.
        int[] cards = {0};
        boolean[] idle = {false};
        for (int i = 0; i < 500 && !idle[0] && errors.isEmpty(); i++) {
            CountDownLatch done = new CountDownLatch(1);
            Platform.runLater(() -> {
                if (!Overlay.isOpen() && !Targeting.isActive()) {
                    idle[0] = true;
                    cards[0] = countCards();
                }
                done.countDown(); // first, because a press may open a panel and wait for an answer
                if (!idle[0]) press(scene, true);
            });
            assertTrue(done.await(20, TimeUnit.SECONDS), "The window stopped responding");
            Thread.sleep(20);
        }
        System.out.println("Pressed: " + pressed);
        if (!errors.isEmpty()) throw new AssertionError("The game threw an error", errors.get(0));
        assertTrue(idle[0], "A panel could not be closed");
        assertEquals(107, cards[0]);
        Platform.exit();
    }

    private static Scene waitForScene() throws InterruptedException {
        for (int i = 0; i < 200; i++) {
            Thread.sleep(100);
            if (!Window.getWindows().isEmpty() && Window.getWindows().get(0).isShowing()) {
                return Window.getWindows().get(0).getScene();
            }
        }
        throw new AssertionError("The game window did not open");
    }

    private void press(Scene scene, boolean finishing) {
        List<Node> targets = new ArrayList<>();
        collect(scene.getRoot(), targets);
        targets.removeIf(n -> n instanceof Labeled b && (List.of("Quit", "Settings", "Restart game", "Change players").contains(b.getText())));
        if (targets.isEmpty()) { // the dice panel has no buttons
            for (Node scrim : scene.getRoot().lookupAll(".scrim")) {
                if (!scrim.isDisabled()) key(scrim, KeyCode.ESCAPE);
            }
            return;
        }
        // Mostly make real moves instead of only opening and closing panels.
        List<Node> moves = new ArrayList<>(targets);
        List<Node> closing = new ArrayList<>(targets);
        closing.removeIf(n -> !(n instanceof Button b && List.of("Close", "Cancel", "Back", "Resume", "Nobody, continue").contains(b.getText())));
        // Cards are choices only in panels without a Close button. Elsewhere they just show details.
        boolean viewer = closing.stream().anyMatch(n -> Set.of("Close", "Resume").contains(((Button) n).getText()));
        moves.removeIf(n -> n instanceof Button b ? BROWSING.contains(b.getText()) : viewer || !(Overlay.isOpen() || Targeting.isActive()));
        if (finishing && !closing.isEmpty()) targets = closing;
        else if (!moves.isEmpty() && random.nextInt(5) > 0) targets = moves;
        else if (viewer && random.nextBoolean()) targets = closing;
        Node target = targets.get(random.nextInt(targets.size()));
        String name = target instanceof Button b ? b.getText() : "(card)";
        pressed.merge(name, 1, Integer::sum);
        if (target instanceof Button button) button.fire();
        else key(target, KeyCode.ENTER);
    }

    private static void key(Node node, KeyCode code) {
        node.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    private static void collect(Node node, List<Node> out) {
        if (node.isDisabled()) return;
        if (node instanceof Button || node.getStyleClass().contains("clickable")) out.add(node);
        if (node instanceof Parent parent) parent.getChildrenUnmodifiable().forEach(child -> collect(child, out));
    }

    private static int countCards() {
        if (GameEngine.players[0] == null) return 107; // still on the start screen
        int total = GameEngine.deck.getGameDeck().size() + GameEngine.deck.getDiscardPile().size();
        for (Player player : GameEngine.players) {
            total += player.getCardsInHand().size();
            for (HeroCard hero : player.getOwnedHero()) {
                if (hero != null) total += hero.getItem() == null ? 1 : 2;
            }
        }
        return total;
    }
}
