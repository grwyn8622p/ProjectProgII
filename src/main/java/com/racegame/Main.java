package com.racegame;

import com.racegame.ui.GameController;
import javafx.application.Application;
import javafx.stage.Stage;

/** Starts the game. Run it with "mvn clean javafx:run". */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        new GameController(stage).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
