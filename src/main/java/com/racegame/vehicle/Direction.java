package com.racegame.vehicle;

/**
 * The four screen directions. They describe which way the start grid faces and
 * which way each checkpoint must be driven. dx and dy are unit steps in screen
 * coordinates (y grows down).
 */
public enum Direction {
    RIGHT(1, 0, 0),
    DOWN(0, 1, 90),
    LEFT(-1, 0, 180),
    UP(0, -1, 270);

    private final int dx;
    private final int dy;
    private final double angle;

    Direction(int dx, int dy, double angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    /** The matching heading in degrees: 0 is right, increasing clockwise. */
    public double getAngle() {
        return angle;
    }
}
