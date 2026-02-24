package com.fps.core;

import com.fps.enemy.EnemyState;
import com.fps.hud.HudState;
import com.fps.inventory.InventoryState;
import com.fps.map.MapState;
import com.fps.menu.MainMenuState;
import com.fps.player.PlayerControlState;
import com.fps.player.PlayerHealthState;
import com.fps.player.PlayerInputState;
import com.fps.weapon.WeaponState;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.AppState;
import com.jme3.app.state.BaseAppState;
import com.jme3.bullet.BulletAppState;
import com.jme3.input.InputManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Central game state coordinator — the single authority for state transitions,
 * cursor management, and gameplay AppState lifecycle management.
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
 * The physics engine ({@code BulletAppState}) is explicitly excluded from
 * batch operations and persists across all game states (ADR-011 Decision 2,
 * Decision 4). It is attached once during the first {@link #startGame()} call
 * and never detached, so the physics space survives reset cycles. Each
 * gameplay AppState removes its own physics controls during {@code cleanup()},
 * naturally emptying the physics space (KL-019).
 *
 * <p>On game reset (quit to menu, then start again), all gameplay AppStates
 * are detached in reverse dependency order, then fresh instances are attached
 * in forward dependency order. This guarantees a clean slate — health is
 * MAX, player is at spawn, NPC is alive, weapon has full ammo, HUD is
 * correct. The currently-attached gameplay AppState instances are tracked
 * in {@link #attachedGameplayStates} so they can be cleanly detached.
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
     * The list of gameplay AppState classes subject to batch enable/disable
     * and detach/reattach during game reset. Order matches the dependency
     * registration order: MapState first, DebugState last. Detach order is
     * the reverse of this list. The physics engine is intentionally excluded
     * (ADR-011) — it persists across all game states.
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
     * Currently-attached gameplay AppState instances, tracked so they can be
     * cleanly detached during game reset. Populated during
     * {@link #attachGameplayStates()} and cleared during
     * {@link #detachGameplayStates()}.
     */
    private final List<AppState> attachedGameplayStates = new ArrayList<>();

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
     * Returns an unmodifiable view of the currently-attached gameplay
     * AppState instances. Useful for diagnostics and testing.
     *
     * @return unmodifiable list of attached gameplay AppStates
     */
    public List<AppState> getAttachedGameplayStates() {
        return Collections.unmodifiableList(attachedGameplayStates);
    }

    /**
     * Starts a new game session. If the physics engine is not yet attached,
     * it is attached first (first-time boot). Then fresh instances of all
     * gameplay AppStates are attached in dependency order, MainMenuState is
     * disabled, and the game transitions to PLAYING.
     *
     * <p>Called by MainMenuState when the "Start" button is clicked. Safe to
     * call on both first launch and subsequent launches after a reset —
     * the physics engine persists and gameplay AppStates are always fresh.
     */
    public void startGame() {
        LOG.info("Starting new game — attaching gameplay AppStates");

        SimpleApplication simpleApp = (SimpleApplication) getApplication();

        // Attach BulletAppState if not already attached (persists across resets)
        BulletAppState bulletAppState = getState(BulletAppState.class);
        if (bulletAppState == null) {
            bulletAppState = new BulletAppState();
            bulletAppState.setDebugEnabled(Main.PHYSICS_DEBUG);
            simpleApp.getStateManager().attach(bulletAppState);
        }

        // Attach fresh gameplay AppStates in dependency order
        attachGameplayStates();

        // Disable MainMenuState to hide the menu
        MainMenuState mainMenu = getState(MainMenuState.class);
        if (mainMenu != null) {
            mainMenu.setEnabled(false);
        }

        // Transition to PLAYING
        requestState(GameState.PLAYING);
    }

    /**
     * Returns to the main menu. Detaches all gameplay AppStates in reverse
     * dependency order, re-enables MainMenuState, and transitions to
     * MAIN_MENU. The physics engine persists — it is NOT detached.
     *
     * <p>Each gameplay AppState's {@code cleanup()} removes its own physics
     * controls from the physics space (KL-019), so the physics space
     * naturally empties without explicit bulk clearing.
     *
     * <p>Called by PauseMenuState when "Quit to Main Menu" is clicked.
     */
    public void returnToMainMenu() {
        LOG.info("Returning to main menu — detaching gameplay AppStates");

        // Detach all gameplay AppStates in reverse dependency order
        detachGameplayStates();

        // Re-enable MainMenuState
        MainMenuState mainMenu = getState(MainMenuState.class);
        if (mainMenu != null) {
            mainMenu.setEnabled(true);
        }

        // Transition to MAIN_MENU
        requestState(GameState.MAIN_MENU);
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

        // Boot into MAIN_MENU state — cursor visible, no gameplay AppStates
        // attached yet. Gameplay starts when MainMenuState calls startGame().
        applyCursorVisibility(GameState.MAIN_MENU);
        currentState = GameState.MAIN_MENU;

        LOG.info("GameManager initialized — starting in MAIN_MENU state");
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
    //  Gameplay AppState attach/detach
    // ------------------------------------------------------------------ //

    /**
     * Attaches fresh instances of all gameplay AppStates in dependency order.
     * Stores references in {@link #attachedGameplayStates} for later detach.
     */
    private void attachGameplayStates() {
        SimpleApplication simpleApp = (SimpleApplication) getApplication();

        AppState[] freshStates = {
                new MapState(),
                new PlayerInputState(),
                new PlayerControlState(),
                new InventoryState(),
                new WeaponState(),
                new EnemyState(),
                new PlayerHealthState(),
                new HudState(),
                new DebugState()
        };

        attachedGameplayStates.clear();
        for (AppState state : freshStates) {
            simpleApp.getStateManager().attach(state);
            attachedGameplayStates.add(state);
        }

        LOG.info("Attached " + freshStates.length + " gameplay AppStates in dependency order");
    }

    /**
     * Detaches all currently-tracked gameplay AppState instances in reverse
     * dependency order. Clears {@link #attachedGameplayStates} afterward.
     */
    private void detachGameplayStates() {
        SimpleApplication simpleApp = (SimpleApplication) getApplication();

        // Detach in reverse order for clean teardown
        for (int i = attachedGameplayStates.size() - 1; i >= 0; i--) {
            AppState state = attachedGameplayStates.get(i);
            simpleApp.getStateManager().detach(state);
        }

        LOG.info("Detached " + attachedGameplayStates.size()
                + " gameplay AppStates in reverse dependency order");
        attachedGameplayStates.clear();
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
     * Enabled in PLAYING, disabled in PAUSED, DEAD, and MAIN_MENU.
     */
    private void applyGameplayStates(GameState target) {
        boolean enable = (target == GameState.PLAYING);

        for (AppState state : attachedGameplayStates) {
            state.setEnabled(enable);
        }

        LOG.fine("Gameplay AppStates " + (enable ? "enabled" : "disabled") + " for state " + target);
    }
}
