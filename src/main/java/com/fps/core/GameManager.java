package com.fps.core;

import com.fps.enemy.EnemyState;
import com.fps.hud.HudState;
import com.fps.inventory.InventoryState;
import com.fps.map.MapState;
import com.fps.player.PlayerControlState;
import com.fps.player.PlayerHealthState;
import com.fps.player.PlayerInputState;
import com.fps.weapon.WeaponState;
import com.jme3.app.Application;
import com.jme3.app.state.AppState;
import com.jme3.app.state.BaseAppState;
import com.jme3.input.InputManager;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Central game state coordinator — the single authority for state transitions,
 * cursor management, and gameplay AppState batch enable/disable.
 *
 * <p>Owns the current {@link GameState} and provides {@link #requestState(GameState)}
 * for validated transitions. Invalid transitions are silently rejected (no crash).
 *
 * <p>Manages cursor visibility as a function of game state:
 * <ul>
 *   <li>{@link GameState#MAIN_MENU}, {@link GameState#PAUSED}, {@link GameState#DEAD}:
 *       cursor visible</li>
 *   <li>{@link GameState#PLAYING}: cursor hidden</li>
 * </ul>
 *
 * <p>Gameplay AppStates are batch-enabled on {@link GameState#PLAYING} and
 * batch-disabled on {@link GameState#PAUSED} and {@link GameState#DEAD}.
 * {@code BulletAppState} is explicitly excluded from batch operations
 * (ADR-011 Decision 2, Decision 4).
 *
 * <p>Registration order in Main.java: after all gameplay AppStates, before
 * menu AppStates.
 *
 * @see GameState
 * @see GameSettings
 */
public class GameManager extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(GameManager.class.getName());

    /**
     * The list of gameplay AppState classes subject to batch enable/disable.
     * Order matches the dependency registration order in Main.java.
     * BulletAppState is intentionally excluded (ADR-011).
     */
    public static final List<Class<? extends AppState>> GAMEPLAY_STATES = Arrays.asList(
            MapState.class,
            PlayerInputState.class,
            PlayerControlState.class,
            InventoryState.class,
            WeaponState.class,
            EnemyState.class,
            PlayerHealthState.class,
            HudState.class,
            DebugState.class
    );

    /**
     * Valid state transitions. Key is source state, value is set of valid target states.
     */
    private static final Map<GameState, Set<GameState>> VALID_TRANSITIONS = Map.of(
            GameState.MAIN_MENU, EnumSet.of(GameState.PLAYING),
            GameState.PLAYING, EnumSet.of(GameState.PAUSED, GameState.DEAD),
            GameState.PAUSED, EnumSet.of(GameState.PLAYING, GameState.MAIN_MENU),
            GameState.DEAD, EnumSet.of(GameState.MAIN_MENU, GameState.PLAYING)
    );

    private GameState currentState = GameState.MAIN_MENU;
    private final GameSettings gameSettings = new GameSettings();
    private InputManager inputManager;

    /**
     * Returns the current game state.
     *
     * @return the current {@link GameState}
     */
    public GameState getCurrentState() {
        return currentState;
    }

    /**
     * Returns the game settings instance.
     *
     * @return the {@link GameSettings} POJO
     */
    public GameSettings getGameSettings() {
        return gameSettings;
    }

    /**
     * Requests a state transition. If the transition is invalid, it is
     * silently rejected (logged at WARNING level, no crash).
     *
     * @param target the desired target state
     */
    public void requestState(GameState target) {
        if (target == null) {
            LOG.warning("requestState called with null — rejected");
            return;
        }
        if (target == currentState) {
            LOG.fine("requestState called with current state " + currentState + " — no-op");
            return;
        }

        Set<GameState> valid = VALID_TRANSITIONS.get(currentState);
        if (valid == null || !valid.contains(target)) {
            LOG.warning("Invalid state transition: " + currentState + " -> " + target + " — rejected");
            return;
        }

        LOG.info("State transition: " + currentState + " -> " + target);
        GameState previous = currentState;
        currentState = target;

        applyCursorVisibility(target);
        applyGameplayStates(target);
    }

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing GameManager");
        inputManager = app.getInputManager();

        // Set cursor hidden and request PLAYING so existing gameplay works
        // unchanged (menus not yet implemented — later tickets wire up MAIN_MENU boot)
        applyCursorVisibility(GameState.PLAYING);
        currentState = GameState.PLAYING;

        LOG.info("GameManager initialized — starting in PLAYING state");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up GameManager");
        inputManager = null;
    }

    @Override
    protected void onEnable() {
        // No action needed.
    }

    @Override
    protected void onDisable() {
        // No action needed.
    }

    // ------------------------------------------------------------------ //
    //  Internal helpers
    // ------------------------------------------------------------------ //

    /**
     * Sets cursor visibility based on the target state.
     * Cursor is hidden only in PLAYING; visible in all other states.
     */
    private void applyCursorVisibility(GameState target) {
        if (inputManager == null) {
            return;
        }
        boolean cursorVisible = (target != GameState.PLAYING);
        inputManager.setCursorVisible(cursorVisible);
        LOG.fine("Cursor visibility set to " + cursorVisible + " for state " + target);
    }

    /**
     * Batch-enables or batch-disables gameplay AppStates.
     * Enabled in PLAYING, disabled in PAUSED and DEAD.
     * MAIN_MENU transitions are handled by game reset (future ticket).
     */
    private void applyGameplayStates(GameState target) {
        boolean enable = (target == GameState.PLAYING);

        for (Class<? extends AppState> stateClass : GAMEPLAY_STATES) {
            AppState state = getState(stateClass);
            if (state != null) {
                state.setEnabled(enable);
            }
        }

        LOG.fine("Gameplay AppStates " + (enable ? "enabled" : "disabled") + " for state " + target);
    }
}
