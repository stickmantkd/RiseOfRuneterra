package gui.dialog;

import gui.Settings;
import gui.SoundManager;
import nongui.baseentity.Player;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/** Rolls two dice on screen and waits until the players have seen the result. */
public final class DiceOverlay {

    private static final double SIZE = 96;
    private static final int SHUFFLES = 10;

    private DiceOverlay() {}

    /** @param target The total needed, or 0 if there is no fixed target. */
    public static void show(Player roller, String purpose, int dice1, int dice2, String breakdown, int target) {
        SoundManager.play(SoundManager.Sound.DICE);
        Overlay.ask(true, close -> {
            Pane left = new Pane(), right = new Pane();
            HBox dice = new HBox(24, left, right);
            dice.setAlignment(Pos.CENTER);

            Label title = new Label(roller.getName() + " rolls: " + purpose);
            title.getStyleClass().add("title");
            Label sum = new Label(" ");
            sum.getStyleClass().add("roll-sum");
            Label need = new Label(target > 0 ? "Needs " + target + " or more" : "Higher roll wins");
            VBox panel = new VBox(18, title, dice, sum, need);
            panel.setAlignment(Pos.CENTER);
            panel.setMinWidth(380);
            panel.getStyleClass().add("panel");

            PauseTransition hold = new PauseTransition(Duration.millis(Settings.fastRolls() ? 500 : 1500));
            hold.setOnFinished(e -> close.accept(true));
            Runnable reveal = () -> {
                face(left, dice1);
                face(right, dice2);
                sum.setText(breakdown);
                hold.play();
            };

            if (Settings.fastRolls()) {
                reveal.run();
            } else {
                Timeline shuffle = new Timeline(new KeyFrame(Duration.millis(65), e -> {
                    face(left, 1 + (int) (Math.random() * 6));
                    face(right, 1 + (int) (Math.random() * 6));
                }));
                face(left, 1);
                face(right, 6);
                shuffle.setCycleCount(SHUFFLES);
                shuffle.setOnFinished(e -> reveal.run());
                shuffle.play();
                // First click shows the result, the next one continues.
                panel.setOnMouseClicked(e -> {
                    if (shuffle.getStatus() == Animation.Status.RUNNING) {
                        shuffle.stop();
                        reveal.run();
                    } else {
                        hold.stop();
                        close.accept(true);
                    }
                });
                return panel;
            }
            panel.setOnMouseClicked(e -> close.accept(true));
            return panel;
        });
    }

    private static void face(Pane die, int value) {
        die.getStyleClass().setAll("die");
        die.setMinSize(SIZE, SIZE);
        die.setMaxSize(SIZE, SIZE);
        die.getChildren().clear();
        double a = SIZE * 0.25, b = SIZE * 0.5, c = SIZE * 0.75;
        if (value % 2 == 1) pip(die, b, b);
        if (value > 1) { pip(die, a, a); pip(die, c, c); }
        if (value > 3) { pip(die, a, c); pip(die, c, a); }
        if (value == 6) { pip(die, a, b); pip(die, c, b); }
    }

    private static void pip(Pane die, double x, double y) {
        Circle pip = new Circle(x, y, SIZE * 0.085);
        pip.getStyleClass().add("pip");
        die.getChildren().add(pip);
    }
}
