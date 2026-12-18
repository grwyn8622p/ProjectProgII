package com.racegame.ui;

import com.racegame.track.RaceEngine;
import com.racegame.track.Player;
import com.racegame.vehicle.Vehicle;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The heads-up display: one panel per player with the race timer between them.
 * It sits on the grass inside the circuit, so it does not cover the road.
 *
 * Text is rebuilt only when the shown value changes, to avoid creating new
 * strings on every frame.
 */
public class HudView {

    private static final double X = 200;
    private static final double Y = 394;
    private static final double WIDTH = 880;
    private static final double HEIGHT = 150;

    private final HBox root;
    private final PlayerPanel[] panels = new PlayerPanel[2];
    private final Label timer = new Label();
    private long shownHundredths = -1;

    public HudView(RaceEngine race) {
        for (int i = 0; i < panels.length; i++) {
            panels[i] = new PlayerPanel(race.getPlayers().get(i), i, race.getTotalLaps());
        }

        Label timerTitle = new Label("RACE TIME");
        timerTitle.getStyleClass().add("hud-caption");
        timer.getStyleClass().add("hud-timer");
        timer.setId("race-timer");
        Label help = new Label("F3  checkpoints\nESC  menu");
        help.getStyleClass().add("hud-help");

        VBox clock = new VBox(2, timerTitle, timer, help);
        clock.setAlignment(Pos.CENTER);
        clock.getStyleClass().add("hud-panel");
        clock.setPrefSize(240, HEIGHT);

        root = new HBox(20, panels[0].box, clock, panels[1].box);
        root.relocate(X, Y);
        root.setPrefSize(WIDTH, HEIGHT);
    }

    public Region getRoot() {
        return root;
    }

    public void refresh(RaceEngine race) {
        long hundredths = (long) (race.getRaceTime() * 100);
        if (hundredths != shownHundredths) {
            shownHundredths = hundredths;
            timer.setText(DisplayFormat.raceTime(race.getRaceTime()));
        }
        for (PlayerPanel panel : panels) {
            panel.refresh();
        }
    }

    /** One player's name, vehicle, lap, speed and current effect. */
    private static final class PlayerPanel {

        private final Player player;
        private final int totalLaps;
        private final VBox box;
        private final Label lap = new Label();
        private final Label speed = new Label();
        private final Label status = new Label();
        private final ProgressBar speedBar = new ProgressBar(0);

        private int shownLap = -1;
        private int shownSpeed = Integer.MIN_VALUE;

        PlayerPanel(Player player, int index, int totalLaps) {
            this.player = player;
            this.totalLaps = totalLaps;

            Label name = new Label(player.getName().toUpperCase());
            name.getStyleClass().add("hud-name");
            Label vehicle = new Label(player.getVehicle().getName());
            vehicle.getStyleClass().add("hud-caption");
            lap.getStyleClass().add("hud-lap");
            lap.setId("lap-" + index);
            speed.getStyleClass().add("hud-speed");
            speed.setId("speed-" + index);
            status.getStyleClass().add("hud-status");
            speedBar.getStyleClass().add("speed-bar");
            speedBar.setMaxWidth(Double.MAX_VALUE);

            box = new VBox(3, name, vehicle, lap, speed, speedBar, status);
            box.getStyleClass().addAll("hud-panel", Theme.playerStyle(index));
            box.setPrefSize(300, HEIGHT);
        }

        void refresh() {
            Vehicle vehicle = player.getVehicle();

            int currentLap = player.getCurrentLap(totalLaps);
            if (currentLap != shownLap) {
                shownLap = currentLap;
                lap.setText("Lap " + currentLap + "/" + totalLaps);
            }

            // Negative means reversing.
            int kmh = DisplayFormat.toKmh(vehicle.getCurrentSpeed());
            if (kmh != shownSpeed) {
                shownSpeed = kmh;
                speed.setText(Math.abs(kmh) + " km/h" + (kmh < 0 ? "  (reverse)" : ""));
            }
            // A full bar means the highest boosted speed of this vehicle.
            speedBar.setProgress(Math.abs(vehicle.getCurrentSpeed())
                    / (vehicle.getMaxSpeed() * Vehicle.BOOST_SPEED_FACTOR));

            // setText does nothing visible if the text is unchanged.
            if (vehicle.isSlipping()) {
                status.setText("SLIPPING ON OIL!");
            } else if (vehicle.hasLostControl()) {
                status.setText("LOSING CONTROL!");
            } else if (vehicle.isBoosted()) {
                status.setText("BOOST!");
            } else {
                status.setText("");
            }
        }
    }
}
