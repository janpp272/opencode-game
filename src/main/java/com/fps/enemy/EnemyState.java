package com.fps.enemy;

import com.fps.ai.AStarPathfinder;
import com.fps.ai.Grid2D;
import com.fps.ai.Pathfinder;
import com.fps.character.BlockCharacterFactory;
import com.fps.character.WalkAnimationControl;
import com.fps.player.PlayerControlState;
import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.control.Control;

import java.util.logging.Logger;

/**
 * Manages the enemy lifecycle: spawning a single block character enemy at a
 * fixed map position, attaching behavior and animation controls, and cleaning
 * up on removal.
 *
 * <p>This is the integration AppState that ties together the NPC entity
 * systems for EPIC-013:
 * <ul>
 *   <li>{@link BlockCharacterFactory} — creates the enemy model</li>
 *   <li>{@link WalkAnimationControl} — drives limb swing animation</li>
 *   <li>{@link EnemyBehaviorControl} — drives PATROL/CHASE behavior</li>
 *   <li>{@link Grid2D} and {@link AStarPathfinder} — pathfinding for CHASE</li>
 * </ul>
 *
 * <p>Per ADR-008, this AppState creates entities and attaches Controls — it
 * does not contain per-entity behavior itself. The per-entity behavior lives
 * in the Controls attached to the enemy Node.
 *
 * <p>The enemy has NO physics body — no physics controls are attached.
 * Movement is handled entirely by {@link EnemyBehaviorControl} using direct
 * scene-graph positioning ({@code setLocalTranslation}).
 *
 * <p>Follows the {@link BaseAppState} lifecycle pattern (KL-010) with
 * symmetric {@code initialize()}/{@code cleanup()}.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-012-01: EnemyState in com.fps.enemy, extends BaseAppState</li>
 *   <li>REQ-012-02: Spawns enemy using BlockCharacterFactory</li>
 *   <li>REQ-012-03: Fixed spawn position ~10-15 units from center</li>
 *   <li>REQ-012-08: WalkAnimationControl attached with walking enabled</li>
 *   <li>REQ-012-11: Registered in Main.java after WeaponState, before HudState</li>
 *   <li>REQ-012-12: Cleanup detaches Node and removes Controls</li>
 *   <li>REQ-012-13: Patrol center at spawn position</li>
 *   <li>REQ-013-20: EnemyState constructs Grid2D and AStarPathfinder</li>
 *   <li>REQ-013-24: onDisable disables all controls on enemy Node</li>
 * </ul>
 */
public class EnemyState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(EnemyState.class.getName());

    /**
     * Fixed spawn position for the enemy.
     *
     * <p>Placed at (10, 0, 10) — approximately 14.1 units from map center,
     * in the open area of the map. The Y coordinate is 0 (ground level,
     * matching the top face of the ground plane in MapState).
     *
     * <p>Distance to nearest wall: the map extends to +/-30 on each axis,
     * so the nearest wall is 20 units away. This is well beyond the
     * minimum clearance of {@code PATROL_RADIUS + 1} = 6 units needed to
     * prevent the patrol circle from intersecting map geometry.
     */
    public static final Vector3f SPAWN_POSITION = new Vector3f(10f, 0f, 10f);

    /** The enemy character Node, managed by this AppState. */
    private Node enemyNode;

    // ================================================================== //
    //  BaseAppState lifecycle (KL-010)
    // ================================================================== //

    /**
     * Spawns the enemy: creates the block character model, constructs the
     * navigation grid and pathfinder, attaches animation and behavior
     * controls, positions at {@link #SPAWN_POSITION}, and attaches to the
     * root scene graph.
     *
     * @param app the running application
     */
    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing EnemyState — spawning enemy at " + SPAWN_POSITION);

        // 1. Create enemy model
        enemyNode = BlockCharacterFactory.createBlockCharacter(app.getAssetManager());

        // 2. Attach WalkAnimationControl and enable walking
        WalkAnimationControl walkControl = new WalkAnimationControl();
        enemyNode.addControl(walkControl);
        walkControl.setWalking(true);

        // 3. Construct Grid2D from scene graph for pathfinding (REQ-013-21)
        Node rootNode = (Node) app.getViewPort().getScenes().get(0);
        Grid2D grid = new Grid2D(rootNode, Grid2D.DEFAULT_CELL_SIZE,
                Grid2D.DEFAULT_ENTITY_RADIUS);

        // 4. Construct AStarPathfinder with the navigation grid
        Pathfinder pathfinder = new AStarPathfinder(grid);

        // 5. Get the player spatial from PlayerControlState
        PlayerControlState playerControlState =
                getState(PlayerControlState.class);
        Spatial playerSpatial = playerControlState.getPlayerNode();

        // 6. Attach EnemyBehaviorControl with player spatial, pathfinder,
        //    and patrol center at spawn position
        EnemyBehaviorControl behaviorControl = new EnemyBehaviorControl(
                playerSpatial, pathfinder, SPAWN_POSITION);
        enemyNode.addControl(behaviorControl);

        // 6b. Attach EnemyHealthControl for damage tracking and death sequence
        EnemyHealthControl healthControl = new EnemyHealthControl();
        enemyNode.addControl(healthControl);

        // 7. Set initial position at spawn (EnemyBehaviorControl will take over
        //    positioning on the first frame)
        enemyNode.setLocalTranslation(SPAWN_POSITION);

        // 8. Attach to rootNode
        rootNode.attachChild(enemyNode);

        LOG.info("EnemyState initialization complete — enemy spawned with "
                + "behavior control and animation");
    }

    /**
     * Removes all controls from the enemy Node and detaches it from the
     * scene graph. Symmetric with {@link #initialize(Application)}.
     *
     * <p>No physics cleanup is needed because the enemy has no physics body
     * (contrast with KL-019 which applies to physics-enabled entities).
     *
     * @param app the running application
     */
    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up EnemyState");

        if (enemyNode != null) {
            // Remove all controls from the enemy Node
            while (enemyNode.getNumControls() > 0) {
                enemyNode.removeControl(enemyNode.getControl(0));
            }

            // Detach from scene graph
            enemyNode.removeFromParent();
            enemyNode = null;
        }

        LOG.info("EnemyState cleanup complete");
    }

    /**
     * Called when this AppState is enabled. Currently a no-op — controls
     * are always active while attached to the scene graph.
     */
    @Override
    protected void onEnable() {
        // No-op: controls update automatically while the spatial is in the scene graph.
    }

    /**
     * Called when this AppState is disabled. Iterates all controls on the
     * enemy Node and disables each one, freezing the enemy in place
     * (REQ-013-24).
     */
    @Override
    protected void onDisable() {
        if (enemyNode != null) {
            for (int i = 0; i < enemyNode.getNumControls(); i++) {
                Control control = enemyNode.getControl(i);
                if (control instanceof com.jme3.scene.control.AbstractControl) {
                    ((com.jme3.scene.control.AbstractControl) control)
                            .setEnabled(false);
                }
            }
        }
    }

    // ================================================================== //
    //  Public API
    // ================================================================== //

    /**
     * Returns the enemy spatial (Node). Used by other AppStates
     * (e.g., PlayerHealthState) to obtain the enemy's world position
     * for distance checks.
     *
     * @return the enemy Node, or {@code null} if not yet initialized
     */
    public Spatial getEnemySpatial() {
        return enemyNode;
    }
}
