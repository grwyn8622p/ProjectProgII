package com.racegame.ui;

import com.racegame.track.TrackObject;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

import java.util.List;

/** Draws the track objects. Each picture roughly fills the object's hit circle. */
public class ObjectRenderer {

    public Group createObjects(List<TrackObject> objects) {
        Group layer = new Group();
        int obstacleCount = 0;
        for (TrackObject object : objects) {
            Group picture;
            // Chooses only a picture; effects are handled by polymorphism.
            switch (object.getAppearance()) {
                case OBSTACLE:
                    picture = obstacle(object.getRadius(), obstacleCount++);
                    break;
                case BOOST_PAD:
                    picture = boostPad(object.getRadius());
                    break;
                case OIL_SLICK:
                    picture = oilSlick(object.getRadius());
                    break;
                default:
                    throw new IllegalStateException("No picture for " + object.getAppearance());
            }
            picture.setTranslateX(object.getPosition().getX());
            picture.setTranslateY(object.getPosition().getY());
            layer.getChildren().add(picture);
        }
        return layer;
    }

    /** Takes turns between a barrel, a cone and a rock for variety. */
    private Group obstacle(double radius, int number) {
        switch (number % 3) {
            case 0:
                return barrel(radius);
            case 1:
                return cone(radius);
            default:
                return rock(radius);
        }
    }

    private Group barrel(double radius) {
        Circle body = new Circle(radius, Color.web("#e8642c"));
        body.setStroke(Color.web("#6e2a0c"));
        body.setStrokeWidth(2);
        Circle ring = new Circle(radius * 0.62, Color.TRANSPARENT);
        ring.setStroke(Color.WHITE);
        ring.setStrokeWidth(3);
        return new Group(shadow(radius), body, ring,
                new Circle(radius * 0.2, Color.web("#6e2a0c")));
    }

    private Group cone(double radius) {
        Rectangle base = new Rectangle(-radius * 0.82, -radius * 0.82,
                radius * 1.64, radius * 1.64);
        base.setArcWidth(5);
        base.setArcHeight(5);
        base.setFill(Color.web("#ff8c1a"));
        base.setStroke(Color.web("#8a4200"));
        return new Group(shadow(radius), base,
                new Circle(radius * 0.6, Color.WHITE),
                new Circle(radius * 0.4, Color.web("#ff8c1a")),
                new Circle(radius * 0.15, Color.WHITE));
    }

    private Group rock(double radius) {
        Polygon stone = new Polygon(
                -radius, -2, -radius * 0.5, -radius * 0.85, radius * 0.4, -radius * 0.9,
                radius, -radius * 0.15, radius * 0.65, radius * 0.75,
                -radius * 0.3, radius * 0.95, -radius * 0.9, radius * 0.45);
        stone.setFill(Color.web("#a5a29a"));
        stone.setStroke(Color.web("#4d4a44"));
        stone.setStrokeWidth(2);
        Polygon highlight = new Polygon(
                -radius * 0.5, -radius * 0.4, 0, -radius * 0.65, radius * 0.2, -radius * 0.15);
        highlight.setFill(Color.web("#c9c6bd"));
        return new Group(shadow(radius), stone, highlight);
    }

    /** A glowing pad with a lightning bolt. */
    private Group boostPad(double radius) {
        Circle glow = new Circle(radius, Color.web("#00e5ff", 0.28));
        glow.setStroke(Color.web("#00e5ff"));
        glow.setStrokeWidth(2.5);
        Circle core = new Circle(radius * 0.72, Color.web("#073b52", 0.9));
        Polygon bolt = new Polygon(3, -14, -9, 3, -1, 3, -4, 14, 9, -4, 1, -4);
        bolt.setFill(Color.web("#ffe14d"));
        return new Group(glow, core, bolt);
    }

    /** A flat, uneven dark puddle with rainbow-like streaks and splashes. */
    private Group oilSlick(double radius) {
        Color oil = Color.web("#0b0b12", 0.94);
        Group blots = new Group(
                ellipse(0, 0, radius, radius * 0.62, oil),
                ellipse(-radius * 0.45, radius * 0.3, radius * 0.6, radius * 0.45, oil),
                ellipse(radius * 0.4, -radius * 0.3, radius * 0.55, radius * 0.42, oil),
                // Small splashes around the puddle
                new Circle(radius * 0.95, radius * 0.55, radius * 0.16, oil),
                new Circle(-radius * 0.85, -radius * 0.55, radius * 0.13, oil),
                new Circle(-radius * 0.15, -radius * 0.82, radius * 0.1, oil));
        return new Group(blots,
                ellipse(-radius * 0.25, -radius * 0.12, radius * 0.45, radius * 0.1,
                        Color.web("#6ee7d8", 0.7)),
                ellipse(radius * 0.1, radius * 0.14, radius * 0.4, radius * 0.08,
                        Color.web("#c084fc", 0.75)),
                ellipse(-radius * 0.35, radius * 0.35, radius * 0.22, radius * 0.06,
                        Color.web("#ffd166", 0.6)));
    }

    private Ellipse ellipse(double x, double y, double radiusX, double radiusY, Color color) {
        Ellipse ellipse = new Ellipse(x, y, radiusX, radiusY);
        ellipse.setFill(color);
        return ellipse;
    }

    private Circle shadow(double radius) {
        Circle shadow = new Circle(radius, Color.color(0, 0, 0, 0.3));
        shadow.setTranslateX(3);
        shadow.setTranslateY(3);
        return shadow;
    }
}
