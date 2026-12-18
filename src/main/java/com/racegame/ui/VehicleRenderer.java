package com.racegame.ui;

import com.racegame.vehicle.VehicleType;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;

/**
 * Builds top-down vehicle pictures from JavaFX shapes. Every picture is
 * centered on (0, 0) and faces right.
 */
public final class VehicleRenderer {

    private static final Color TYRE = Color.web("#14161b");
    private static final Color GLASS = Color.web("#bfe6ff");
    private static final Color HEADLIGHT = Color.web("#fff3a8");

    private VehicleRenderer() {
    }

    public static Group create(VehicleType type, Color paint) {
        switch (type) {
            case SPORTS_CAR:
                return sportsCar(paint);
            case TRUCK:
                return truck(paint);
            case BIKE:
                return bike(paint);
            default:
                throw new IllegalArgumentException("No picture for " + type);
        }
    }

    private static Group sportsCar(Color paint) {
        return new Group(
                shadow(21, 13),
                box(-14, -13, 9, 5, 2, TYRE), box(-14, 8, 9, 5, 2, TYRE),
                box(7, -13, 9, 5, 2, TYRE), box(7, 8, 9, 5, 2, TYRE),
                box(-19, -10, 39, 20, 14, paint),
                box(-19, -3, 39, 6, 0, Color.WHITE),       // racing stripe
                box(-9, -7, 17, 14, 8, Color.web("#232838")), // cabin
                box(3, -6, 5, 12, 3, GLASS),
                box(-21, -11, 5, 22, 2, paint.darker()),   // rear wing
                box(17, -8, 3, 4, 1, HEADLIGHT), box(17, 4, 3, 4, 1, HEADLIGHT));
    }

    private static Group truck(Color paint) {
        return new Group(
                shadow(25, 16),
                box(-19, -16, 10, 6, 2, TYRE), box(-19, 10, 10, 6, 2, TYRE),
                box(-7, -16, 10, 6, 2, TYRE), box(-7, 10, 10, 6, 2, TYRE),
                box(12, -16, 10, 6, 2, TYRE), box(12, 10, 10, 6, 2, TYRE),
                box(-24, -13, 31, 26, 3, Color.web("#d9dde6")), // cargo box
                box(-19, -13, 3, 26, 0, Color.web("#aeb5c4")),
                box(-9, -13, 3, 26, 0, Color.web("#aeb5c4")),
                box(-24, -3, 31, 6, 0, paint),
                box(8, -12, 16, 24, 7, paint),             // driver's cab
                box(16, -9, 5, 18, 2, GLASS),
                box(22, -10, 3, 4, 1, HEADLIGHT), box(22, 6, 3, 4, 1, HEADLIGHT));
    }

    private static Group bike(Color paint) {
        return new Group(
                shadow(19, 7),
                outlinedTyre(-19), outlinedTyre(8),
                box(-12, -4, 23, 8, 7, paint),               // frame and tank
                box(6, -10, 3, 20, 2, Color.web("#e4e8f2")), // handlebars
                ellipse(-4, 0, 6, 7, paint.darker()),        // rider's body
                circle(1, 0, 4.5, Color.WHITE),              // helmet
                box(2, -2, 3, 4, 2, TYRE),
                box(17, -2, 3, 4, 1, HEADLIGHT));
    }

    /** A bike tyre with a light edge, so it shows up on dark backgrounds. */
    private static Rectangle outlinedTyre(double x) {
        Rectangle tyre = box(x, -3.5, 12, 7, 6, TYRE);
        tyre.setStroke(Color.web("#9aa3b8"));
        tyre.setStrokeWidth(1.2);
        return tyre;
    }

    private static Node shadow(double radiusX, double radiusY) {
        return ellipse(2, 3, radiusX, radiusY, Color.color(0, 0, 0, 0.28));
    }

    private static Ellipse ellipse(double x, double y, double radiusX, double radiusY,
                                   Color fill) {
        Ellipse ellipse = new Ellipse(x, y, radiusX, radiusY);
        ellipse.setFill(fill);
        return ellipse;
    }

    private static Rectangle box(double x, double y, double width, double height,
                                 double arc, Color fill) {
        Rectangle rectangle = new Rectangle(x, y, width, height);
        rectangle.setArcWidth(arc);
        rectangle.setArcHeight(arc);
        rectangle.setFill(fill);
        return rectangle;
    }

    private static Circle circle(double x, double y, double radius, Color fill) {
        Circle circle = new Circle(x, y, radius);
        circle.setFill(fill);
        return circle;
    }
}
