package com.racegame.ui;

import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

/**
 * Shows a screen designed at 1280 x 720 at any window size. The content is
 * scaled evenly and centered, so the picture is never stretched or cut off and
 * the game can keep using the same coordinates.
 */
public class ScaledPane extends Pane {

    public static final double DESIGN_WIDTH = 1280;
    public static final double DESIGN_HEIGHT = 720;

    private final Region content;

    public ScaledPane(Region content) {
        this.content = content;
        content.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        content.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        content.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        content.setClip(new Rectangle(DESIGN_WIDTH, DESIGN_HEIGHT));
        getChildren().add(content);
        getStyleClass().add("letterbox");
    }

    @Override
    protected void layoutChildren() {
        double scale = Math.min(getWidth() / DESIGN_WIDTH, getHeight() / DESIGN_HEIGHT);
        content.resizeRelocate((getWidth() - DESIGN_WIDTH) / 2,
                (getHeight() - DESIGN_HEIGHT) / 2, DESIGN_WIDTH, DESIGN_HEIGHT);
        // JavaFX scales around the center of the content.
        content.setScaleX(scale);
        content.setScaleY(scale);
    }
}
