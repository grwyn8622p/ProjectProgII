package com.racegame.vehicle;

import java.util.Objects;

/**
 * A point in the game world. The origin is the top-left corner and y grows
 * downwards, which matches screen coordinates.
 *
 * Objects of this class are immutable: movement creates a new Position.
 */
public final class Position {

    private final double x;
    private final double y;

    public Position(double x, double y) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Coordinates must be finite numbers");
        }
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double distanceTo(Position other) {
        return Math.hypot(other.x - x, other.y - y);
    }

    /**
     * Shortest distance from this point to the straight line piece from start
     * to end. It is used for the road shape and for collisions along the path a
     * vehicle travelled during one frame.
     */
    public double distanceToSegment(Position start, Position end) {
        double segmentX = end.x - start.x;
        double segmentY = end.y - start.y;
        double lengthSquared = segmentX * segmentX + segmentY * segmentY;
        if (lengthSquared == 0) {
            return distanceTo(start);
        }

        // How far along the segment the closest point is: 0 = start, 1 = end.
        double along = ((x - start.x) * segmentX + (y - start.y) * segmentY) / lengthSquared;
        along = Math.max(0, Math.min(1, along));

        return Math.hypot(x - (start.x + along * segmentX), y - (start.y + along * segmentY));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Position)) {
            return false;
        }
        Position position = (Position) other;
        return Double.compare(x, position.x) == 0 && Double.compare(y, position.y) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Position(" + x + ", " + y + ")";
    }
}
