package com.fps.map;

import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;

import java.util.logging.Logger;

/**
 * Sets up the game map: a flat ground plane enclosed by perimeter walls,
 * with ambient and directional lighting and a light-blue sky color.
 *
 * <p>This AppState replaces the original {@code WorldState} and provides the
 * foundational map structure for the FPS game. All static geometry is given
 * a {@link RigidBodyControl} with mass=0 so the player cannot walk through
 * surfaces.
 *
 * <p>The scene graph is organized as:
 * <pre>
 *   MapNode (root)
 *   ├── GroundNode
 *   │   └── Ground (Geometry)
 *   └── WallsNode
 *       ├── NorthWall (Geometry)
 *       ├── SouthWall (Geometry)
 *       ├── EastWall (Geometry)
 *       └── WestWall (Geometry)
 * </pre>
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-005-01: Outdoor map with ground plane</li>
 *   <li>REQ-005-02: Perimeter walls enclosing ~60×60 unit area</li>
 *   <li>REQ-005-05: RigidBodyControl for static geometry collision</li>
 *   <li>REQ-005-06: Programmatic materials only (no external file loading)</li>
 *   <li>REQ-005-07: Modular Node hierarchy (MapNode → GroundNode, WallsNode)</li>
 *   <li>REQ-005-08: SPAWN_POINT constant for player positioning</li>
 * </ul>
 */
public class MapState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(MapState.class.getName());

    // ------------------------------------------------------------------ //
    //  Map dimensions
    // ------------------------------------------------------------------ //

    /** Half-extent of the ground plane along X and Z (full extent = 2× this value). */
    private static final float GROUND_HALF_EXTENT = 30f;

    /** Half-thickness of the ground plane slab along Y. */
    private static final float GROUND_HALF_THICKNESS = 0.1f;

    /** Height of perimeter walls in world units — tall enough to prevent jumping over. */
    private static final float WALL_HEIGHT = 8f;

    /** Thickness of perimeter walls in world units. */
    private static final float WALL_THICKNESS = 1f;

    // ------------------------------------------------------------------ //
    //  Colors
    // ------------------------------------------------------------------ //

    /** Light blue sky color used as viewport background. */
    private static final ColorRGBA SKY_COLOR = new ColorRGBA(0.5f, 0.7f, 1.0f, 1.0f);

    /** Gray color for the ground plane. */
    private static final ColorRGBA GROUND_COLOR = new ColorRGBA(0.5f, 0.5f, 0.5f, 1.0f);

    /** Dark gray color for the perimeter walls. */
    private static final ColorRGBA WALL_COLOR = new ColorRGBA(0.4f, 0.4f, 0.4f, 1.0f);

    // ------------------------------------------------------------------ //
    //  Spawn point
    // ------------------------------------------------------------------ //

    /** Initial spawn position for the player — center of the map, slightly above ground. */
    public static final Vector3f SPAWN_POINT = new Vector3f(0f, 2f, 0f);

    // ------------------------------------------------------------------ //
    //  Runtime references
    // ------------------------------------------------------------------ //

    /** Parent node for all map geometry — makes cleanup straightforward. */
    private Node mapNode;

    private AmbientLight ambientLight;
    private DirectionalLight directionalLight;

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing MapState");

        mapNode = new Node("MapNode");
        BulletAppState bulletAppState = getState(BulletAppState.class);

        // -- Sky color -------------------------------------------------
        app.getViewPort().setBackgroundColor(SKY_COLOR.clone());

        // -- Ground plane (60×60 units, thin slab) ---------------------
        Node groundNode = new Node("GroundNode");
        Geometry ground = createGround(app);
        groundNode.attachChild(ground);
        addStaticPhysics(ground, bulletAppState);
        mapNode.attachChild(groundNode);

        // -- Perimeter walls -------------------------------------------
        Node wallsNode = new Node("WallsNode");

        Geometry northWall = createWall(app, "NorthWall",
                new Vector3f(GROUND_HALF_EXTENT, WALL_HEIGHT / 2f, WALL_THICKNESS / 2f),
                new Vector3f(0f, WALL_HEIGHT / 2f, -GROUND_HALF_EXTENT));
        Geometry southWall = createWall(app, "SouthWall",
                new Vector3f(GROUND_HALF_EXTENT, WALL_HEIGHT / 2f, WALL_THICKNESS / 2f),
                new Vector3f(0f, WALL_HEIGHT / 2f, GROUND_HALF_EXTENT));
        Geometry eastWall = createWall(app, "EastWall",
                new Vector3f(WALL_THICKNESS / 2f, WALL_HEIGHT / 2f, GROUND_HALF_EXTENT),
                new Vector3f(GROUND_HALF_EXTENT, WALL_HEIGHT / 2f, 0f));
        Geometry westWall = createWall(app, "WestWall",
                new Vector3f(WALL_THICKNESS / 2f, WALL_HEIGHT / 2f, GROUND_HALF_EXTENT),
                new Vector3f(-GROUND_HALF_EXTENT, WALL_HEIGHT / 2f, 0f));

        wallsNode.attachChild(northWall);
        wallsNode.attachChild(southWall);
        wallsNode.attachChild(eastWall);
        wallsNode.attachChild(westWall);

        addStaticPhysics(northWall, bulletAppState);
        addStaticPhysics(southWall, bulletAppState);
        addStaticPhysics(eastWall, bulletAppState);
        addStaticPhysics(westWall, bulletAppState);

        mapNode.attachChild(wallsNode);

        // -- Lighting --------------------------------------------------
        ambientLight = new AmbientLight();
        ambientLight.setColor(new ColorRGBA(0.4f, 0.4f, 0.4f, 1.0f));

        directionalLight = new DirectionalLight();
        directionalLight.setDirection(new Vector3f(-0.5f, -1f, -0.5f).normalizeLocal());
        directionalLight.setColor(ColorRGBA.White);

        // Attach everything to the scene
        Node rootNode = ((SimpleApplication) app).getRootNode();
        rootNode.attachChild(mapNode);
        rootNode.addLight(ambientLight);
        rootNode.addLight(directionalLight);

        LOG.info("MapState initialization complete — ground plane 60x60, 4 perimeter walls");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up MapState");

        // Explicitly remove all RigidBodyControls from physics space
        // (lesson from SPRINT-002-01 retro — cleanup must remove physics bodies)
        BulletAppState bulletAppState = getState(BulletAppState.class);
        if (bulletAppState != null) {
            removePhysicsControls(mapNode, bulletAppState);
        }

        Node rootNode = ((SimpleApplication) app).getRootNode();
        mapNode.removeFromParent();
        rootNode.removeLight(ambientLight);
        rootNode.removeLight(directionalLight);

        LOG.info("MapState cleanup complete");
    }

    @Override
    protected void onEnable() {
        // No action needed — geometry visibility is managed via attach/detach.
    }

    @Override
    protected void onDisable() {
        // No action needed.
    }

    // ------------------------------------------------------------------ //
    //  Factory helpers
    // ------------------------------------------------------------------ //

    /**
     * Creates the flat ground plane geometry.
     * Uses Unshaded material with a gray color (programmatic, no external files).
     */
    private Geometry createGround(Application app) {
        Box groundBox = new Box(GROUND_HALF_EXTENT, GROUND_HALF_THICKNESS, GROUND_HALF_EXTENT);
        Geometry ground = new Geometry("Ground", groundBox);

        Material mat = new Material(app.getAssetManager(),
                "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", GROUND_COLOR);

        ground.setMaterial(mat);
        // Position so the top face sits at Y = 0
        ground.setLocalTranslation(0f, -GROUND_HALF_THICKNESS, 0f);
        return ground;
    }

    /**
     * Creates a wall geometry with the given name, half-extents, and position.
     * Uses Unshaded material with a dark gray color (programmatic, no external files).
     *
     * @param app        the application (for asset manager access)
     * @param name       the name for the geometry
     * @param halfExtents half-extents of the wall box (x, y, z)
     * @param position   the world position of the wall center
     * @return the configured wall Geometry
     */
    private Geometry createWall(Application app, String name,
                                Vector3f halfExtents, Vector3f position) {
        Box wallBox = new Box(halfExtents.x, halfExtents.y, halfExtents.z);
        Geometry wall = new Geometry(name, wallBox);

        Material mat = new Material(app.getAssetManager(),
                "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", WALL_COLOR);

        wall.setMaterial(mat);
        wall.setLocalTranslation(position);
        return wall;
    }

    // ------------------------------------------------------------------ //
    //  Physics helpers
    // ------------------------------------------------------------------ //

    /**
     * Adds a static {@link RigidBodyControl} (mass=0) to the given geometry
     * and registers it with the physics space. This makes the geometry a
     * solid, immovable collision body (ADR-004 Decision 6).
     */
    private void addStaticPhysics(Geometry geom, BulletAppState bulletAppState) {
        RigidBodyControl physics = new RigidBodyControl(0f);
        geom.addControl(physics);
        bulletAppState.getPhysicsSpace().add(physics);
    }

    /**
     * Recursively removes all {@link RigidBodyControl} instances from the
     * given node and its children, unregistering them from the physics space.
     */
    private void removePhysicsControls(Node node, BulletAppState bulletAppState) {
        node.depthFirstTraversal(spatial -> {
            RigidBodyControl control = spatial.getControl(RigidBodyControl.class);
            if (control != null) {
                bulletAppState.getPhysicsSpace().remove(control);
                spatial.removeControl(control);
            }
        });
    }
}
