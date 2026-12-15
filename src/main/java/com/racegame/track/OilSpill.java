package com.racegame.track;

import com.racegame.vehicle.Position;
import com.racegame.vehicle.Vehicle;

/**
 * A patch of oil. A vehicle that drives over it cannot be controlled for a short
 * time and keeps sliding in the direction it was facing.
 */
public class OilSpill extends TrackObject {

    public static final double DEFAULT_RADIUS = 20;
    public static final double SLIP_SECONDS = 1.0;

    public OilSpill(Position position) {
        super(position, DEFAULT_RADIUS);
    }

    @Override
    public ObjectAppearance getAppearance() {
        return ObjectAppearance.OIL_SLICK;
    }

    @Override
    public void applyEffect(Vehicle vehicle) {
        vehicle.slip(SLIP_SECONDS);
    }
}
