package com.racegame.vehicle;

import java.util.function.Supplier;

/**
 * The choices offered in the menu. Each choice knows how to create a new
 * vehicle, so the menu needs no if/switch statements. Statistics are read from
 * the vehicle itself, so each number is written in only one place.
 */
public enum VehicleType {
    SPORTS_CAR(SportsCar::new),
    TRUCK(Truck::new),
    BIKE(Bike::new);

    private final Supplier<Vehicle> factory;

    VehicleType(Supplier<Vehicle> factory) {
        this.factory = factory;
    }

    /** Returns a new object each time, so two players never share a vehicle. */
    public Vehicle create() {
        return factory.get();
    }

    public String getDisplayName() {
        return create().getName();
    }

    /** Lets a JavaFX ComboBox show a readable name. */
    @Override
    public String toString() {
        return getDisplayName();
    }
}
