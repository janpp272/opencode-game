package com.fps.player;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;

import java.util.logging.Logger;

/**
 * Declares all named input mappings for the player subsystem.
 *
 * <p>This AppState registers WASD key mappings for movement and mouse axis
 * mappings for camera look. It does not process input itself — that is the
 * responsibility of {@link PlayerControlState}, which registers as a listener
 * for these mappings.
 *
 * <p>Mapping names and tuning constants are exposed as {@code public static final}
 * fields so that other states (notably PlayerControlState) can reference them
 * without duplicating string literals or magic numbers.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-002-03: WASD movement controls</li>
 *   <li>REQ-002-04: Mouse look controls</li>
 * </ul>
 */
public class PlayerInputState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(PlayerInputState.class.getName());

    // ------------------------------------------------------------------ //
    //  Input mapping name constants
    // ------------------------------------------------------------------ //

    /** Mapping name for forward movement (W key). */
    public static final String MAPPING_MOVE_FORWARD = "MoveForward";

    /** Mapping name for backward movement (S key). */
    public static final String MAPPING_MOVE_BACKWARD = "MoveBackward";

    /** Mapping name for strafe-left movement (A key). */
    public static final String MAPPING_MOVE_LEFT = "MoveLeft";

    /** Mapping name for strafe-right movement (D key). */
    public static final String MAPPING_MOVE_RIGHT = "MoveRight";

    /** Mapping name for looking left (mouse X axis, negative). */
    public static final String MAPPING_LOOK_LEFT = "LookLeft";

    /** Mapping name for looking right (mouse X axis, positive). */
    public static final String MAPPING_LOOK_RIGHT = "LookRight";

    /** Mapping name for looking up (mouse Y axis, positive). */
    public static final String MAPPING_LOOK_UP = "LookUp";

    /** Mapping name for looking down (mouse Y axis, negative). */
    public static final String MAPPING_LOOK_DOWN = "LookDown";

    /** Mapping name for jump (spacebar). */
    public static final String MAPPING_JUMP = "Jump";

    /** Mapping name for sprint (L-Shift). */
    public static final String MAPPING_SPRINT = "Sprint";

    /** Mapping name for sneak (L-Ctrl). */
    public static final String MAPPING_SNEAK = "Sneak";

    // ------------------------------------------------------------------ //
    //  Tuning constants
    // ------------------------------------------------------------------ //

    /** Mouse sensitivity multiplier for camera rotation. */
    public static final float MOUSE_SENSITIVITY = 1.0f;

    /** All mapping names, gathered for convenient listener registration. */
    public static final String[] ALL_MAPPINGS = {
            MAPPING_MOVE_FORWARD,
            MAPPING_MOVE_BACKWARD,
            MAPPING_MOVE_LEFT,
            MAPPING_MOVE_RIGHT,
            MAPPING_LOOK_LEFT,
            MAPPING_LOOK_RIGHT,
            MAPPING_LOOK_UP,
            MAPPING_LOOK_DOWN,
            MAPPING_JUMP,
            MAPPING_SPRINT,
            MAPPING_SNEAK
    };

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing PlayerInputState — registering input mappings");

        InputManager inputManager = app.getInputManager();

        // -- Movement keys (WASD) --------------------------------------
        inputManager.addMapping(MAPPING_MOVE_FORWARD,  new KeyTrigger(KeyInput.KEY_W));
        inputManager.addMapping(MAPPING_MOVE_BACKWARD, new KeyTrigger(KeyInput.KEY_S));
        inputManager.addMapping(MAPPING_MOVE_LEFT,     new KeyTrigger(KeyInput.KEY_A));
        inputManager.addMapping(MAPPING_MOVE_RIGHT,    new KeyTrigger(KeyInput.KEY_D));

        // -- Jump key (Spacebar) ----------------------------------------
        inputManager.addMapping(MAPPING_JUMP, new KeyTrigger(KeyInput.KEY_SPACE));

        // -- Sprint key (Left Shift) ------------------------------------
        inputManager.addMapping(MAPPING_SPRINT, new KeyTrigger(KeyInput.KEY_LSHIFT));

        // -- Sneak key (Left Control) -----------------------------------
        inputManager.addMapping(MAPPING_SNEAK, new KeyTrigger(KeyInput.KEY_LCONTROL));

        // -- Mouse look axes -------------------------------------------
        // MouseAxisTrigger(axis, negative): negative=true means movement
        // in the negative direction of the axis.
        inputManager.addMapping(MAPPING_LOOK_LEFT,
                new MouseAxisTrigger(MouseInput.AXIS_X, true));
        inputManager.addMapping(MAPPING_LOOK_RIGHT,
                new MouseAxisTrigger(MouseInput.AXIS_X, false));
        inputManager.addMapping(MAPPING_LOOK_UP,
                new MouseAxisTrigger(MouseInput.AXIS_Y, false));
        inputManager.addMapping(MAPPING_LOOK_DOWN,
                new MouseAxisTrigger(MouseInput.AXIS_Y, true));

        LOG.info("PlayerInputState initialization complete");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up PlayerInputState — removing input mappings");

        InputManager inputManager = app.getInputManager();
        for (String mapping : ALL_MAPPINGS) {
            if (inputManager.hasMapping(mapping)) {
                inputManager.deleteMapping(mapping);
            }
        }

        LOG.info("PlayerInputState cleanup complete");
    }

    @Override
    protected void onEnable() {
        // No action needed.
    }

    @Override
    protected void onDisable() {
        // No action needed.
    }
}
