package com.fps.enemy;

import com.fps.ai.Pathfinder;
import com.fps.character.WalkAnimationControl;
import com.fps.player.PlayerControlState;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.control.AbstractControl;

import java.util.List;

/**
 * Two-state enemy behavior control with PATROL and CHASE modes. Replaces
 * the former single-state circular patrol with an AI-driven behavior that
 * detects the player and follows A* pathfinding waypoints.
 *
 * <p><b>PATROL state</b> (default): Circular patrol around a center point
 * using cos/sin positioning and tangent-direction facing (per KL-027).
 *
 * <p><b>CHASE state</b>: Follows A* path waypoints toward the player at
 * {@link #ENEMY_SPEED}. Path is recomputed on a timer to avoid per-frame
 * A* computation.
 *
 * <p><b>State transitions</b>:
 * <ul>
 *   <li>PATROL to CHASE: player distance &lt; {@link #DETECTION_RANGE}</li>
 *   <li>CHASE to PATROL: player distance &gt; {@link #DETECTION_LOSE_RANGE}
 *       (hysteresis prevents oscillation at boundary)</li>
 * </ul>
 *
 * <p>Uses constructor injection for testability — no dependency on the
 * running application or any app-state classes (ADR-009 Decision 4).
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-013-05: Enemy behavior with PATROL and CHASE states</li>
 *   <li>REQ-013-06: Detection range of 5 units</li>
 *   <li>REQ-013-07: A* path following in CHASE</li>
 *   <li>REQ-013-08: Path recomputation on timer</li>
 *   <li>REQ-013-09: Facing direction in both states</li>
 *   <li>REQ-013-10: Direct scene-graph positioning only</li>
 *   <li>REQ-013-11: Constructor injection</li>
 *   <li>REQ-013-12: Walk animation compatibility</li>
 *   <li>REQ-013-23: Hysteresis for detection range</li>
 *   <li>REQ-013-26: Color change on state transition</li>
 * </ul>
 */
public class EnemyBehaviorControl extends AbstractControl {

    // ================================================================== //
    //  State enum
    // ================================================================== //

    /** The two behavior states for the enemy. */
    public enum State {
        /** Circular patrol around the patrol center. */
        PATROL,
        /** Chase the player following A* path waypoints. */
        CHASE
    }

    // ================================================================== //
    //  Constants
    // ================================================================== //

    /**
     * Enemy movement speed in world units per second.
     * Derived from the player's base movement speed: 0.9x player speed
     * so the player can always outrun the enemy.
     */
    public static final float ENEMY_SPEED = PlayerControlState.MOVE_SPEED * 0.9f;

    /**
     * Distance (in world units) at which the enemy detects the player
     * and transitions from PATROL to CHASE.
     */
    public static final float DETECTION_RANGE = 5.0f;

    /**
     * Distance (in world units) at which the enemy loses the player
     * and transitions from CHASE back to PATROL. Larger than
     * {@link #DETECTION_RANGE} to provide hysteresis and prevent
     * state flickering at the detection boundary.
     */
    public static final float DETECTION_LOSE_RANGE = 7.0f;

    /**
     * Time interval (in seconds) between A* path recomputations
     * during CHASE state. Prevents expensive pathfinding every frame.
     */
    public static final float PATH_RECOMPUTE_INTERVAL = 0.5f;

    /**
     * Default patrol radius in world units.
     * Defines the size of the circular path the enemy follows.
     */
    public static final float PATROL_RADIUS = 5.0f;

    /**
     * Angular speed in radians per second for patrol movement.
     * Computed as speed / radius for consistent linear speed.
     */
    public static final float ANGULAR_SPEED = ENEMY_SPEED / PATROL_RADIUS;

    /** Teal color for PATROL state (matches default body color). */
    private static final ColorRGBA COLOR_PATROL = new ColorRGBA(0.2f, 0.5f, 0.5f, 1f);

    /** Red color for CHASE state (visual indicator of hostility). */
    private static final ColorRGBA COLOR_CHASE = new ColorRGBA(0.8f, 0.15f, 0.15f, 1f);

    // ================================================================== //
    //  Instance state
    // ================================================================== //

    /** The player's spatial, used for distance checks. */
    private final Spatial playerSpatial;

    /** The pathfinder used to compute A* paths. */
    private final Pathfinder pathfinder;

    /** Center of the circular patrol path. */
    private final Vector3f patrolCenter;

    /** Current behavior state. */
    private State currentState = State.PATROL;

    /** Current patrol angle in radians. */
    private float patrolAngle;

    /** Accumulated time since last path recomputation. */
    private float pathTimer;

    /** Current A* path waypoints (world coordinates). */
    private List<Vector3f> currentPath;

    /** Index of the next waypoint to follow in the current path. */
    private int currentWaypointIndex;

    // ================================================================== //
    //  Constructor
    // ================================================================== //

    /**
     * Creates a new enemy behavior control with constructor-injected
     * dependencies.
     *
     * @param playerSpatial the player's spatial for distance checks
     * @param pathfinder    the pathfinding implementation for CHASE state
     * @param patrolCenter  the center point of the circular patrol path
     */
    public EnemyBehaviorControl(Spatial playerSpatial, Pathfinder pathfinder,
                                Vector3f patrolCenter) {
        this.playerSpatial = playerSpatial;
        this.pathfinder = pathfinder;
        this.patrolCenter = patrolCenter.clone();
        this.patrolAngle = 0f;
        this.pathTimer = 0f;
        this.currentPath = null;
        this.currentWaypointIndex = 0;
    }

    // ================================================================== //
    //  AbstractControl implementation
    // ================================================================== //

    @Override
    protected void controlUpdate(float tpf) {
        // Ensure walk animation is always active in both states
        WalkAnimationControl walkControl = getSpatial().getControl(WalkAnimationControl.class);
        if (walkControl != null) {
            walkControl.setWalking(true);
        }

        // Compute distance to player
        float distToPlayer = getSpatial().getWorldTranslation()
                .distance(playerSpatial.getWorldTranslation());

        // State transitions
        if (currentState == State.PATROL && distToPlayer < DETECTION_RANGE) {
            transitionToChase();
        } else if (currentState == State.CHASE && distToPlayer > DETECTION_LOSE_RANGE) {
            transitionToPatrol();
        }

        // State-specific update
        if (currentState == State.PATROL) {
            updatePatrol(tpf);
        } else {
            updateChase(tpf);
        }
    }

    @Override
    protected void controlRender(RenderManager rm, ViewPort vp) {
        // No-op: behavior is purely scene-graph based.
    }

    // ================================================================== //
    //  PATROL state
    // ================================================================== //

    /**
     * Updates the circular patrol. Same math as the former circular patrol
     * control: cos/sin positioning with tangent-direction facing.
     */
    private void updatePatrol(float tpf) {
        patrolAngle += ANGULAR_SPEED * tpf;

        float x = patrolCenter.x + PATROL_RADIUS * (float) Math.cos(patrolAngle);
        float y = patrolCenter.y;
        float z = patrolCenter.z + PATROL_RADIUS * (float) Math.sin(patrolAngle);

        getSpatial().setLocalTranslation(x, y, z);

        // Face tangent direction: -angle per KL-027 (jME default forward is +Z)
        float facingAngle = -patrolAngle;
        Quaternion rotation = new Quaternion().fromAngleAxis(facingAngle, Vector3f.UNIT_Y);
        getSpatial().setLocalRotation(rotation);
    }

    // ================================================================== //
    //  CHASE state
    // ================================================================== //

    /**
     * Updates the chase behavior: follows A* waypoints toward the player.
     * Path is recomputed on a timer.
     */
    private void updateChase(float tpf) {
        // Recompute path on timer
        pathTimer += tpf;
        if (pathTimer >= PATH_RECOMPUTE_INTERVAL || currentPath == null
                || currentPath.isEmpty()) {
            pathTimer = 0f;
            recomputePath();
        }

        // Follow waypoints
        if (currentPath != null && currentWaypointIndex < currentPath.size()) {
            Vector3f target = currentPath.get(currentWaypointIndex);
            Vector3f currentPos = getSpatial().getWorldTranslation();

            Vector3f direction = target.subtract(currentPos);
            direction.setY(0f); // Stay on XZ plane
            float distToWaypoint = direction.length();

            if (distToWaypoint < 0.3f) {
                // Reached waypoint, advance to next
                currentWaypointIndex++;
                if (currentWaypointIndex >= currentPath.size()) {
                    // Path exhausted; wait for next recomputation
                    return;
                }
                target = currentPath.get(currentWaypointIndex);
                direction = target.subtract(currentPos);
                direction.setY(0f);
                distToWaypoint = direction.length();
            }

            if (distToWaypoint > 0.01f) {
                direction.normalizeLocal();

                // Move toward waypoint
                float moveDistance = ENEMY_SPEED * tpf;
                if (moveDistance > distToWaypoint) {
                    moveDistance = distToWaypoint;
                }
                Vector3f displacement = direction.mult(moveDistance);
                Vector3f newPos = currentPos.add(displacement);
                newPos.setY(patrolCenter.y); // Keep at ground level
                getSpatial().setLocalTranslation(newPos);

                // Face direction of travel
                float faceAngle = FastMath.atan2(-direction.x, direction.z);
                Quaternion rotation = new Quaternion().fromAngleAxis(
                        faceAngle, Vector3f.UNIT_Y);
                getSpatial().setLocalRotation(rotation);
            }
        }
    }

    /**
     * Recomputes the A* path from the enemy's current position to the
     * player's current position.
     */
    private void recomputePath() {
        Vector3f start = getSpatial().getWorldTranslation();
        Vector3f goal = playerSpatial.getWorldTranslation();
        currentPath = pathfinder.findPath(start, goal);
        // Skip the first waypoint if it's very close to our current
        // position (start cell center)
        currentWaypointIndex = 0;
        if (currentPath != null && currentPath.size() > 1) {
            float distToFirst = start.distance(currentPath.get(0));
            if (distToFirst < 0.5f) {
                currentWaypointIndex = 1;
            }
        }
    }

    // ================================================================== //
    //  State transitions
    // ================================================================== //

    /**
     * Transitions from PATROL to CHASE state. Changes enemy color to red.
     */
    private void transitionToChase() {
        currentState = State.CHASE;
        pathTimer = PATH_RECOMPUTE_INTERVAL; // Force immediate path computation
        currentPath = null;
        currentWaypointIndex = 0;

        // Color change: teal to red (REQ-013-26, P3)
        changeBodyColor(COLOR_CHASE);
    }

    /**
     * Transitions from CHASE to PATROL state. Resets patrol angle based
     * on current position to avoid position jumps. Changes enemy color
     * back to teal.
     */
    private void transitionToPatrol() {
        currentState = State.PATROL;
        currentPath = null;
        currentWaypointIndex = 0;

        // Reset patrol angle based on current position relative to center
        // to avoid position jumps when returning to patrol
        Vector3f currentPos = getSpatial().getWorldTranslation();
        float dx = currentPos.x - patrolCenter.x;
        float dz = currentPos.z - patrolCenter.z;
        patrolAngle = (float) Math.atan2(dz, dx);

        // Color change: red back to teal (REQ-013-26, P3)
        changeBodyColor(COLOR_PATROL);
    }

    /**
     * Changes the body geometry's material color for visual state indication.
     */
    private void changeBodyColor(ColorRGBA color) {
        if (getSpatial() instanceof Node enemyNode) {
            Spatial bodySpatial = enemyNode.getChild("Body");
            if (bodySpatial instanceof Geometry bodyGeom) {
                Material mat = bodyGeom.getMaterial();
                if (mat != null) {
                    mat.setColor("Diffuse", color);
                    mat.setColor("Ambient", color);
                }
            }
        }
    }
}
