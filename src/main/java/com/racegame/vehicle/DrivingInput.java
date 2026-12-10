package com.racegame.vehicle;

/**
 * What a player is asking the vehicle to do during one frame. It says nothing
 * about keys, so the game logic does not depend on the keyboard.
 *
 * All 16 combinations are created once and reused, so the game loop does not
 * create a new object on every frame.
 */
public final class DrivingInput {

    private static final DrivingInput[] ALL = new DrivingInput[16];

    static {
        for (int bits = 0; bits < ALL.length; bits++) {
            ALL[bits] = new DrivingInput(
                    (bits & 1) != 0, (bits & 2) != 0, (bits & 4) != 0, (bits & 8) != 0);
        }
    }

    /** No controls held. */
    public static final DrivingInput NONE = ALL[0];

    private final boolean accelerating;
    private final boolean braking;
    private final boolean steeringLeft;
    private final boolean steeringRight;

    private DrivingInput(boolean accelerating, boolean braking,
                         boolean steeringLeft, boolean steeringRight) {
        this.accelerating = accelerating;
        this.braking = braking;
        this.steeringLeft = steeringLeft;
        this.steeringRight = steeringRight;
    }

    public static DrivingInput of(boolean accelerate, boolean brake,
                                  boolean left, boolean right) {
        int bits = (accelerate ? 1 : 0) | (brake ? 2 : 0)
                | (left ? 4 : 0) | (right ? 8 : 0);
        return ALL[bits];
    }

    public boolean isAccelerating() {
        return accelerating;
    }

    public boolean isBraking() {
        return braking;
    }

    /** -1 for left, 1 for right, 0 for straight (including both keys held). */
    public int getSteering() {
        return (steeringRight ? 1 : 0) - (steeringLeft ? 1 : 0);
    }

    @Override
    public String toString() {
        return "DrivingInput(accelerate=" + accelerating + ", brake=" + braking
                + ", steering=" + getSteering() + ")";
    }
}
