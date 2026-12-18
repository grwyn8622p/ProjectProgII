package com.racegame.ui;

import com.racegame.track.RaceEngine;
import com.racegame.vehicle.Vehicle;
import com.racegame.vehicle.VehicleType;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;

/**
 * The main menu: each player picks a vehicle, then the number of laps is
 * chosen. Both players may pick the same vehicle; their colors tell them apart.
 */
public class MenuView {

    private final VBox root;
    private final PlayerSelector[] selectors = new PlayerSelector[2];
    private final ToggleGroup lapGroup = new ToggleGroup();

    /**
     * @param initial     the choices selected when the menu opens
     * @param onStartRace receives the choices when Start Race is clicked
     */
    public MenuView(RaceSettings initial, Consumer<RaceSettings> onStartRace) {
        Label title = new Label("TOP-DOWN RACING");
        title.getStyleClass().add("menu-title");
        Label subtitle = new Label("TWO PLAYERS  •  ONE CIRCUIT  •  ONE WINNER");
        subtitle.getStyleClass().add("menu-subtitle");

        selectors[0] = new PlayerSelector(0,
                "W  accelerate     S  brake / reverse     A, D  steer",
                initial.getVehicle(0));
        selectors[1] = new PlayerSelector(1,
                "↑  accelerate     ↓  brake / reverse     ←, →  steer",
                initial.getVehicle(1));
        HBox players = new HBox(30, selectors[0].box, selectors[1].box);
        players.setAlignment(Pos.CENTER);

        Button start = new Button("START RACE");
        start.setId("start-button");
        start.getStyleClass().addAll("primary-button", "start-button");
        start.setDefaultButton(true); // the Enter key also starts the race
        start.setOnAction(event -> onStartRace.accept(getSettings()));

        root = new VBox(14, new VBox(0, centered(title), centered(subtitle)),
                players, createLapChooser(initial.getLaps()), start);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("menu-root");
    }

    private static HBox centered(Label label) {
        HBox box = new HBox(label);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private HBox createLapChooser(int selectedLaps) {
        Label caption = new Label("LAPS");
        caption.getStyleClass().add("section-caption");
        HBox chooser = new HBox(12, caption);
        chooser.setAlignment(Pos.CENTER);

        for (int laps : RaceEngine.LAP_OPTIONS) {
            ToggleButton button = new ToggleButton(String.valueOf(laps));
            button.setId("laps-" + laps);
            button.getStyleClass().add("lap-button");
            button.setUserData(laps);
            button.setToggleGroup(lapGroup);
            button.setSelected(laps == selectedLaps);
            chooser.getChildren().add(button);
        }
        keepOneSelected(lapGroup);
        return chooser;
    }

    /** Clicking the selected button again must not leave nothing selected. */
    private static void keepOneSelected(ToggleGroup group) {
        group.selectedToggleProperty().addListener((property, previous, current) -> {
            if (current == null) {
                group.selectToggle(previous);
            }
        });
    }

    public RaceSettings getSettings() {
        return new RaceSettings(selectors[0].getSelected(), selectors[1].getSelected(),
                (Integer) lapGroup.getSelectedToggle().getUserData());
    }

    public Region getRoot() {
        return root;
    }

    /** The largest value of a statistic among all vehicles, for the stat bars. */
    private static double highest(ToDoubleFunction<Vehicle> statistic) {
        double highest = 0;
        for (VehicleType type : VehicleType.values()) {
            highest = Math.max(highest, statistic.applyAsDouble(type.create()));
        }
        return highest;
    }

    /** One player's half of the menu. */
    private static final class PlayerSelector {

        private final VBox box;
        private final ToggleGroup group = new ToggleGroup();
        private final StatRow topSpeed = new StatRow("Max speed");
        private final StatRow acceleration = new StatRow("Acceleration");
        private final StatRow handling = new StatRow("Handling");
        private final Label special = new Label();

        PlayerSelector(int index, String controls, VehicleType initial) {
            Label heading = new Label("PLAYER " + (index + 1));
            heading.getStyleClass().addAll("player-heading",
                    Theme.playerStyle(index) + "-text");
            Label controlText = new Label(controls);
            controlText.getStyleClass().add("controls-text");

            HBox cards = new HBox(12);
            cards.setAlignment(Pos.CENTER);
            for (VehicleType type : VehicleType.values()) {
                cards.getChildren().add(card(index, type, type == initial));
            }

            special.getStyleClass().add("special-text");
            special.setWrapText(true);
            special.setMinHeight(40);

            box = new VBox(10, heading, controlText, cards,
                    topSpeed.row, acceleration.row, handling.row, special);
            box.getStyleClass().addAll("player-panel", Theme.playerStyle(index));
            box.setPrefWidth(590);

            group.selectedToggleProperty().addListener(
                    (property, previous, current) -> showStatistics(current));
            keepOneSelected(group);
            showStatistics(group.getSelectedToggle());
        }

        private ToggleButton card(int playerIndex, VehicleType type, boolean selected) {
            Group picture = VehicleRenderer.create(type, Theme.playerColor(playerIndex));
            picture.setScaleX(1.8);
            picture.setScaleY(1.8);
            StackPane pictureBox = new StackPane(new Group(picture));
            pictureBox.setPrefSize(150, 76);

            ToggleButton card = new ToggleButton(type.getDisplayName(), pictureBox);
            card.setId("vehicle-" + playerIndex + "-" + type.name());
            card.setContentDisplay(ContentDisplay.TOP);
            card.getStyleClass().add("vehicle-card");
            card.setUserData(type);
            card.setToggleGroup(group);
            card.setSelected(selected);
            return card;
        }

        private void showStatistics(Toggle toggle) {
            if (toggle == null) {
                return; // keepOneSelected selects the previous card again
            }
            // Numbers come from a real vehicle object, so they cannot be out of date.
            Vehicle vehicle = ((VehicleType) toggle.getUserData()).create();

            topSpeed.show(vehicle.getMaxSpeed() / highest(Vehicle::getMaxSpeed),
                    DisplayFormat.toKmh(vehicle.getMaxSpeed()) + " km/h");
            acceleration.show(vehicle.getAcceleration() / highest(Vehicle::getAcceleration),
                    DisplayFormat.toKmh(vehicle.getAcceleration()) + " km/h per s");
            handling.show(vehicle.getHandling() / highest(Vehicle::getHandling),
                    Math.round(vehicle.getHandling()) + "°/s turning");
            special.setText("★  " + vehicle.getSpecialEffect());
        }

        VehicleType getSelected() {
            return (VehicleType) group.getSelectedToggle().getUserData();
        }
    }

    /** A labelled bar with its number. */
    private static final class StatRow {

        private final HBox row;
        private final ProgressBar bar = new ProgressBar();
        private final Label value = new Label();

        StatRow(String name) {
            Label label = new Label(name);
            label.getStyleClass().add("stat-name");
            label.setMinWidth(115);
            value.getStyleClass().add("stat-value");
            value.setMinWidth(130);
            bar.getStyleClass().add("stat-bar");
            bar.setPrefWidth(270);
            row = new HBox(12, label, bar, value);
            row.setAlignment(Pos.CENTER_LEFT);
        }

        void show(double fraction, String text) {
            bar.setProgress(fraction);
            value.setText(text);
        }
    }
}
