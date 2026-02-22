package com.fps.core;

import com.jme3.app.SimpleApplication;

/**
 * Main application entry point for the FPS game.
 *
 * <p>Extends jMonkeyEngine's {@link SimpleApplication} to leverage the built-in
 * game loop, window management, and input system. FlyByCamera is explicitly
 * disabled because it conflicts with the custom FPS camera introduced in EPIC-002.
 *
 * <p>Default ESC-to-quit behavior is preserved. The InputManager remains
 * initialized and accessible for use by future AppStates.
 */
public class Main extends SimpleApplication {

    @Override
    public void simpleInitApp() {
        // Disable FlyByCamera — it's a debug camera that will conflict
        // with the custom FPS camera controller added in EPIC-002.
        flyCam.setEnabled(false);
    }

    /**
     * Application entry point. Creates and starts the jME application
     * with default settings (windowed 3D viewport, ESC to quit).
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }
}
