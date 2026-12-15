package com.racegame.track;

import com.racegame.vehicle.Position;
import com.racegame.vehicle.Vehicle;

import java.util.Objects;

/**
 * Anything on the road that affects a vehicle that touches it. Objects are
 * circles and never change, so both players can share them.
 *
 * To add a new kind of object, extend this class and override applyEffect.
 * The collision code does not need to change.
 */
public abstract class TrackObject {

    private final Position position;
    private final double radius;

    protected TrackObject(Position position, double radius) {
        this.position = Objects.requireNonNull(position, "position");
        if (!(radius > 0)) {
            throw new IllegalArgumentException("radius must be positive");
        }
        this.radius = radius;
    }

    /** What happens to a vehicle when it first touches this object. */
    public abstract void applyEffect(Vehicle vehicle);

    /** How this object should be drawn. */
    public abstract ObjectAppearance getAppearance();

    /**
     * True if a round vehicle touched this object anywhere along its movement
     * from one position to the next.
     */
    public boolean isTouching(Position from, Position to, double vehicleRadius) {
        return position.distanceToSegment(from, to) <= radius + vehicleRadius;
    }

    public Position getPosition() {
        return position;
    }

    public double getRadius() {
        return radius;
    }
}
