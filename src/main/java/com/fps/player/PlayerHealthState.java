package com.fps.player;

import com.fps.core.GameManager;
import com.fps.core.GameState;
import com.fps.enemy.EnemyHealthControl;
import com.fps.enemy.EnemyState;
import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.Vector3f;
import com.jme3.scene.Spatial;

import java.util.logging.Logger;

/**
 * Manages the player's health value and distance-based contact damage from
 * enemies.
 *
 * <p>Each frame, this AppState checks the distance between the player and
 * the enemy. When the distance is below {@link #DAMAGE_RADIUS}, continuous
 * damage is applied at {@link #DAMAGE_PER_SECOND} units per second (DPS
 * model, frame-rate independent via {@code tpf}).
 *
 * <p>When health reaches 0, the death state is triggered:
 * <ol>
 *   <li>Zero out player walk direction via
 *       {@link PlayerControlState#stopMovement()} (REQ-013-25)</li>
 *   <li>Disable {@link PlayerControlState} — freezes movement and camera</li>
 *   <li>Disable {@link PlayerInputState} — prevents input processing</li>
 *   <li>Disable {@link EnemyState} — freezes the enemy (REQ-013-24)</li>
 * </ol>
 *
 * <p>The collision model uses distance-based checks, not physics collision
 * (ADR-009 Decision 2). The damage check lives in this class (player
 * domain), not in the enemy — the player owns its own damage intake.
 *
 * <p>Follows the {@link BaseAppState} lifecycle pattern (KL-010) with
 * symmetric {@code initialize()}/{@code cleanup()}.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-013-13: Player health system (100 HP)</li>
 *   <li>REQ-013-14: Distance-based contact damage</li>
 *   <li>REQ-013-15: Death state — freeze game at 0 HP</li>
 *   <li>REQ-013-18: Registration in Main.java after EnemyState, before HudState</li>
 *   <li>REQ-013-24: Disabling EnemyState triggers onDisable (freezes enemy)</li>
 *   <li>REQ-013-25: Zero walk direction before disabling PlayerControlState</li>
 * </ul>
 */
public class PlayerHealthState extends BaseAppState {

    private static final Logger LOG =
            Logger.getLogger(PlayerHealthState.class.getName());

    // ================================================================== //
    //  Constants
    // ================================================================== //

    /** Maximum (and initial) player health. */
    public static final int MAX_HEALTH = 100;

    /**
     * Distance threshold for contact damage (world units).
     *
     * <p>When the player-to-enemy distance falls below this value,
     * continuous damage is applied. Set to 1.3 units — slightly larger
     * than the sum of the player capsule radius (0.4) and enemy visual
     * radius (~0.4), providing a small overlap buffer.
     */
    public static final float DAMAGE_RADIUS = 1.3f;

    /**
     * Damage applied per second while within {@link #DAMAGE_RADIUS}.
     *
     * <p>At 25 DPS with 100 HP, a player standing still in contact with
     * the enemy dies in 4 seconds — enough time to react and run away.
     */
    public static final float DAMAGE_PER_SECOND = 25f;

    // ================================================================== //
    //  Fields
    // ================================================================== //

    /** Current player health (clamped to [0, MAX_HEALTH]). */
    private int health = MAX_HEALTH;

    /** Accumulated fractional damage (sub-integer damage tracking). */
    private float damageFraction = 0f;

    // -- Sibling AppState references (set during initialize) -----------
    private PlayerControlState playerControlState;
    private PlayerInputState playerInputState;
    private EnemyState enemyState;

    // ================================================================== //
    //  Public API
    // ================================================================== //

    /**
     * Returns the current player health.
     *
     * @return health value in range [0, {@link #MAX_HEALTH}]
     */
    public int getHealth() {
        return health;
    }

    /**
     * Returns the maximum player health.
     *
     * @return {@link #MAX_HEALTH}
     */
    public int getMaxHealth() {
        return MAX_HEALTH;
    }

    /**
     * Returns whether the player is alive (health &gt; 0).
     *
     * @return {@code true} if health is greater than 0
     */
    public boolean isAlive() {
        return health > 0;
    }

    // ================================================================== //
    //  BaseAppState lifecycle (KL-010)
    // ================================================================== //

    /**
     * Acquires references to sibling AppStates needed for distance checking
     * and death-state disabling.
     *
     * @param app the running application
     */
    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing PlayerHealthState — health: " + health);

        playerControlState = getState(PlayerControlState.class);
        playerInputState = getState(PlayerInputState.class);
        enemyState = getState(EnemyState.class);

        LOG.info("PlayerHealthState initialization complete");
    }

    /**
     * Nulls out sibling AppState references. Symmetric with
     * {@link #initialize(Application)}.
     *
     * @param app the running application
     */
    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up PlayerHealthState");

        playerControlState = null;
        playerInputState = null;
        enemyState = null;

        LOG.info("PlayerHealthState cleanup complete");
    }

    @Override
    protected void onEnable() {
        // No action needed.
    }

    @Override
    protected void onDisable() {
        // No action needed.
    }

    /**
     * Per-frame update: checks distance to enemy and applies damage if
     * within {@link #DAMAGE_RADIUS}. Triggers death state when health
     * reaches 0.
     *
     * @param tpf time per frame in seconds
     */
    @Override
    public void update(float tpf) {
        if (!isAlive()) {
            return;
        }

        // Get enemy spatial — null if EnemyState not initialized yet
        Spatial enemySpatial = enemyState.getEnemySpatial();
        if (enemySpatial == null) {
            return;
        }

        // Get player position from PlayerControlState
        Spatial playerSpatial = playerControlState.getPlayerNode();
        if (playerSpatial == null) {
            return;
        }

        // Guard: skip damage from dead or removed enemies (REQ-014-13)
        EnemyHealthControl enemyHealth =
                enemySpatial.getControl(EnemyHealthControl.class);
        if (enemyHealth != null && !enemyHealth.isAlive()) {
            return;
        }
        if (enemySpatial.getParent() == null) {
            return;
        }

        // Distance check (ADR-009 Decision 2)
        Vector3f playerPos = playerSpatial.getWorldTranslation();
        Vector3f enemyPos = enemySpatial.getWorldTranslation();
        float distance = playerPos.distance(enemyPos);

        if (distance < DAMAGE_RADIUS) {
            // Apply continuous damage (DPS model, frame-rate independent)
            damageFraction += DAMAGE_PER_SECOND * tpf;

            // Convert accumulated fraction to integer damage
            int damage = (int) damageFraction;
            if (damage > 0) {
                damageFraction -= damage;
                health -= damage;

                // Clamp to 0 — health never goes negative
                if (health < 0) {
                    health = 0;
                }
            }
        }

        // Check for death
        if (health <= 0) {
            triggerDeath();
        }
    }

    // ================================================================== //
    //  Death state
    // ================================================================== //

    /**
     * Triggers the death state: zeros player movement, disables sibling
     * AppStates to freeze the game, and notifies the GameManager so it
     * can manage cursor visibility and future death screen buttons.
     */
    private void triggerDeath() {
        LOG.info("Player died — triggering death state");

        // 1. Zero walk direction BEFORE disabling PlayerControlState
        //    (REQ-013-25, KL-018: setWalkDirection does NOT use tpf)
        playerControlState.stopMovement();

        // 2. Disable PlayerControlState — freezes movement and camera
        playerControlState.setEnabled(false);

        // 3. Disable PlayerInputState — prevents input processing
        playerInputState.setEnabled(false);

        // 4. Disable EnemyState — freezes enemy (REQ-013-24:
        //    onDisable() disables all controls on enemy Node)
        enemyState.setEnabled(false);

        // 5. Notify GameManager of death for cursor management and
        //    state coordination (TICKET-015-05, REQ-015-26)
        GameManager gameManager = getState(GameManager.class);
        if (gameManager != null) {
            gameManager.requestState(GameState.DEAD);
        }

        LOG.info("Death state triggered — game frozen, GameManager notified");
    }
}
