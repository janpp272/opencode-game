package com.fps.core;

import com.fps.player.PlayerControlState;
import com.fps.player.PlayerInputState;
import com.fps.shooting.ShootingState;
import com.fps.world.WorldState;
import com.jme3.app.SimpleApplication;

import java.io.IOException;
import java.io.InputStream;
import java.util.logging.LogManager;
import java.util.logging.Logger;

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

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    @Override
    public void simpleInitApp() {
        LOG.info("Initializing FPS game application");

        // Disable FlyByCamera — it's a debug camera that will conflict
        // with the custom FPS camera controller added in EPIC-002.
        flyCam.setEnabled(false);

        // Register AppStates in order:
        // 1. WorldState — sets up the visible 3D world (ground, lighting,
        //    sky, placeholder objects) before any player states.
        // 2. PlayerInputState — declares all named input mappings.
        // 3. PlayerControlState — processes input and drives camera/movement.
        // 4. ShootingState — handles shooting input and muzzle flash effect.
        stateManager.attach(new WorldState());
        stateManager.attach(new PlayerInputState());
        stateManager.attach(new PlayerControlState());
        stateManager.attach(new ShootingState());

        LOG.info("FPS game initialization complete");
    }

    /**
     * Configures java.util.logging from the bundled logging.properties resource.
     * Falls back to JVM defaults if the resource is missing.
     */
    private static void configureLogging() {
        try (InputStream config = Main.class.getResourceAsStream("/logging.properties")) {
            if (config != null) {
                LogManager.getLogManager().readConfiguration(config);
            } else {
                System.err.println("logging.properties not found on classpath; using JVM defaults");
            }
        } catch (IOException e) {
            System.err.println("Failed to load logging configuration: " + e.getMessage());
        }
    }

    /**
     * Application entry point. Configures logging, creates, and starts the
     * jME application with default settings (windowed 3D viewport, ESC to quit).
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        configureLogging();
        LOG.info("Starting FPS game (version 0.1.0-SNAPSHOT)");

        Main app = new Main();
        app.start();
    }
}
