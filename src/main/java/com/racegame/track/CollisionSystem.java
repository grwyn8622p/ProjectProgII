package com.racegame.track;

import com.racegame.vehicle.Position;
import com.racegame.vehicle.Vehicle;

import java.util.List;

/** Handles the edges of the world and contact with track objects. */
public class CollisionSystem {

    /**
     * Stops the vehicle from leaving the screen. If it tries to, it is placed
     * back at the edge and its speed is limited, so it can still steer away.
     */
    public void keepInsideWorld(Vehicle vehicle, Track track) {
        Position position = vehicle.getPosition();
        double radius = vehicle.getCollisionRadius();

        double x = clamp(position.getX(), radius, track.getWidth() - radius);
        double y = clamp(position.getY(), radius, track.getHeight() - radius);

        if (x != position.getX() || y != position.getY()) {
            vehicle.setPosition(new Position(x, y));
            vehicle.hitBoundary();
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Applies the effect of every object the player has just run into.
     *
     * Polymorphism: this method never asks what kind of object it has. Java
     * runs the applyEffect method that belongs to the real object.
     *
     * @param previousPosition where the vehicle was before this frame's movement
     */
    public void applyTrackObjects(Player player, Position previousPosition,
                                  List<TrackObject> objects) {
        Vehicle vehicle = player.getVehicle();
        // An indexed loop avoids creating an iterator on every frame.
        for (int i = 0; i < objects.size(); i++) {
            TrackObject object = objects.get(i);
            boolean touching = object.isTouching(
                    previousPosition, vehicle.getPosition(), vehicle.getCollisionRadius());
            if (player.updateContact(object, touching)) {
                object.applyEffect(vehicle);
            }
        }
    }
}
