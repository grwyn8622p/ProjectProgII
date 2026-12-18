package com.racegame.ui;

import java.util.Locale;

/** Turns game numbers into the text shown on screen. */
public final class DisplayFormat {

    /** Converts world units per second into the "km/h" shown to players. */
    private static final double KMH_PER_UNIT = 0.8;

    private DisplayFormat() {
    }

    public static int toKmh(double speed) {
        return (int) Math.round(speed * KMH_PER_UNIT);
    }

    /** Minutes, seconds and hundredths, for example 01:05.30. */
    public static String raceTime(double seconds) {
        // Work in whole hundredths so that 59.999 never shows as "60.00" seconds.
        long hundredths = (long) Math.floor(seconds * 100 + 1e-6);
        return String.format(Locale.ROOT, "%02d:%02d.%02d",
                hundredths / 6000, (hundredths / 100) % 60, hundredths % 100);
    }
}
