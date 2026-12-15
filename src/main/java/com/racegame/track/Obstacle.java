package com.racegame.track;

import com.racegame.vehicle.Position;
import com.racegame.vehicle.Vehicle;

/**
 * A barrel, cone or rock. It stays on the track after being hit, so both
 * players face the same obstacles for the whole race.
 */
public class Obstacle extends TrackObject {

    public static final double DEFAULT_RADIUS = 12;

    public Obstacle(Position position) {
        super(position, DEFAULT_RADIUS);
    }

    @Override
    public ObjectAppearance getAppearance() {
        return ObjectAppearance.OBSTACLE;
    }

    @Override
    public void applyEffect(Vehicle vehicle) {
        // The vehicle decides how badly it is hurt.
        vehicle.onCollision();
    }
}
