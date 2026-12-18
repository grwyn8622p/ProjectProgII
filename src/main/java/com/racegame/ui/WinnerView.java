package com.racegame.ui;

import com.racegame.track.RaceEngine;
import com.racegame.track.Player;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The popup shown over the race when it ends. */
public class WinnerView {

    private final StackPane root;
    private final Label heading = new Label();
    private final Label winnerName = new Label();
    private final Label details = new Label();
    private final Label time = new Label();

    public WinnerView(Runnable onRestart, Runnable onBackToMenu) {
        heading.getStyleClass().add("winner-heading");
        winnerName.getStyleClass().add("winner-name");
        winnerName.setId("winner-name");
        details.getStyleClass().add("winner-details");
        time.getStyleClass().add("winner-time");
        time.setId("winner-time");

        Button restart = new Button("RESTART");
        restart.setId("restart-button");
        restart.getStyleClass().add("primary-button");
        restart.setOnAction(event -> onRestart.run());

        Button menu = new Button("BACK TO MENU");
        menu.setId("menu-button");
        menu.getStyleClass().add("secondary-button");
        menu.setOnAction(event -> onBackToMenu.run());

        // Players may still be pressing Space or Enter when the race ends, so
        // the buttons do not take keyboard focus and are clicked with the mouse.
        restart.setFocusTraversable(false);
        menu.setFocusTraversable(false);

        HBox buttons = new HBox(18, restart, menu);
        buttons.setAlignment(Pos.CENTER);

        VBox card = new VBox(10, heading, winnerName, details, time, buttons);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("winner-card");
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        // The dark background also blocks clicks on anything behind the popup.
        root = new StackPane(card);
        root.getStyleClass().add("winner-backdrop");
        root.setPrefSize(ScaledPane.DESIGN_WIDTH, ScaledPane.DESIGN_HEIGHT);
        root.setVisible(false);
    }

    public Region getRoot() {
        return root;
    }

    public boolean isShowing() {
        return root.isVisible();
    }

    /** Fills in the result of a finished race and shows the popup. */
    public void show(RaceEngine race) {
        winnerName.getStyleClass().removeAll("player-one-text", "player-two-text");

        if (race.getWinner().isPresent()) {
            Player winner = race.getWinner().get();
            int index = race.getPlayers().indexOf(winner);
            heading.setText("WINNER!");
            winnerName.setText(winner.getName());
            winnerName.getStyleClass().add(Theme.playerStyle(index) + "-text");
            details.setText("Driving the " + winner.getVehicle().getName());
        } else {
            heading.setText("DEAD HEAT!");
            winnerName.setText(race.getPlayers().get(0).getName()
                    + " & " + race.getPlayers().get(1).getName());
            details.setText("Both crossed the line at the same moment");
        }
        time.setText("Total race time  " + DisplayFormat.raceTime(race.getRaceTime()));
        root.setVisible(true);
    }
}
