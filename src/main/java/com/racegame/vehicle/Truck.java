package com.racegame.vehicle;

/** Slow and heavy, but obstacles barely slow it down. */
public class Truck extends Vehicle {

    private static final double SPEED_KEPT_AFTER_OBSTACLE = 0.85;

    public Truck() {
        super("Truck", 220, 100, 110, 20);
    }

    @Override
    public void onCollision() {
        multiplySpeed(SPEED_KEPT_AFTER_OBSTACLE);
    }

    @Override
    public String getSpecialEffect() {
        return "Heavy body: obstacles slow it down very little";
    }
}
