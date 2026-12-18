package com.racegame.ui;

import javafx.scene.input.KeyCode;

/** The four keys that belong to one player. */
public final class KeyBindings {

    public static final KeyBindings PLAYER_ONE =
            new KeyBindings(KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D);
    public static final KeyBindings PLAYER_TWO =
            new KeyBindings(KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT);

    private final KeyCode accelerate;
    private final KeyCode brake;
    private final KeyCode left;
    private final KeyCode right;

    private KeyBindings(KeyCode accelerate, KeyCode brake, KeyCode left, KeyCode right) {
        this.accelerate = accelerate;
        this.brake = brake;
        this.left = left;
        this.right = right;
    }

    public KeyCode getAccelerate() {
        return accelerate;
    }

    public KeyCode getBrake() {
        return brake;
    }

    public KeyCode getLeft() {
        return left;
    }

    public KeyCode getRight() {
        return right;
    }
}
