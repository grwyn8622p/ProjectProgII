package com.racegame.ui;

import com.racegame.track.RaceEngine;
import com.racegame.track.RaceState;
import com.racegame.vehicle.Position;
import com.racegame.track.Track;
import com.racegame.vehicle.Vehicle;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.transform.Rotate;

/**
 * The race screen. It only reads the RaceEngine and shows it; it never changes
 * the race. Calling refresh() brings the screen up to date.
 */
public class RaceView {

    private static final double COUNTDOWN_AREA_HEIGHT = 250;

    private final RaceEngine race;
    private final Pane root;
    private final Group[] vehicles = new Group[2];
    private final Group[] nameTags = new Group[2];
    /** Turns each vehicle picture around its own center. */
    private final Rotate[] rotations = new Rotate[2];
    private final Group checkpointOverlay;
    private final HudView hud;
    private final Label countdown = new Label();
    private final WinnerView winnerView;

    public RaceView(RaceEngine race, RaceSettings settings,
                    Runnable onRestart, Runnable onBackToMenu) {
        this.race = race;
        Track track = race.getTrack();

        TrackRenderer trackRenderer = new TrackRenderer();
        Group background = trackRenderer.createTrack(track);
        // The background never moves, so JavaFX can keep it as one picture.
        background.setCache(true);

        Group objects = new ObjectRenderer().createObjects(track.getObjects());

        checkpointOverlay = trackRenderer.createCheckpointOverlay(track);
        checkpointOverlay.setId("checkpoint-overlay");
        checkpointOverlay.setVisible(false); // checkpoints are normally invisible

        hud = new HudView(race);

        Group cars = new Group();
        for (int i = 0; i < vehicles.length; i++) {
            vehicles[i] = VehicleRenderer.create(settings.getVehicle(i), Theme.playerColor(i));
            vehicles[i].setId("vehicle-" + i);
            // The pivot (0, 0) is the center of the vehicle picture.
            rotations[i] = new Rotate(0, 0, 0);
            vehicles[i].getTransforms().add(rotations[i]);
            nameTags[i] = nameTag(i);
            cars.getChildren().addAll(vehicles[i], nameTags[i]);
        }

        countdown.setId("countdown");
        countdown.getStyleClass().add("countdown");
        // The top part of the screen, between the two bends, has no road or
        // objects, so "GO!" does not hide anything while players are driving.
        StackPane countdownLayer = new StackPane(countdown);
        countdownLayer.setAlignment(Pos.CENTER);
        countdownLayer.setPrefSize(track.getWidth(), COUNTDOWN_AREA_HEIGHT);
        countdownLayer.setMouseTransparent(true);

        winnerView = new WinnerView(onRestart, onBackToMenu);

        // Later layers are drawn on top. Vehicles are above the HUD, so a car
        // driving across the grass is never hidden.
        root = new Pane(background, objects, checkpointOverlay, hud.getRoot(), cars,
                countdownLayer, winnerView.getRoot());

        refresh();
    }

    /** A small "P1" or "P2" label that follows a vehicle. */
    private Group nameTag(int playerIndex) {
        Rectangle background = new Rectangle(-14, -42, 28, 17);
        background.setArcWidth(8);
        background.setArcHeight(8);
        background.setFill(Theme.playerColor(playerIndex));
        background.setStroke(Color.WHITE);
        Text text = new Text(-8, -29, "P" + (playerIndex + 1));
        text.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        text.setFill(Color.WHITE);
        return new Group(background, text);
    }

    public Region getRoot() {
        return root;
    }

    public void refresh() {
        for (int i = 0; i < vehicles.length; i++) {
            Vehicle vehicle = race.getPlayers().get(i).getVehicle();
            Position position = vehicle.getPosition();
            rotations[i].setAngle(vehicle.getHeading());
            vehicles[i].setTranslateX(position.getX());
            vehicles[i].setTranslateY(position.getY());
            nameTags[i].setTranslateX(position.getX());
            nameTags[i].setTranslateY(position.getY());
        }
        hud.refresh(race);
        countdown.setText(race.getCountdownText());

        if (race.getState() == RaceState.FINISHED && !winnerView.isShowing()) {
            winnerView.show(race);
        }
    }

    public void toggleCheckpoints() {
        checkpointOverlay.setVisible(!checkpointOverlay.isVisible());
    }
}
