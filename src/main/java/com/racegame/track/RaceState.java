package com.racegame.track;

/** The stages of a race, always in this order. */
public enum RaceState {
    /** 3-2-1 is showing and nobody can move. */
    COUNTDOWN,
    /** Players are driving and the timer is running. */
    RACING,
    /** Someone has won and nothing changes any more. */
    FINISHED
}
