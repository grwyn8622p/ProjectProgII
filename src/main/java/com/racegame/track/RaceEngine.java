package com.racegame.track;

import com.racegame.vehicle.Position;
import com.racegame.vehicle.DrivingInput;
import com.racegame.vehicle.Vehicle;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Runs one race: countdown, timer, movement, collisions, laps and the winner.
 * It contains no JavaFX code, so a whole race can be run inside a test.
 *
 * A restart is done by creating a new RaceEngine with new players.
 */
public class RaceEngine {

    /** The lap choices offered by the menu. */
    public static final List<Integer> LAP_OPTIONS = List.of(1, 3, 5);
    public static final double COUNTDOWN_SECONDS = 3;
    /** How long "GO!" stays visible after the race starts. */
    public static final double GO_MESSAGE_SECONDS = 1;
    /** Longest single step, so a frozen window cannot make vehicles jump. */
    public static final double MAX_STEP_SECONDS = 0.05;

    /** Absorbs tiny rounding errors when comparing times. */
    private static final double TIME_TOLERANCE = 1e-9;

    private final Track track;
    private final Player firstPlayer;
    private final Player secondPlayer;
    private final List<Player> players;
    private final int totalLaps;
    private final CollisionSystem collisionSystem = new CollisionSystem();
    private final LapRules lapRules = new LapRules();

    private RaceState state = RaceState.COUNTDOWN;
    private double countdownRemaining = COUNTDOWN_SECONDS;
    private double raceTime;
    private Player winner;

    public RaceEngine(Track track, Player firstPlayer, Player secondPlayer, int totalLaps) {
        this.track = Objects.requireNonNull(track, "track");
        this.firstPlayer = Objects.requireNonNull(firstPlayer, "firstPlayer");
        this.secondPlayer = Objects.requireNonNull(secondPlayer, "secondPlayer");
        if (firstPlayer == secondPlayer || firstPlayer.getVehicle() == secondPlayer.getVehicle()) {
            throw new IllegalArgumentException("Each player needs a separate vehicle");
        }
        requireNewPlayer(firstPlayer);
        requireNewPlayer(secondPlayer);
        if (totalLaps < 1) {
            throw new IllegalArgumentException("A race needs at least one lap");
        }
        this.totalLaps = totalLaps;
        this.players = List.of(firstPlayer, secondPlayer);

        firstPlayer.getVehicle().resetAt(track.getStartPosition(0), track.getStartDirection());
        secondPlayer.getVehicle().resetAt(track.getStartPosition(1), track.getStartDirection());
    }

    private static void requireNewPlayer(Player player) {
        if (player.getCompletedLaps() != 0 || player.getNextCheckpointIndex() != 0
                || player.hasFinished()) {
            throw new IllegalArgumentException("A new race needs new players");
        }
    }

    /**
     * Advances the race by one frame.
     *
     * @param firstInput  controls held by Player 1
     * @param secondInput controls held by Player 2
     * @param deltaTime   seconds since the previous frame
     */
    public void update(DrivingInput firstInput, DrivingInput secondInput, double deltaTime) {
        Objects.requireNonNull(firstInput, "firstInput");
        Objects.requireNonNull(secondInput, "secondInput");
        if (!(deltaTime > 0) || state == RaceState.FINISHED) {
            return;
        }
        double step = Math.min(deltaTime, MAX_STEP_SECONDS);

        if (state == RaceState.COUNTDOWN) {
            // Vehicles are not updated here, so nobody can move early.
            countdownRemaining -= step;
            if (countdownRemaining <= TIME_TOLERANCE) {
                countdownRemaining = 0;
                state = RaceState.RACING;
            }
            return;
        }

        raceTime += step;
        // Both players move before a winner is chosen.
        double firstFinish = advancePlayer(firstPlayer, firstInput, step);
        double secondFinish = advancePlayer(secondPlayer, secondInput, step);

        if (firstFinish != LapRules.NOT_FINISHED || secondFinish != LapRules.NOT_FINISHED) {
            finishRace(firstFinish, secondFinish, step);
        }
    }

    private double advancePlayer(Player player, DrivingInput input, double step) {
        Vehicle vehicle = player.getVehicle();
        Position previous = vehicle.getPosition();

        vehicle.update(input, !track.isOnRoad(previous), step);
        collisionSystem.keepInsideWorld(vehicle, track);
        collisionSystem.applyTrackObjects(player, previous, track.getObjects());

        return lapRules.processMovement(
                player, previous, vehicle.getPosition(), track, totalLaps);
    }

    private void finishRace(double firstFraction, double secondFraction, double step) {
        recordFinish(firstPlayer, firstFraction, step);
        recordFinish(secondPlayer, secondFraction, step);

        if (!secondPlayer.hasFinished()) {
            winner = firstPlayer;
        } else if (!firstPlayer.hasFinished()) {
            winner = secondPlayer;
        } else {
            // Both crossed during this frame: the earlier crossing wins.
            double difference = firstPlayer.getFinishTime() - secondPlayer.getFinishTime();
            if (Math.abs(difference) > TIME_TOLERANCE) {
                winner = difference < 0 ? firstPlayer : secondPlayer;
            }
            // Otherwise winner stays null: a dead heat.
        }

        raceTime = winner != null ? winner.getFinishTime() : firstPlayer.getFinishTime();
        state = RaceState.FINISHED;
    }

    private void recordFinish(Player player, double fraction, double step) {
        if (fraction != LapRules.NOT_FINISHED) {
            // raceTime is the end of the frame; step back to the moment of crossing.
            player.markFinished(raceTime - step * (1 - fraction));
        }
    }

    /** "3", "2", "1", then "GO!" for a short time, then an empty string. */
    public String getCountdownText() {
        if (state == RaceState.COUNTDOWN) {
            return String.valueOf((int) Math.ceil(countdownRemaining - TIME_TOLERANCE));
        }
        if (state == RaceState.RACING && raceTime < GO_MESSAGE_SECONDS) {
            return "GO!";
        }
        return "";
    }

    public RaceState getState() {
        return state;
    }

    /** Seconds since GO. It stops changing when the race is finished. */
    public double getRaceTime() {
        return raceTime;
    }

    /** The winner; empty before the finish and in a dead heat. */
    public Optional<Player> getWinner() {
        return Optional.ofNullable(winner);
    }

    public boolean isDeadHeat() {
        return state == RaceState.FINISHED && winner == null;
    }

    public Track getTrack() {
        return track;
    }

    /** Player 1 followed by Player 2. */
    public List<Player> getPlayers() {
        return players;
    }

    public int getTotalLaps() {
        return totalLaps;
    }
}
