package gui.screen;

import gui.dialog.Dialogs;
import nongui.bot.Bots;
import nongui.gamelogic.GameEngine;
import nongui.seat.SeatController;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The first screen: title, player names and rules. */
public final class StartScreen extends StackPane {

    private static final int MAX_NAME = 12;

    /**
     * Who sits in a seat.
     *
     * @param bot Makes the bot that plays, or null for a person.
     */
    public record Seat(String name, Supplier<SeatController> bot) { }

    private static final String PERSON = "Person";

    /** @param onStart Receives one seat per player. */
    public StartScreen(Consumer<List<Seat>> onStart) {
        getStyleClass().add("start");

        HBox art = new HBox();
        for (String leader : new String[]{"Darius", "Garen", "Ryze", "Soraka", "Teemo", "Zed"}) {
            Image image = new Image(StartScreen.class.getResource("/card/leader/" + leader + ".png").toExternalForm(), 0, 768, true, true);
            ImageView view = new ImageView(image);
            view.setFitHeight(768);
            view.setPreserveRatio(true);
            // Show the middle strip of each portrait.
            double strip = 1366 / 6.0;
            view.setViewport(new javafx.geometry.Rectangle2D((image.getWidth() - strip) / 2, 0, strip, 768));
            art.getChildren().add(view);
        }
        Region shade = new Region();
        shade.getStyleClass().add("start-shade");

        Label title = new Label("Rise of Runeterra");
        title.getStyleClass().add("game-title");
        Label intro = new Label("For two to six players, people or bots. Gather Heroes, defeat objectives, and spoil everyone else's rolls.");
        intro.setWrapText(true);
        intro.setMaxWidth(440);

        List<TextField> fields = new ArrayList<>();
        List<ComboBox<String>> kinds = new ArrayList<>();
        List<HBox> rows = new ArrayList<>();
        VBox names = new VBox(10);
        for (int i = 0; i < GameEngine.MAX_PLAYERS; i++) {
            TextField field = new TextField();
            field.setPromptText("Player " + (i + 1));
            field.setAccessibleText("Name of player " + (i + 1));
            field.setTextFormatter(new TextFormatter<>(c -> c.getControlNewText().length() <= MAX_NAME ? c : null));
            fields.add(field);
            Label number = new Label("Player " + (i + 1));
            number.setMinWidth(70);
            ComboBox<String> kind = new ComboBox<>();
            kind.getItems().add(PERSON);
            kind.getItems().addAll(Bots.all().keySet());
            kind.setValue(PERSON);
            kind.setAccessibleText("Who plays as player " + (i + 1));
            kinds.add(kind);
            HBox row = new HBox(12, number, field);
            if (!Bots.all().isEmpty()) row.getChildren().add(kind);
            row.setAlignment(Pos.CENTER_LEFT);
            rows.add(row);
        }

        // Pick the number of players, then only that many names are asked for.
        ToggleGroup counts = new ToggleGroup();
        HBox countRow = new HBox(8, new Label("Players"));
        countRow.setAlignment(Pos.CENTER_LEFT);
        for (int count = GameEngine.MIN_PLAYERS; count <= GameEngine.MAX_PLAYERS; count++) {
            int players = count;
            ToggleButton button = new ToggleButton(String.valueOf(count));
            button.setToggleGroup(counts);
            button.setAccessibleText(count + " players");
            button.setOnAction(e -> {
                button.setSelected(true); // pressing the chosen number again keeps it chosen
                names.getChildren().setAll(rows.subList(0, players));
            });
            countRow.getChildren().add(button);
            if (count == GameEngine.players.length) button.setSelected(true);
        }
        names.getChildren().setAll(rows.subList(0, GameEngine.players.length));

        HBox buttons = new HBox(10,
                Dialogs.button("Start game", "primary", () -> onStart.accept(seats(fields.subList(0, names.getChildren().size()), kinds))),
                Dialogs.button("How to play", "quiet", Dialogs::help),
                Dialogs.button("Settings", "quiet", Dialogs::settings));

        VBox form = new VBox(20, title, intro, countRow, names, buttons);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setMaxWidth(720);
        StackPane.setAlignment(form, Pos.CENTER_LEFT);
        form.getStyleClass().add("start-form");
        getChildren().addAll(art, shade, form);
    }

    /** Empty names become "Player 1" or "Bot 1". Repeated names get their number added. */
    private static List<Seat> seats(List<TextField> fields, List<ComboBox<String>> kinds) {
        List<Seat> seats = new ArrayList<>();
        Set<String> used = new HashSet<>();
        for (int i = 0; i < fields.size(); i++) {
            Supplier<SeatController> bot = Bots.all().get(kinds.get(i).getValue()); // null for a person
            String name = fields.get(i).getText().strip();
            if (name.isEmpty()) name = (bot == null ? "Player " : "Bot ") + (i + 1);
            if (!used.add(name)) name += " (" + (i + 1) + ")";
            seats.add(new Seat(name, bot));
        }
        return seats;
    }
}
