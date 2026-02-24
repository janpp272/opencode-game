package com.fps.core;

import com.fps.menu.MainMenuState;
import com.fps.menu.PauseMenuState;
import com.fps.menu.SettingsMenuState;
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
 * <p>The default jME ESC-to-quit mapping is deleted at startup so that
 * PauseMenuState (EPIC-015) can bind ESC for pause/resume. The InputManager
 * remains initialized and accessible for use by AppStates.
 *
 * <p>The game boots into MAIN_MENU state (ADR-011). Gameplay AppStates are NOT
 * attached at startup — they are attached dynamically by GameManager when the
 * player clicks "Start" in the main menu.
 */
public class Main extends SimpleApplication {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    /**
     * Enable/disable Bullet physics debug visualization.
     * When {@code true}, collision shape wireframes are rendered.
     * Set to {@code false} for release builds.
     */
    public static final boolean PHYSICS_DEBUG = false;

    @Override
    public void simpleInitApp() {
        LOG.info("Initializing FPS game application");

        // Delete the default jME ESC mapping so PauseMenuState can bind
        // ESC for pause/resume (EPIC-015, ADR-011).
        inputManager.deleteMapping(SimpleApplication.INPUT_MAPPING_EXIT);

        // Disable FlyByCamera — it's a debug camera that will conflict
        // with the custom FPS camera controller added in EPIC-002.
        flyCam.setEnabled(false);

        // Hide debug displays by default — DebugState toggles them via F5.
        setDisplayStatView(false);
        setDisplayFps(false);

        // Register AppStates for MAIN_MENU boot sequence (ADR-011):
        // 1. GameManager — central state coordinator. Boots into MAIN_MENU.
        //    Gameplay AppStates are NOT attached at startup; GameManager.startGame()
        //    attaches them dynamically when the player clicks "Start".
        stateManager.attach(new GameManager());

        // 2. SettingsMenuState — settings menu (sensitivity, volume controls).
        //    Always attached; starts disabled. Enabled when MainMenuState "Settings"
        //    is clicked. Registered after GameManager so it can access GameSettings.
        stateManager.attach(new SettingsMenuState());

        // 3. PauseMenuState — ESC-driven pause menu (Resume, Quit to Menu, Quit to Desktop).
        //    Always attached; UI only appears when PAUSED. Registered after GameManager
        //    so it can access GameManager for state transitions.
        stateManager.attach(new PauseMenuState());

        // 4. MainMenuState — main menu UI (Start, Settings, Quit buttons).
        //    Registered after GameManager and SettingsMenuState so it can access both.
        stateManager.attach(new MainMenuState());

        LOG.info("FPS game initialization complete — booting into MAIN_MENU");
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
     * jME application with default settings (windowed 3D viewport).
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
