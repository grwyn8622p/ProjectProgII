package com.racegame.track;

/**
 * Tells the drawing code what a track object should look like. The game logic
 * never reads it: effects are chosen only by overriding applyEffect.
 */
public enum ObjectAppearance {
    OBSTACLE,
    BOOST_PAD,
    OIL_SLICK
}
