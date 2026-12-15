package com.racegame.track;

import com.racegame.vehicle.Position;

/**
 * An unchangeable rectangle in the game world. It is our own class so that the
 * game logic does not depend on JavaFX.
 */
public final class Area {

    private final double centerX;
    private final double centerY;
    private final double width;
    private final double height;

    public Area(Position center, double width, double height) {
        if (!(width > 0) || !(height > 0)) {
            throw new IllegalArgumentException("An area needs a positive size");
        }
        this.centerX = center.getX();
        this.centerY = center.getY();
        this.width = width;
        this.height = height;
    }

    public boolean contains(Position point) {
        return Math.abs(point.getX() - centerX) <= width / 2
                && Math.abs(point.getY() - centerY) <= height / 2;
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    /** Left edge, useful for drawing. */
    public double getMinX() {
        return centerX - width / 2;
    }

    /** Top edge, useful for drawing. */
    public double getMinY() {
        return centerY - height / 2;
    }
}
