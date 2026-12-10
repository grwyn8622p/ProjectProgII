package com.racegame.vehicle;


import java.util.Objects;

/**
 * Base class of every vehicle. It owns the physics shared by all vehicles.
 * Subclasses choose the statistics and decide how to react to an obstacle.
 *
 * Speeds are in world units per second and times are in seconds. The speed is
 * positive when driving forward and negative when reversing. The heading is in
 * degrees: 0 faces right and the angle increases clockwise on screen.
 */
public abstract class Vehicle {

    /** Slowing rate while braking. */
    public static final double BRAKE_DECELERATION = 420;
    /** Slowing rate when no pedal is held. */
    public static final double COAST_DECELERATION = 160;
    /** Slowing rate while faster than the grass speed limit. */
    public static final double GRASS_DECELERATION = 500;
    /** Slowing rate while faster than the normal limit, e.g. after a boost. */
    public static final double OVERSPEED_DECELERATION = 300;
    /** Gentle slowing while sliding on oil. */
    public static final double SLIDE_DECELERATION = 40;
    /** Fraction of maximum speed that can be reached on grass. */
    public static final double GRASS_SPEED_FACTOR = 0.4;
    /** The speed limit is multiplied by this while boosted. */
    public static final double BOOST_SPEED_FACTOR = 1.4;
    /** Immediate speed gain from a boost, as a fraction of maximum speed. */
    public static final double BOOST_KICK_FACTOR = 0.25;
    /** Top reversing speed, as a fraction of maximum speed. */
    public static final double REVERSE_SPEED_FACTOR = 0.35;
    /** Reversing gains speed more slowly than driving forward. */
    public static final double REVERSE_ACCELERATION_FACTOR = 0.6;
    /** Below this speed the vehicle turns more slowly; at 0 it cannot turn. */
    public static final double FULL_STEERING_SPEED = 90;
    /** Highest speed while touching the edge of the world. */
    public static final double BOUNDARY_SPEED_LIMIT = 50;

    private final String name;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;
    private final double collisionRadius;

    private double currentSpeed;
    private double heading;
    private Position position = new Position(0, 0);

    private double boostTimeRemaining;
    private double slipTimeRemaining;
    private double controlLossTimeRemaining;
    private double controlLossHandlingFactor = 1;

    /** @param handling turn rate in degrees per second */
    protected Vehicle(String name, double maxSpeed, double acceleration,
                      double handling, double collisionRadius) {
        this.name = Objects.requireNonNull(name, "name");
        this.maxSpeed = requirePositive(maxSpeed, "maxSpeed");
        this.acceleration = requirePositive(acceleration, "acceleration");
        this.handling = requirePositive(handling, "handling");
        this.collisionRadius = requirePositive(collisionRadius, "collisionRadius");
    }

    private static double requirePositive(double value, String field) {
        if (!(value > 0) || !Double.isFinite(value)) {
            throw new IllegalArgumentException(field + " must be a positive number");
        }
        return value;
    }

    /** How this vehicle type reacts to hitting an obstacle. */
    public abstract void onCollision();

    /** A short description of the special behaviour, shown in the menu. */
    public abstract String getSpecialEffect();

    /**
     * Advances the vehicle by one time step.
     *
     * @param input     what the player is asking for
     * @param onGrass   true if the vehicle is currently off the road
     * @param deltaTime length of the step in seconds
     */
    public void update(DrivingInput input, boolean onGrass, double deltaTime) {
        Objects.requireNonNull(input, "input");
        if (!(deltaTime > 0)) {
            return;
        }
        boolean slipping = isSlipping();
        updateEffects(deltaTime);

        double forwardLimit = onGrass ? maxSpeed * GRASS_SPEED_FACTOR : getEffectiveMaxSpeed();
        double reverseLimit = maxSpeed * Math.min(REVERSE_SPEED_FACTOR,
                onGrass ? GRASS_SPEED_FACTOR : REVERSE_SPEED_FACTOR);

        if (slipping) {
            // On oil the player has no control: no pedals and no steering.
            slowTowardZero(SLIDE_DECELERATION, deltaTime);
        } else {
            applyPedals(input, forwardLimit, reverseLimit, deltaTime);
            steer(input.getSteering(), deltaTime);
        }
        enforceSpeedLimits(forwardLimit, reverseLimit, onGrass, deltaTime);
        move(deltaTime);
    }

    private void applyPedals(DrivingInput input, double forwardLimit,
                             double reverseLimit, double deltaTime) {
        if (input.isBraking()) {
            if (currentSpeed > 0) {
                slowTowardZero(BRAKE_DECELERATION, deltaTime);
            } else if (!input.isAccelerating() && -currentSpeed < reverseLimit) {
                // Already stopped, so the brake key now reverses.
                double gain = acceleration * REVERSE_ACCELERATION_FACTOR * deltaTime;
                currentSpeed = Math.max(-reverseLimit, currentSpeed - gain);
            } else if (input.isAccelerating()) {
                slowTowardZero(BRAKE_DECELERATION, deltaTime);
            }
        } else if (input.isAccelerating()) {
            if (currentSpeed < 0) {
                slowTowardZero(BRAKE_DECELERATION, deltaTime); // stop reversing first
            } else if (currentSpeed < forwardLimit) {
                currentSpeed = Math.min(forwardLimit, currentSpeed + acceleration * deltaTime);
            }
        } else {
            slowTowardZero(COAST_DECELERATION, deltaTime);
        }
    }

    /** Turns the vehicle. Handling decides how fast the heading can change. */
    private void steer(int steering, double deltaTime) {
        if (steering == 0 || currentSpeed == 0) {
            return;
        }
        double grip = Math.min(1, Math.abs(currentSpeed) / FULL_STEERING_SPEED);
        // When reversing, the same wheel position turns the other way.
        double travel = Math.signum(currentSpeed);
        heading = normalizeAngle(
                heading + steering * travel * getEffectiveHandling() * grip * deltaTime);
    }

    private void enforceSpeedLimits(double forwardLimit, double reverseLimit,
                                    boolean onGrass, double deltaTime) {
        double limit = currentSpeed >= 0 ? forwardLimit : reverseLimit;
        if (Math.abs(currentSpeed) > limit) {
            // Slow down smoothly (grass, or a boost that has ended).
            double rate = onGrass ? GRASS_DECELERATION : OVERSPEED_DECELERATION;
            double slower = Math.max(limit, Math.abs(currentSpeed) - rate * deltaTime);
            currentSpeed = Math.copySign(slower, currentSpeed);
        }
    }

    /** The vehicle always moves along its heading. */
    private void move(double deltaTime) {
        double radians = Math.toRadians(heading);
        position = new Position(
                position.getX() + Math.cos(radians) * currentSpeed * deltaTime,
                position.getY() + Math.sin(radians) * currentSpeed * deltaTime);
    }

    private void slowTowardZero(double rate, double deltaTime) {
        double slower = Math.max(0, Math.abs(currentSpeed) - rate * deltaTime);
        currentSpeed = slower == 0 ? 0 : Math.copySign(slower, currentSpeed);
    }

    private void updateEffects(double deltaTime) {
        boostTimeRemaining = Math.max(0, boostTimeRemaining - deltaTime);
        slipTimeRemaining = Math.max(0, slipTimeRemaining - deltaTime);
        controlLossTimeRemaining = Math.max(0, controlLossTimeRemaining - deltaTime);
    }

    private static double normalizeAngle(double degrees) {
        double angle = degrees % 360;
        return angle < 0 ? angle + 360 : angle;
    }

    /**
     * Starts a temporary boost. Boosting again restarts the timer; boosts never
     * add up to more than one boost.
     */
    public void applyBoost(double duration) {
        requirePositive(duration, "duration");
        boostTimeRemaining = duration;
        if (currentSpeed >= 0) { // a reversing vehicle gets no forward push
            setCurrentSpeed(currentSpeed + maxSpeed * BOOST_KICK_FACTOR);
        }
    }

    /** Removes steering and pedal control for a short time (oil). */
    public void slip(double duration) {
        requirePositive(duration, "duration");
        slipTimeRemaining = duration;
    }

    /** Called while the vehicle is pushing against the edge of the world. */
    public void hitBoundary() {
        if (Math.abs(currentSpeed) > BOUNDARY_SPEED_LIMIT) {
            currentSpeed = Math.copySign(BOUNDARY_SPEED_LIMIT, currentSpeed);
        }
    }

    /** For subclasses: keeps only a fraction of the speed. */
    protected void multiplySpeed(double factor) {
        if (factor < 0 || factor > 1) {
            throw new IllegalArgumentException("factor must be between 0 and 1");
        }
        currentSpeed *= factor;
    }

    /** For subclasses: temporarily weakens handling. */
    protected void loseControl(double duration, double handlingFactor) {
        requirePositive(duration, "duration");
        if (handlingFactor < 0 || handlingFactor > 1) {
            throw new IllegalArgumentException("handlingFactor must be between 0 and 1");
        }
        controlLossTimeRemaining = duration;
        controlLossHandlingFactor = handlingFactor;
    }

    /** Controlled setter: keeps the speed within what the vehicle can do. */
    public void setCurrentSpeed(double speed) {
        if (!Double.isFinite(speed)) {
            throw new IllegalArgumentException("speed must be a finite number");
        }
        currentSpeed = Math.max(-maxSpeed * REVERSE_SPEED_FACTOR,
                Math.min(speed, maxSpeed * BOOST_SPEED_FACTOR));
    }

    public void setPosition(Position newPosition) {
        position = Objects.requireNonNull(newPosition, "position");
    }

    /** Puts the vehicle at a start position, standing still and without effects. */
    public void resetAt(Position start, Direction facing) {
        setPosition(start);
        heading = Objects.requireNonNull(facing, "facing").getAngle();
        currentSpeed = 0;
        boostTimeRemaining = 0;
        slipTimeRemaining = 0;
        controlLossTimeRemaining = 0;
    }

    public String getName() {
        return name;
    }

    /** Positive when driving forward, negative when reversing. */
    public double getCurrentSpeed() {
        return currentSpeed;
    }

    public double getHeading() {
        return heading;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    /** The forward speed limit on the road right now, including any boost. */
    public double getEffectiveMaxSpeed() {
        return isBoosted() ? maxSpeed * BOOST_SPEED_FACTOR : maxSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    /** Turn rate in degrees per second. */
    public double getHandling() {
        return handling;
    }

    /** Turn rate right now; it is lower after losing control. */
    public double getEffectiveHandling() {
        return hasLostControl() ? handling * controlLossHandlingFactor : handling;
    }

    public double getCollisionRadius() {
        return collisionRadius;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isBoosted() {
        return boostTimeRemaining > 0;
    }

    public boolean isSlipping() {
        return slipTimeRemaining > 0;
    }

    public boolean hasLostControl() {
        return controlLossTimeRemaining > 0;
    }
}
