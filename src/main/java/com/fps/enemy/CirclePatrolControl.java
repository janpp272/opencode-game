package com.fps.enemy;

import com.fps.player.PlayerControlState;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;

/**
 * Moves an attached {@link com.jme3.scene.Spatial} in a circular patrol path
 * using direct scene-graph positioning ({@code setLocalTranslation}).
 *
 * <p>The patrol follows a circle defined by a center point and radius. Each
 * frame, the internal angle advances by {@code angularSpeed * tpf}, and the
 * Spatial's local translation is set to the corresponding point on the circle.
 * The Spatial is also rotated around the Y axis to face the tangent direction
 * (direction of travel), not the circle center.
 *
 * <p>This control uses <b>direct scene-graph positioning</b> — no physics body
 * is created, no physics space registration is needed. Per ADR-008, tpf scaling
 * IS correct here because we use {@code setLocalTranslation()}, not a physics
 * character control's {@code setWalkDirection()} (contrast with KL-018).
 *
 * <p>The enemy speed is derived from the player's movement speed:
 * {@code ENEMY_SPEED = PlayerControlState.MOVE_SPEED * 0.9f} (~1.8 units/sec).
 * Angular velocity is computed as {@code speed / radius} to maintain consistent
 * linear speed regardless of patrol radius.
 *
 * <p>This is the second {@link AbstractControl} subclass in the project (after
 * {@link com.fps.character.WalkAnimationControl}), following the pattern
 * documented in ADR-008.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-012-04: CirclePatrolControl extends AbstractControl</li>
 *   <li>REQ-012-05: Circular patrol with angular velocity from speed/radius</li>
 *   <li>REQ-012-06: Enemy speed = 0.9 * PlayerControlState.MOVE_SPEED</li>
 *   <li>REQ-012-07: Spatial faces tangent direction (direction of travel)</li>
 *   <li>REQ-012-09: PATROL_RADIUS constant with default ~5 units</li>
 *   <li>REQ-012-10: No physics — purely setLocalTranslation</li>
 * </ul>
 */
public class CirclePatrolControl extends AbstractControl {

    // ================================================================== //
    //  Constants
    // ================================================================== //

    /**
     * Enemy movement speed in world units per second.
     * Derived from the player's base movement speed: {@code MOVE_SPEED * 0.9f}.
     * At MOVE_SPEED = 2.0, this gives ~1.8 units/sec — slightly slower than
     * the player so the player can always outrun the enemy.
     */
    public static final float ENEMY_SPEED = PlayerControlState.MOVE_SPEED * 0.9f;

    /**
     * Default patrol radius in world units (~5 units).
     * Defines the size of the circular path the enemy follows.
     */
    public static final float PATROL_RADIUS = 5.0f;

    // ================================================================== //
    //  Instance state
    // ================================================================== //

    /** Center of the circular patrol path. */
    private final Vector3f center;

    /** Radius of the circular patrol path. */
    private final float radius;

    /** Linear speed of the patrol in world units per second. */
    private final float speed;

    /** Angular speed in radians per second (speed / radius). */
    private final float angularSpeed;

    /** Current angle on the circle in radians. */
    private float angle;

    // ================================================================== //
    //  Constructors
    // ================================================================== //

    /**
     * Creates a CirclePatrolControl with the specified center, radius, and speed.
     *
     * @param center the center point of the circular patrol path
     * @param radius the radius of the circular patrol path in world units
     * @param speed  the linear movement speed in world units per second
     */
    public CirclePatrolControl(Vector3f center, float radius, float speed) {
        this.center = center.clone();
        this.radius = radius;
        this.speed = speed;
        this.angularSpeed = speed / radius;
        this.angle = 0f;
    }

    /**
     * Creates a CirclePatrolControl with default radius ({@link #PATROL_RADIUS})
     * and default speed ({@link #ENEMY_SPEED}), centered at the given point.
     *
     * @param center the center point of the circular patrol path
     */
    public CirclePatrolControl(Vector3f center) {
        this(center, PATROL_RADIUS, ENEMY_SPEED);
    }

    /**
     * Creates a CirclePatrolControl with defaults: center at origin,
     * radius = {@link #PATROL_RADIUS}, speed = {@link #ENEMY_SPEED}.
     */
    public CirclePatrolControl() {
        this(Vector3f.ZERO, PATROL_RADIUS, ENEMY_SPEED);
    }

    // ================================================================== //
    //  AbstractControl implementation
    // ================================================================== //

    /**
     * Advances the circular patrol by one frame.
     *
     * <p>Each frame:
     * <ol>
     *   <li>The patrol angle is advanced by {@code angularSpeed * tpf}</li>
     *   <li>The position is computed: {@code x = center.x + radius * cos(angle)},
     *       {@code z = center.z + radius * sin(angle)}</li>
     *   <li>The Spatial's local translation is set to the computed position</li>
     *   <li>The Spatial is rotated to face the tangent direction ({@code -angle}
     *       around the Y axis, since jME's default forward is +Z)</li>
     * </ol>
     *
     * <p>tpf scaling is correct here per ADR-008 — we use
     * {@code setLocalTranslation()}, not {@code setWalkDirection()}.
     *
     * @param tpf time per frame in seconds
     */
    @Override
    protected void controlUpdate(float tpf) {
        // Advance the patrol angle
        angle += angularSpeed * tpf;

        // Compute position on the circle
        float x = center.x + radius * (float) Math.cos(angle);
        float y = center.y;
        float z = center.z + radius * (float) Math.sin(angle);

        // Set the Spatial's position
        getSpatial().setLocalTranslation(x, y, z);

        // Face the tangent direction (direction of travel).
        // Position on the circle at angle theta: (cos(theta), 0, sin(theta)).
        // The tangent (velocity) direction is (-sin(theta), 0, cos(theta)).
        // jME's default "forward" for a model is +Z = (0, 0, 1).
        // The tangent direction (-sin(theta), 0, cos(theta)) corresponds to
        // a rotation of -theta around the Y axis from the default +Z forward,
        // since rotating +Z by -theta around Y gives:
        //   (sin(-theta), 0, cos(-theta)) = (-sin(theta), 0, cos(theta)).
        float facingAngle = -angle;
        Quaternion rotation = new Quaternion().fromAngleAxis(facingAngle, Vector3f.UNIT_Y);
        getSpatial().setLocalRotation(rotation);
    }

    /**
     * No-op — this control does not perform render-phase updates.
     *
     * @param rm the render manager (unused)
     * @param vp the viewport (unused)
     */
    @Override
    protected void controlRender(RenderManager rm, ViewPort vp) {
        // No-op: patrol movement is purely scene-graph based, no render-phase work needed.
    }
}
