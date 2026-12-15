package com.racegame.track;

import com.racegame.vehicle.Position;

import java.util.List;

/**
 * Decides when checkpoints and laps count.
 *
 * Each player has exactly one target at a time: the next checkpoint, or the
 * finish line after the last checkpoint. Crossing anything else does nothing.
 */
public class LapRules {

    /** Returned while the player has not completed the race. */
    public static final double NOT_FINISHED = -1;

    /**
     * Updates a player's progress for one frame of movement.
     *
     * @return if this movement completed the final lap, how far through the
     *         movement the finish line was crossed (above 0, up to 1);
     *         otherwise NOT_FINISHED
     */
    public double processMovement(Player player, Position from, Position to,
                                  Track track, int totalLaps) {
        if (player.hasFinished()) {
            return NOT_FINISHED;
        }

        List<Checkpoint> checkpoints = track.getCheckpoints();
        int next = player.getNextCheckpointIndex();

        if (next < checkpoints.size()) {
            if (checkpoints.get(next).crossingFraction(from, to) != Checkpoint.NOT_CROSSED) {
                player.advanceCheckpoint(checkpoints.size());
            }
            return NOT_FINISHED;
        }

        double fraction = track.getFinishLine().crossingFraction(from, to);
        if (fraction == Checkpoint.NOT_CROSSED) {
            return NOT_FINISHED;
        }
        player.completeLap(checkpoints.size());
        return player.getCompletedLaps() >= totalLaps ? fraction : NOT_FINISHED;
    }
}
