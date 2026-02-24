package com.fps.enemy;

import com.fps.character.WalkAnimationControl;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;

/**
 * Manages NPC health, accepts damage, and orchestrates the death sequence
 * when health reaches zero.
 *
 * <p>This control is attached to the enemy Node during construction in
 * {@link EnemyState}. When {@link #takeDamage(int)} reduces health to zero
 * or below, the death sequence fires:
 * <ol>
 *   <li>{@link EnemyBehaviorControl} on the same Node is disabled (stops movement/AI)</li>
 *   <li>{@link WalkAnimationControl} on the same Node is disabled (stops limb animation)</li>
 *   <li>A {@link DeathAnimationControl} is attached to the Node (starts tip-over)</li>
 * </ol>
 *
 * <p>Follows SRP: health management is separated from movement/AI
 * ({@link EnemyBehaviorControl}) and animation ({@link WalkAnimationControl}).
 * Sibling controls are retrieved via {@code getSpatial().getControl()} for
 * death orchestration (ADR-010 Decision 3).
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-014-03: NPC has 100 HP initial health</li>
 *   <li>REQ-014-04: 25 damage per shot (4 shots to kill)</li>
 *   <li>REQ-014-05: Death sequence disables behavior and walk controls</li>
 *   <li>REQ-014-06: Death sequence attaches death animation control</li>
 * </ul>
 */
public class EnemyHealthControl extends AbstractControl {

    /** Maximum (initial) health for the enemy. */
    public static final int MAX_HEALTH = 100;

    /** Damage dealt per weapon shot. */
    public static final int DAMAGE_PER_SHOT = 25;

    private int health = MAX_HEALTH;

    /**
     * Applies damage to the enemy. If health drops to zero or below,
     * the death sequence is triggered.
     *
     * @param amount the amount of damage to apply (positive integer)
     */
    public void takeDamage(int amount) {
        if (health <= 0) {
            return; // Already dead
        }
        health -= amount;
        if (health <= 0) {
            health = 0;
            triggerDeathSequence();
        }
    }

    /**
     * Returns the current health of the enemy.
     *
     * @return current health (0 when dead, {@link #MAX_HEALTH} at full health)
     */
    public int getHealth() {
        return health;
    }

    /**
     * Returns whether the enemy is still alive.
     *
     * @return {@code true} if health is greater than 0, {@code false} otherwise
     */
    public boolean isAlive() {
        return health > 0;
    }

    @Override
    protected void controlUpdate(float tpf) {
        // No per-frame update needed for health tracking.
    }

    @Override
    protected void controlRender(RenderManager rm, ViewPort vp) {
        // No-op: health is not a visual concern.
    }

    /**
     * Triggers the death sequence: disables sibling controls and attaches
     * the death animation control to the spatial.
     */
    private void triggerDeathSequence() {
        // Disable EnemyBehaviorControl (stops movement/AI)
        EnemyBehaviorControl behaviorControl =
                getSpatial().getControl(EnemyBehaviorControl.class);
        if (behaviorControl != null) {
            behaviorControl.setEnabled(false);
        }

        // Disable WalkAnimationControl (stops limb animation)
        WalkAnimationControl walkControl =
                getSpatial().getControl(WalkAnimationControl.class);
        if (walkControl != null) {
            walkControl.setEnabled(false);
        }

        // Attach DeathAnimationControl (starts tip-over animation)
        getSpatial().addControl(new DeathAnimationControl());
    }
}
