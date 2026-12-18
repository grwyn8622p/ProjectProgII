package com.racegame.ui;

import com.racegame.vehicle.DrivingInput;
import javafx.scene.input.KeyCode;

import java.util.EnumSet;
import java.util.Set;

/**
 * Keeps the set of keys that are held down right now. The game loop reads it on
 * every frame, so both players can hold several keys at the same time.
 */
public class InputHandler {

    private final Set<KeyCode> heldKeys = EnumSet.noneOf(KeyCode.class);

    public void press(KeyCode key) {
        heldKeys.add(key); // a set ignores the repeats sent while a key is held
    }

    public void release(KeyCode key) {
        heldKeys.remove(key);
    }

    /** Forgets all keys, for when the window can no longer see key releases. */
    public void clear() {
        heldKeys.clear();
    }

    /** Translates one player's held keys into driving controls. */
    public DrivingInput read(KeyBindings bindings) {
        return DrivingInput.of(
                heldKeys.contains(bindings.getAccelerate()),
                heldKeys.contains(bindings.getBrake()),
                heldKeys.contains(bindings.getLeft()),
                heldKeys.contains(bindings.getRight()));
    }
}
