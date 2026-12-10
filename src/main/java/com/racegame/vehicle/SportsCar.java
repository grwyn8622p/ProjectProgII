package com.racegame.vehicle;

/** Fast with quick acceleration, but hard to control after a crash. */
public class SportsCar extends Vehicle {

    private static final double SPEED_KEPT_AFTER_OBSTACLE = 0.45;
    private static final double CONTROL_LOSS_SECONDS = 0.8;
    private static final double CONTROL_LOSS_HANDLING = 0.35;

    public SportsCar() {
        super("Sports Car", 300, 180, 150, 16);
    }

    @Override
    public void onCollision() {
        multiplySpeed(SPEED_KEPT_AFTER_OBSTACLE);
        loseControl(CONTROL_LOSS_SECONDS, CONTROL_LOSS_HANDLING);
    }

    @Override
    public String getSpecialEffect() {
        return "Loses control for a moment after hitting an obstacle";
    }
}
