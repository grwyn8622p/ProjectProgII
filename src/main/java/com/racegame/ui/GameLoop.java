package com.racegame.ui;

import javafx.animation.AnimationTimer;

import java.util.Objects;
import java.util.function.DoubleConsumer;

/**
 * The game loop. JavaFX calls handle() about 60 times a second. The time since
 * the previous frame (delta time) is passed on, so vehicles move at the same
 * speed on slow and fast computers.
 */
public class GameLoop extends AnimationTimer {

    private static final double NANOSECONDS_PER_SECOND = 1_000_000_000.0;
    private static final long NO_PREVIOUS_FRAME = -1;

    private final DoubleConsumer onFrame;
    private long previousTime = NO_PREVIOUS_FRAME;

    /** @param onFrame receives the delta time in seconds on every frame */
    public GameLoop(DoubleConsumer onFrame) {
        this.onFrame = Objects.requireNonNull(onFrame, "onFrame");
    }

    @Override
    public void start() {
        previousTime = NO_PREVIOUS_FRAME;
        super.start();
    }

    @Override
    public void handle(long now) {
        if (previousTime == NO_PREVIOUS_FRAME) {
            previousTime = now; // the first frame has nothing to compare with
            return;
        }
        double deltaTime = (now - previousTime) / NANOSECONDS_PER_SECOND;
        previousTime = now;
        onFrame.accept(deltaTime);
    }
}
