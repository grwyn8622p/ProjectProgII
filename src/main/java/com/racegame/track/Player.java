package com.racegame.track;

import com.racegame.vehicle.Vehicle;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * One competitor: a name, the vehicle being driven and this player's own race
 * progress.
 */
public class Player {

    private static final double NOT_FINISHED = -1;

    private final String name;
    private final Vehicle vehicle;
    /** Objects this player's vehicle is touching right now. */
    private final Set<TrackObject> contacts = new HashSet<>();

    private int completedLaps;
    private int nextCheckpointIndex;
    private double finishTime = NOT_FINISHED;

    public Player(String name, Vehicle vehicle) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A player needs a name");
        }
        this.name = name.trim();
        this.vehicle = Objects.requireNonNull(vehicle, "vehicle");
    }

    public String getName() {
        return name;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getCompletedLaps() {
        return completedLaps;
    }

    /** The lap shown on the HUD: starts at 1 and never exceeds the total. */
    public int getCurrentLap(int totalLaps) {
        return Math.min(completedLaps + 1, totalLaps);
    }

    /**
     * Index of the checkpoint this player must cross next. When it equals the
     * number of checkpoints, the finish line is next.
     */
    public int getNextCheckpointIndex() {
        return nextCheckpointIndex;
    }

    /** Records that the next checkpoint in order has been crossed. */
    public void advanceCheckpoint(int checkpointCount) {
        if (nextCheckpointIndex >= checkpointCount) {
            throw new IllegalStateException("All checkpoints are already passed");
        }
        nextCheckpointIndex++;
    }

    /** Counts a lap. This is only allowed after every checkpoint. */
    public void completeLap(int checkpointCount) {
        if (nextCheckpointIndex != checkpointCount) {
            throw new IllegalStateException("A lap needs all checkpoints first");
        }
        completedLaps++;
        nextCheckpointIndex = 0;
    }

    /**
     * Records whether the vehicle is touching an object.
     *
     * @return true only when a new contact begins, so that an effect is not
     *         applied again on every frame of the same contact
     */
    public boolean updateContact(TrackObject object, boolean touching) {
        if (touching) {
            return contacts.add(object); // false if it was already there
        }
        contacts.remove(object);
        return false;
    }

    public boolean hasFinished() {
        return finishTime != NOT_FINISHED;
    }

    /** Race time in seconds at which this player finished. */
    public double getFinishTime() {
        if (!hasFinished()) {
            throw new IllegalStateException(name + " has not finished");
        }
        return finishTime;
    }

    /** Stores the finish time. It can be set only once. */
    public void markFinished(double raceTime) {
        if (hasFinished()) {
            throw new IllegalStateException(name + " has already finished");
        }
        if (!(raceTime >= 0)) {
            throw new IllegalArgumentException("raceTime must not be negative");
        }
        finishTime = raceTime;
    }
}
