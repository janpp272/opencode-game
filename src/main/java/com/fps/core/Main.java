package com.fps.core;

import com.fps.enemy.EnemyState;
import com.fps.hud.HudState;
import com.fps.inventory.InventoryState;
import com.fps.player.PlayerControlState;
import com.fps.player.PlayerHealthState;
import com.fps.player.PlayerInputState;
import com.fps.weapon.WeaponState;
import com.fps.map.MapState;
import com.jme3.app.SimpleApplication;
import com.jme3.bullet.BulletAppState;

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

        // Register AppStates in dependency order (ADR-004, ADR-008, ADR-009):
        // 1. BulletAppState — creates and manages the PhysicsSpace.
        //    Must be first so the physics space exists before any
        //    AppState attempts to add physics controls to it.
        // 2. MapState — sets up the game map (ground plane, perimeter walls,
        //    lighting, sky color).
        // 3. PlayerInputState — declares all named input mappings.
        // 4. PlayerControlState — processes input and drives camera/movement.
        // 5. InventoryState — manages hotbar inventory and slot-switching input.
        // 6. WeaponState — manages active weapon lifecycle, firing, and reload.
        // 7. EnemyState — spawns enemy with patrol and animation controls.
        // 8. PlayerHealthState — player health, distance-based damage, death freeze.
        // 9. HudState — displays crosshair, ammo counter, hotbar, reload indicator.
        // 10. DebugState — F5 toggle for debug visualizations (stats, FPS, physics wireframes).
        BulletAppState bulletAppState = new BulletAppState();
        bulletAppState.setDebugEnabled(PHYSICS_DEBUG);
        stateManager.attach(bulletAppState);
        stateManager.attach(new MapState());
        stateManager.attach(new PlayerInputState());
        stateManager.attach(new PlayerControlState());
        stateManager.attach(new InventoryState());
        stateManager.attach(new WeaponState());
        stateManager.attach(new EnemyState());
        stateManager.attach(new PlayerHealthState());
        stateManager.attach(new HudState());
        stateManager.attach(new DebugState());

        // 11. GameManager — central state coordinator (ADR-011).
        //     Registered after all gameplay AppStates, before menu AppStates.
        //     Initializes into PLAYING state so existing gameplay works unchanged.
        stateManager.attach(new GameManager());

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
