package com.fps.core;

import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.bullet.BulletAppState;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;

import java.util.logging.Logger;

/**
 * Debug visualization toggle AppState.
 *
 * <p>Provides an F5 key toggle for all debug visualizations:
 * <ul>
 *   <li>jME stats panel ({@code setDisplayStatView})</li>
 *   <li>FPS counter ({@code setDisplayFps})</li>
 *   <li>Bullet physics debug wireframes ({@code BulletAppState.setDebugEnabled})</li>
 * </ul>
 *
 * <p>All debug visualizations default to OFF on startup. Pressing F5
 * toggles them all on/off simultaneously.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-010-01: DebugState AppState in com.fps.core</li>
 *   <li>REQ-010-02: F5 toggle for stats display and FPS counter</li>
 *   <li>REQ-010-03: F5 toggle for physics wireframes</li>
 *   <li>REQ-010-04: Default OFF on startup</li>
 *   <li>REQ-010-05: Input mapping ownership (register/cleanup)</li>
 * </ul>
 */
public class DebugState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(DebugState.class.getName());

    /** Input mapping name for the debug toggle key (F5). */
    public static final String MAPPING_TOGGLE_DEBUG = "ToggleDebug";

    /** Whether debug visualizations are currently visible. Defaults to OFF. */
    private boolean debugVisible = false;

    private SimpleApplication app;
    private BulletAppState bulletAppState;

    private final ActionListener actionListener = (name, isPressed, tpf) -> {
        if (MAPPING_TOGGLE_DEBUG.equals(name) && isPressed) {
            debugVisible = !debugVisible;
            app.setDisplayStatView(debugVisible);
            app.setDisplayFps(debugVisible);
            bulletAppState.setDebugEnabled(debugVisible);
            LOG.info("Debug visualization toggled: " + debugVisible);
        }
    };

    @Override
    protected void initialize(Application app) {
        this.app = (SimpleApplication) app;
        this.bulletAppState = getState(BulletAppState.class);

        InputManager inputManager = app.getInputManager();
        inputManager.addMapping(MAPPING_TOGGLE_DEBUG, new KeyTrigger(KeyInput.KEY_F5));
        inputManager.addListener(actionListener, MAPPING_TOGGLE_DEBUG);

        LOG.info("DebugState initialized — F5 toggles debug visualizations");
    }

    @Override
    protected void cleanup(Application app) {
        InputManager inputManager = app.getInputManager();
        inputManager.deleteMapping(MAPPING_TOGGLE_DEBUG);
        inputManager.removeListener(actionListener);

        LOG.info("DebugState cleaned up");
    }

    @Override
    protected void onEnable() {
        // No-op: toggle is always active when state is attached.
    }

    @Override
    protected void onDisable() {
        // No-op: toggle is always active when state is attached.
    }
}
