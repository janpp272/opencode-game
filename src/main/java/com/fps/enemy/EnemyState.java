package com.fps.enemy;

import com.fps.character.BlockCharacterFactory;
import com.fps.character.WalkAnimationControl;
import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;

import java.util.logging.Logger;

/**
 * Manages the enemy lifecycle: spawning a single block character enemy at a
 * fixed map position, attaching patrol and animation controls, and cleaning
 * up on removal.
 *
 * <p>This is the integration AppState that ties together the three NPC
 * entity systems introduced in EPIC-011 and EPIC-012:
 * <ul>
 *   <li>{@link BlockCharacterFactory} — creates the enemy model</li>
 *   <li>{@link WalkAnimationControl} — drives limb swing animation</li>
 *   <li>{@link CirclePatrolControl} — drives circular patrol movement</li>
 * </ul>
 *
 * <p>Per ADR-008, this AppState creates entities and attaches Controls — it
 * does not contain per-entity behavior itself. The per-entity behavior lives
 * in the Controls attached to the enemy Node.
 *
 * <p>The enemy has NO physics body — no physics controls are attached.
 * Movement is handled entirely by
 * {@link CirclePatrolControl} using direct scene-graph positioning
 * ({@code setLocalTranslation}).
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
     * Spawns the enemy: creates the block character model, attaches animation
     * and patrol controls, positions at {@link #SPAWN_POSITION}, and attaches
     * to the root scene graph.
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

        // 3. Attach CirclePatrolControl with center at spawn position
        CirclePatrolControl patrolControl = new CirclePatrolControl(SPAWN_POSITION);
        enemyNode.addControl(patrolControl);

        // 4. Set initial position at spawn (CirclePatrolControl will take over
        //    positioning on the first frame, starting at angle 0 which is
        //    center + (radius, 0, 0))
        enemyNode.setLocalTranslation(SPAWN_POSITION);

        // 5. Attach to rootNode
        ((Node) app.getViewPort().getScenes().get(0)).attachChild(enemyNode);

        LOG.info("EnemyState initialization complete — enemy spawned with patrol and animation");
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
     * Called when this AppState is disabled. Currently a no-op — controls
     * are always active while attached to the scene graph.
     */
    @Override
    protected void onDisable() {
        // No-op: controls update automatically while the spatial is in the scene graph.
    }
}
