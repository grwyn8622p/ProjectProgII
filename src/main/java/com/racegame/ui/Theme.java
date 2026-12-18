package com.racegame.ui;

import javafx.scene.paint.Color;

/** Colors shared by the screens. Each player keeps one color everywhere. */
public final class Theme {

    private static final Color[] PLAYER_COLORS = {
            Color.web("#ff4d5a"),  // Player 1: red
            Color.web("#35a7ff")   // Player 2: blue
    };

    /** CSS style classes matching the colors above. */
    private static final String[] PLAYER_STYLES = {"player-one", "player-two"};

    private Theme() {
    }

    public static Color playerColor(int playerIndex) {
        return PLAYER_COLORS[playerIndex];
    }

    public static String playerStyle(int playerIndex) {
        return PLAYER_STYLES[playerIndex];
    }
}
