package com.racegame.track;

import com.racegame.vehicle.Position;
import com.racegame.vehicle.Direction;

import java.util.Objects;

/**
 * An invisible rectangle across the road that must be driven through in one
 * direction. The finish line is also a Checkpoint.
 *
 * A pass is counted when the vehicle crosses the middle line of the rectangle
 * in the forward direction.
 */
public class Checkpoint {

    /** Returned by crossingFraction when there was no valid crossing. */
    public static final double NOT_CROSSED = -1;

    private final Area area;
    private final Direction forward;

    public Checkpoint(Area area, Direction forward) {
        this.area = Objects.requireNonNull(area, "area");
        this.forward = Objects.requireNonNull(forward, "forward");
    }

    /**
     * Creates a checkpoint lying across the road.
     *
     * @param length    size across the road
     * @param thickness size along the road
     */
    public static Checkpoint acrossRoad(Position center, Direction forward,
                                        double length, double thickness) {
        boolean drivingHorizontally = forward.getDx() != 0;
        Area area = drivingHorizontally
                ? new Area(center, thickness, length)
                : new Area(center, length, thickness);
        return new Checkpoint(area, forward);
    }

    /**
     * Checks the movement made during one frame. Testing the whole path means
     * that a fast vehicle cannot jump over the checkpoint.
     *
     * @return how far through the movement the crossing happened (above 0, up
     *         to 1), or NOT_CROSSED
     */
    public double crossingFraction(Position from, Position to) {
        // Distance past the middle line, measured in the forward direction.
        double before = progress(from);
        double after = progress(to);

        // Must start behind the line and end on or past it. Driving backwards
        // or staying on one side does not count.
        if (!(before < 0 && after >= 0)) {
            return NOT_CROSSED;
        }

        double fraction = -before / (after - before);
        Position crossingPoint = new Position(
                from.getX() + (to.getX() - from.getX()) * fraction,
                from.getY() + (to.getY() - from.getY()) * fraction);

        return area.contains(crossingPoint) ? fraction : NOT_CROSSED;
    }

    private double progress(Position position) {
        return (position.getX() - area.getCenterX()) * forward.getDx()
                + (position.getY() - area.getCenterY()) * forward.getDy();
    }

    public Area getArea() {
        return area;
    }

    public Direction getForward() {
        return forward;
    }
}
