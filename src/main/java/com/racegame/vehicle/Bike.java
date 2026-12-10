package com.racegame.vehicle;

/** Very agile, but an obstacle takes away most of its speed. */
public class Bike extends Vehicle {

    private static final double SPEED_KEPT_AFTER_OBSTACLE = 0.30;

    public Bike() {
        super("Bike", 260, 140, 200, 11);
    }

    @Override
    public void onCollision() {
        multiplySpeed(SPEED_KEPT_AFTER_OBSTACLE);
    }

    @Override
    public String getSpecialEffect() {
        return "Light frame: an obstacle costs most of its speed";
    }
}
