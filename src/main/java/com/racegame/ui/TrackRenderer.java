package com.racegame.ui;

import com.racegame.vehicle.Position;
import com.racegame.track.Area;
import com.racegame.track.Checkpoint;
import com.racegame.track.Track;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.List;

/**
 * Draws the parts of the circuit that never move. It draws from the same data
 * the game logic uses, so the picture matches the physics.
 */
public class TrackRenderer {

    private static final double CURB_WIDTH = 6;
    private static final double CHECKER_SIZE = 11;

    private static final Color GRASS = Color.web("#2f7d3c");
    private static final Color GRASS_STRIPE = Color.web("#338742");
    private static final Color ASPHALT = Color.web("#434853");

    /** Grass, scenery, road, start boxes and the finish line. */
    public Group createTrack(Track track) {
        return new Group(
                grass(track),
                scenery(track),
                road(track),
                startBoxes(track),
                finishLine(track));
    }

    private Group grass(Track track) {
        Group grass = new Group(new Rectangle(track.getWidth(), track.getHeight(), GRASS));
        // Stripes like a freshly cut lawn.
        for (double x = 0; x < track.getWidth(); x += 80) {
            grass.getChildren().add(filledBox(x, 0, 40, track.getHeight(), GRASS_STRIPE));
        }
        return grass;
    }

    private static Rectangle filledBox(double x, double y, double width, double height,
                                       Color color) {
        Rectangle box = new Rectangle(x, y, width, height);
        box.setFill(color);
        return box;
    }

    /** Trees for decoration only. Any tree that would touch the road is left out. */
    private Group scenery(Track track) {
        double[][] trees = {
                {215, 190}, {265, 235}, {225, 300}, {330, 190}, {405, 215}, {395, 310},
                {320, 285}, {870, 200}, {945, 235}, {1050, 195}, {1060, 290}, {875, 300},
                {965, 315}, {30, 30}, {1250, 30}, {1250, 690}, {30, 690}, {640, 30},
                {590, 45}, {695, 42}, {1245, 345}, {35, 340}};
        Group scenery = new Group();
        for (double[] tree : trees) {
            if (isClearOfRoad(track, tree[0], tree[1], 22)) {
                scenery.getChildren().add(tree(tree[0], tree[1]));
            }
        }
        return scenery;
    }

    private boolean isClearOfRoad(Track track, double x, double y, double radius) {
        for (int angle = 0; angle < 360; angle += 30) {
            double radians = Math.toRadians(angle);
            if (track.isOnRoad(new Position(
                    x + radius * Math.cos(radians), y + radius * Math.sin(radians)))) {
                return false;
            }
        }
        return true;
    }

    private Group tree(double x, double y) {
        return new Group(
                new Circle(x + 4, y + 5, 18, Color.color(0, 0, 0, 0.22)),
                new Circle(x, y, 18, Color.web("#1d5c2a")),
                new Circle(x - 4, y - 4, 11, Color.web("#27733a")),
                new Circle(x - 6, y - 6, 5, Color.web("#35904a")));
    }

    private Group road(Track track) {
        double width = track.getRoadWidth();

        // The curbs are drawn inside the road width, so the visible edge of the
        // road is exactly where the grass physics begins.
        Path edge = centerPath(track, width, Color.web("#f2f2f2"));
        Path redCurbs = centerPath(track, width, Color.web("#d93a3a"));
        redCurbs.getStrokeDashArray().addAll(18.0, 18.0);
        redCurbs.setStrokeLineCap(StrokeLineCap.BUTT);

        Path asphalt = centerPath(track, width - 2 * CURB_WIDTH, ASPHALT);

        Path centerMarks = centerPath(track, 2.5, Color.color(1, 1, 1, 0.45));
        centerMarks.getStrokeDashArray().addAll(16.0, 20.0);
        centerMarks.setStrokeLineCap(StrokeLineCap.BUTT);

        return new Group(edge, redCurbs, asphalt, centerMarks);
    }

    private Path centerPath(Track track, double strokeWidth, Color color) {
        List<Position> points = track.getCenterLine();
        Path path = new Path();
        path.getElements().add(new MoveTo(points.get(0).getX(), points.get(0).getY()));
        for (Position point : points.subList(1, points.size())) {
            path.getElements().add(new LineTo(point.getX(), point.getY()));
        }
        path.getElements().add(new ClosePath());
        path.setStroke(color);
        path.setStrokeWidth(strokeWidth);
        // Round corners match the distance rule used by Track.isOnRoad.
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        path.setFill(null);
        return path;
    }

    private Group startBoxes(Track track) {
        Group boxes = new Group();
        for (int player = 0; player < 2; player++) {
            Position start = track.getStartPosition(player);
            Rectangle box = new Rectangle(start.getX() - 30, start.getY() - 19, 60, 38);
            box.setFill(null);
            box.setStroke(Theme.playerColor(player));
            box.setStrokeWidth(2);
            boxes.getChildren().add(box);
        }
        return boxes;
    }

    /** A checkered strip across the road at the finish line. */
    private Group finishLine(Track track) {
        Checkpoint finish = track.getFinishLine();
        Area area = finish.getArea();
        boolean drivingHorizontally = finish.getForward().getDx() != 0;
        int squares = (int) (track.getRoadWidth() / CHECKER_SIZE);

        Group checkers = new Group();
        for (int across = 0; across < squares; across++) {
            for (int along = 0; along < 2; along++) {
                double acrossOffset = -track.getRoadWidth() / 2 + across * CHECKER_SIZE;
                double alongOffset = (along - 1) * CHECKER_SIZE;
                double x = area.getCenterX() + (drivingHorizontally ? alongOffset : acrossOffset);
                double y = area.getCenterY() + (drivingHorizontally ? acrossOffset : alongOffset);
                Color color = (across + along) % 2 == 0 ? Color.WHITE : Color.BLACK;
                checkers.getChildren().add(
                        filledBox(x, y, CHECKER_SIZE, CHECKER_SIZE, color));
            }
        }
        return checkers;
    }

    /** Debug view showing the invisible checkpoint rectangles and their order. */
    public Group createCheckpointOverlay(Track track) {
        Group overlay = new Group();
        List<Checkpoint> checkpoints = track.getCheckpoints();
        for (int i = 0; i < checkpoints.size(); i++) {
            addMarker(overlay, checkpoints.get(i).getArea(), "CP" + (i + 1), Color.YELLOW);
        }
        addMarker(overlay, track.getFinishLine().getArea(), "FINISH", Color.CYAN);
        return overlay;
    }

    private void addMarker(Group overlay, Area area, String name, Color color) {
        Rectangle zone = new Rectangle(
                area.getMinX(), area.getMinY(), area.getWidth(), area.getHeight());
        zone.setFill(color.deriveColor(0, 1, 1, 0.25));
        zone.setStroke(color);

        Text label = new Text(area.getCenterX() - 12, area.getCenterY() + 5, name);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        label.setFill(Color.WHITE);
        label.setStroke(Color.BLACK);
        label.setStrokeWidth(0.4);
        overlay.getChildren().addAll(zone, label);
    }
}
