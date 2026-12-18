package com.racegame.ui;

import com.racegame.vehicle.VehicleType;

import java.util.Objects;

/**
 * The choices made in the menu. It cannot be changed after it is created, so a
 * restart is certain to use the same choices.
 */
public final class RaceSettings {

    private final VehicleType firstVehicle;
    private final VehicleType secondVehicle;
    private final int laps;

    public RaceSettings(VehicleType firstVehicle, VehicleType secondVehicle, int laps) {
        this.firstVehicle = Objects.requireNonNull(firstVehicle, "firstVehicle");
        this.secondVehicle = Objects.requireNonNull(secondVehicle, "secondVehicle");
        if (laps < 1) {
            throw new IllegalArgumentException("A race needs at least one lap");
        }
        this.laps = laps;
    }

    /** What the menu shows the first time. */
    public static RaceSettings defaults() {
        return new RaceSettings(VehicleType.SPORTS_CAR, VehicleType.BIKE, 3);
    }

    /** @param playerIndex 0 for Player 1, 1 for Player 2 */
    public VehicleType getVehicle(int playerIndex) {
        if (playerIndex != 0 && playerIndex != 1) {
            throw new IllegalArgumentException("playerIndex must be 0 or 1");
        }
        return playerIndex == 0 ? firstVehicle : secondVehicle;
    }

    public int getLaps() {
        return laps;
    }
}
