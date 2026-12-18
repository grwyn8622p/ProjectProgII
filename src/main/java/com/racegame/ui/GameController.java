package com.racegame.ui;

import com.racegame.track.RaceEngine;
import com.racegame.track.RaceState;
import com.racegame.track.Player;
import com.racegame.track.Track;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Moves the game between its screens, creates each new race and connects the
 * keyboard, the game loop, the engine and the view.
 */
public class GameController {

    private final Stage stage;
    private final InputHandler input = new InputHandler();
    private RaceSettings settings = RaceSettings.defaults();
    /** The loop of the current race, or null when no race is running. */
    private GameLoop loop;

    public GameController(Stage stage) {
        this.stage = stage;
    }

    public void start() {
        stage.setTitle("Top-Down Racing Game");
        // A key released while another window is active is never reported,
        // so forget all keys when this window loses focus.
        stage.focusedProperty().addListener((property, wasFocused, isFocused) -> {
            if (!isFocused) {
                input.clear();
            }
        });
        stage.setOnHidden(event -> stopLoop());
        showMenu();
        stage.show();
    }

    /** Scene 1: vehicle selection. The last choices stay selected. */
    private void showMenu() {
        stopLoop();
        MenuView menu = new MenuView(settings, this::startRace);
        stage.setScene(createScene(menu.getRoot()));
    }

    /**
     * Scene 2: a completely new race. Restart uses this too, so no progress,
     * speed or timer can carry over from the previous race.
     */
    private void startRace(RaceSettings chosen) {
        stopLoop();
        input.clear();
        settings = chosen;

        Track track = Track.createDefaultCircuit();
        Player first = new Player("Player 1", chosen.getVehicle(0).create());
        Player second = new Player("Player 2", chosen.getVehicle(1).create());
        RaceEngine race = new RaceEngine(track, first, second, chosen.getLaps());

        RaceView view = new RaceView(race, chosen, () -> startRace(settings), this::showMenu);
        Scene scene = createScene(view.getRoot());
        addRaceKeys(scene, view);
        stage.setScene(scene);

        loop = new GameLoop(deltaTime -> runFrame(race, view, deltaTime));
        loop.start();
    }

    /** One frame: read the keys, update the race, then redraw. */
    private void runFrame(RaceEngine race, RaceView view, double deltaTime) {
        race.update(input.read(KeyBindings.PLAYER_ONE),
                input.read(KeyBindings.PLAYER_TWO), deltaTime);
        view.refresh();
        if (race.getState() == RaceState.FINISHED) {
            stopLoop();
        }
    }

    private void stopLoop() {
        if (loop != null) {
            loop.stop();
            loop = null;
        }
    }

    private void addRaceKeys(Scene scene, RaceView view) {
        // Event filters see keys first, so arrow keys cannot be taken by a
        // button or another control.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.F3) {
                view.toggleCheckpoints();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                showMenu();
            } else {
                input.press(event.getCode());
            }
            event.consume();
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> {
            input.release(event.getCode());
            event.consume();
        });
    }

    /** Wraps a screen so it scales with the window, and adds the stylesheet. */
    private Scene createScene(Region content) {
        Scene current = stage.getScene();
        double width;
        double height;
        if (current != null) {
            // Keep the window the size the user chose.
            width = current.getWidth();
            height = current.getHeight();
        } else {
            // Fit the first window on small or magnified screens.
            Rectangle2D screen = Screen.getPrimary().getVisualBounds();
            double scale = Math.min(1, Math.min(
                    screen.getWidth() * 0.95 / ScaledPane.DESIGN_WIDTH,
                    screen.getHeight() * 0.9 / ScaledPane.DESIGN_HEIGHT));
            width = ScaledPane.DESIGN_WIDTH * scale;
            height = ScaledPane.DESIGN_HEIGHT * scale;
        }
        Scene scene = new Scene(new ScaledPane(content), width, height);
        scene.getStylesheets().add(
                getClass().getResource("/styles/game.css").toExternalForm());
        return scene;
    }
}
