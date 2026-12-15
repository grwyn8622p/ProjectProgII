package com.racegame.track;

import com.racegame.vehicle.Position;
import com.racegame.vehicle.Direction;

import java.util.List;
import java.util.Objects;

/**
 * Everything about the circuit: the road shape, the world size and the start
 * positions. Vehicles know nothing about any particular track.
 */
public class Track {

    public static final int MIN_CHECKPOINTS = 4;
    public static final int MAX_CHECKPOINTS = 6;

    private final double width;
    private final double height;
    private final double roadWidth;
    private final List<Position> centerLine;
    private final List<Position> startPositions;
    private final Direction startDirection;
    private final List<Checkpoint> checkpoints;
    private final Checkpoint finishLine;
    private final List<TrackObject> objects;

    public Track(double width, double height, double roadWidth, List<Position> centerLine,
                 List<Position> startPositions, Direction startDirection,
                 List<Checkpoint> checkpoints, Checkpoint finishLine,
                 List<TrackObject> objects) {
        if (checkpoints.size() < MIN_CHECKPOINTS || checkpoints.size() > MAX_CHECKPOINTS) {
            throw new IllegalArgumentException("A track needs 4 to 6 checkpoints");
        }
        if (!(width > 0) || !(height > 0) || !(roadWidth > 0)) {
            throw new IllegalArgumentException("Track sizes must be positive");
        }
        if (centerLine.size() < 3) {
            throw new IllegalArgumentException("A closed circuit needs at least 3 points");
        }
        if (startPositions.size() != 2) {
            throw new IllegalArgumentException("Exactly two start positions are required");
        }
        this.width = width;
        this.height = height;
        this.roadWidth = roadWidth;
        // List.copyOf makes unchangeable copies, so no one can edit the track later.
        this.centerLine = List.copyOf(centerLine);
        this.startPositions = List.copyOf(startPositions);
        this.startDirection = Objects.requireNonNull(startDirection, "startDirection");
        this.checkpoints = List.copyOf(checkpoints);
        this.finishLine = Objects.requireNonNull(finishLine, "finishLine");
        this.objects = List.copyOf(objects);
    }

    /** The circuit used by the game. The last point connects back to the first. */
    public static Track createDefaultCircuit() {
        List<Position> centerLine = List.of(
                point(200, 620), point(1070, 620), point(1130, 590), point(1170, 530),
                point(1170, 170), point(1130, 120), point(1070, 100), point(820, 100),
                point(770, 130), point(750, 180), point(750, 250), point(710, 300),
                point(660, 310), point(580, 310), point(530, 280), point(520, 230),
                point(520, 180), point(490, 125), point(430, 100), point(210, 100),
                point(150, 125), point(110, 180), point(110, 530), point(140, 590));

        // Side by side on the bottom straight, behind the finish line.
        List<Position> startPositions = List.of(point(350, 595), point(350, 645));

        // In driving order: right side, top right, bottom of the dip, top left, left side.
        List<Checkpoint> checkpoints = List.of(
                gate(1170, 340, Direction.UP),
                gate(940, 100, Direction.LEFT),
                gate(620, 310, Direction.LEFT),
                gate(320, 100, Direction.LEFT),
                gate(110, 360, Direction.DOWN));
        Checkpoint finishLine = gate(420, 620, Direction.RIGHT);

        // Obstacles sit to one side of the road, leaving room to pass.
        List<TrackObject> objects = List.of(
                new Obstacle(point(850, 600)),
                new Obstacle(point(1150, 420)),
                new Obstacle(point(860, 82)),
                new Obstacle(point(640, 332)),
                new Obstacle(point(270, 118)),
                new Obstacle(point(128, 275)),
                new Boost(point(700, 645)),
                new Boost(point(1170, 260)),
                new Boost(point(110, 460)),
                new OilSpill(point(975, 638)),
                new OilSpill(point(1188, 470)),
                new OilSpill(point(375, 86)));

        return new Track(1280, 720, 110, centerLine, startPositions, Direction.RIGHT,
                checkpoints, finishLine, objects);
    }

    private static Position point(double x, double y) {
        return new Position(x, y);
    }

    /** A checkpoint slightly longer than the road is wide, so edge driving counts. */
    private static Checkpoint gate(double x, double y, Direction forward) {
        return Checkpoint.acrossRoad(point(x, y), forward, 130, 40);
    }

    /** The checkpoints in the order they must be passed. */
    public List<Checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public Checkpoint getFinishLine() {
        return finishLine;
    }

    /** All obstacles, boosts and other objects, in one list. */
    public List<TrackObject> getObjects() {
        return objects;
    }

    /** True if the position is on the road; otherwise it is on grass. */
    public boolean isOnRoad(Position position) {
        double halfWidth = roadWidth / 2;
        for (int i = 0; i < centerLine.size(); i++) {
            Position start = centerLine.get(i);
            // The modulo joins the last point to the first, closing the circuit.
            Position end = centerLine.get((i + 1) % centerLine.size());
            if (position.distanceToSegment(start, end) <= halfWidth) {
                return true;
            }
        }
        return false;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getRoadWidth() {
        return roadWidth;
    }

    public List<Position> getCenterLine() {
        return centerLine;
    }

    /** @param playerIndex 0 for Player 1, 1 for Player 2 */
    public Position getStartPosition(int playerIndex) {
        return startPositions.get(playerIndex);
    }

    public Direction getStartDirection() {
        return startDirection;
    }
}
