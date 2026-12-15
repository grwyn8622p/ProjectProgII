package com.racegame.track;

import com.racegame.vehicle.Position;
import com.racegame.vehicle.Vehicle;

/** A speed pad that gives a temporary speed increase. */
public class Boost extends TrackObject {

    public static final double DEFAULT_RADIUS = 22;
    public static final double DURATION_SECONDS = 2.0;

    public Boost(Position position) {
        super(position, DEFAULT_RADIUS);
    }

    @Override
    public ObjectAppearance getAppearance() {
        return ObjectAppearance.BOOST_PAD;
    }

    @Override
    public void applyEffect(Vehicle vehicle) {
        vehicle.applyBoost(DURATION_SECONDS);
    }
}
