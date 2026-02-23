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
import com.jme3.math.Quaternion;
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
 *   ├── WallsNode
 *   │   ├── NorthWall (Geometry)
 *   │   ├── SouthWall (Geometry)
 *   │   ├── EastWall (Geometry)
 *   │   └── WestWall (Geometry)
 *   ├── BuildingNode
 *   │   ├── BuildingFloor (Geometry)
 *   │   ├── BuildingRoof (Geometry)
 *   │   ├── BuildingWallSouth (Geometry)
 *   │   ├── BuildingWallEast (Geometry)
 *   │   ├── BuildingWallWest (Geometry)
 *   │   ├── BuildingDoorwayLeft (Geometry)
 *   │   ├── BuildingDoorwayRight (Geometry)
 *   │   └── BuildingDoorwayLintel (Geometry)
 *   └── ObstaclesNode
 *       ├── FreestandingWall (Geometry)
 *       ├── CrateSmall (Geometry)
 *       ├── CrateLarge (Geometry)
 *       └── Ramp (Geometry)
 * </pre>
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-005-01: Outdoor map with ground plane</li>
 *   <li>REQ-005-02: Perimeter walls enclosing ~60×60 unit area</li>
 *   <li>REQ-005-03: Building with enterable doorway</li>
 *   <li>REQ-005-04: Obstacles — freestanding walls, crates, and ramp</li>
 *   <li>REQ-005-05: RigidBodyControl for static geometry collision</li>
 *   <li>REQ-005-06: Programmatic materials only (no external file loading)</li>
 *   <li>REQ-005-07: Modular Node hierarchy (MapNode → GroundNode, WallsNode, BuildingNode, ObstaclesNode)</li>
 *   <li>REQ-005-08: SPAWN_POINT constant for player positioning</li>
 *   <li>REQ-005-09: Outdoor lighting — directional sunlight and ambient fill light</li>
 *   <li>REQ-005-10: Visual differentiation — distinct colors per element type</li>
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

    /** Warm white sunlight color for the directional light. */
    static final ColorRGBA SUNLIGHT_COLOR = new ColorRGBA(1.0f, 0.95f, 0.85f, 1.0f);

    /** Low-intensity ambient light color to fill shadows without washing out. */
    static final ColorRGBA AMBIENT_LIGHT_COLOR = new ColorRGBA(0.3f, 0.3f, 0.35f, 1.0f);

    /** Gray color for the ground plane. */
    static final ColorRGBA GROUND_COLOR = new ColorRGBA(0.45f, 0.50f, 0.42f, 1.0f);

    /** Light gray color for the perimeter walls. */
    static final ColorRGBA WALL_COLOR = new ColorRGBA(0.75f, 0.73f, 0.70f, 1.0f);

    /** Warm beige/tan color for building walls. */
    static final ColorRGBA BUILDING_WALL_COLOR = new ColorRGBA(0.76f, 0.70f, 0.58f, 1.0f);

    /** Darker brown color for the building roof. */
    static final ColorRGBA BUILDING_ROOF_COLOR = new ColorRGBA(0.45f, 0.32f, 0.22f, 1.0f);

    /** Lighter gray for the building floor. */
    static final ColorRGBA BUILDING_FLOOR_COLOR = new ColorRGBA(0.6f, 0.6f, 0.55f, 1.0f);

    /** Brown color for crates. */
    static final ColorRGBA CRATE_COLOR = new ColorRGBA(0.55f, 0.35f, 0.15f, 1.0f);

    /** Medium gray-blue color for freestanding obstacle walls — distinct from perimeter walls. */
    static final ColorRGBA OBSTACLE_WALL_COLOR = new ColorRGBA(0.50f, 0.52f, 0.56f, 1.0f);

    /** Dark charcoal color for the ramp — distinct from ground and walls. */
    static final ColorRGBA RAMP_COLOR = new ColorRGBA(0.35f, 0.35f, 0.38f, 1.0f);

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

        // -- Building with enterable doorway ---------------------------
        Node buildingNode = createBuilding(app, bulletAppState);
        mapNode.attachChild(buildingNode);

        // -- Obstacles (walls, crates, ramp) ---------------------------
        Node obstaclesNode = createObstacles(app, bulletAppState);
        mapNode.attachChild(obstaclesNode);

        // -- Lighting --------------------------------------------------
        ambientLight = new AmbientLight();
        ambientLight.setColor(AMBIENT_LIGHT_COLOR);

        directionalLight = new DirectionalLight();
        directionalLight.setDirection(new Vector3f(-0.5f, -1f, -0.5f).normalizeLocal());
        directionalLight.setColor(SUNLIGHT_COLOR);

        // Attach everything to the scene
        Node rootNode = ((SimpleApplication) app).getRootNode();
        rootNode.attachChild(mapNode);
        rootNode.addLight(ambientLight);
        rootNode.addLight(directionalLight);

        LOG.info("MapState initialization complete — ground plane 60x60, 4 perimeter walls, building, obstacles");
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
     * Uses Lighting material with a green-gray color (programmatic, no external files).
     */
    private Geometry createGround(Application app) {
        Box groundBox = new Box(GROUND_HALF_EXTENT, GROUND_HALF_THICKNESS, GROUND_HALF_EXTENT);
        Geometry ground = new Geometry("Ground", groundBox);

        Material mat = createLightingMaterial(app, GROUND_COLOR);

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

        Material mat = createLightingMaterial(app, WALL_COLOR);

        wall.setMaterial(mat);
        wall.setLocalTranslation(position);
        return wall;
    }

    // ------------------------------------------------------------------ //
    //  Building factory
    // ------------------------------------------------------------------ //

    /**
     * Building dimensions — ~10×8 unit footprint, walls ~3 units tall.
     * The building is positioned offset from center to avoid the spawn point.
     */
    private static final float BUILDING_WIDTH = 10f;   // X extent
    private static final float BUILDING_DEPTH = 8f;    // Z extent
    private static final float BUILDING_WALL_HEIGHT = 3f;
    private static final float BUILDING_WALL_THICKNESS = 0.3f;
    private static final float BUILDING_FLOOR_THICKNESS = 0.1f;

    /** Doorway dimensions — must exceed player capsule (0.8 wide × 1.8 tall). */
    private static final float DOORWAY_WIDTH = 1.5f;
    private static final float DOORWAY_HEIGHT = 2.5f;

    /** Building center position — offset from map center to avoid spawn point. */
    private static final Vector3f BUILDING_POSITION = new Vector3f(15f, 0f, -10f);

    /**
     * Creates a building Node with walls, a floor, a roof, and a doorway
     * opening on the front (north-facing, -Z) wall. The doorway is formed by
     * splitting the front wall into two side segments and a lintel above the
     * opening — the gap between them is the enterable doorway.
     *
     * <p>Scene graph structure:
     * <pre>
     *   BuildingNode
     *   ├── BuildingFloor (Geometry)
     *   ├── BuildingRoof (Geometry)
     *   ├── BuildingWallSouth (Geometry)
     *   ├── BuildingWallEast (Geometry)
     *   ├── BuildingWallWest (Geometry)
     *   ├── BuildingDoorwayLeft (Geometry)
     *   ├── BuildingDoorwayRight (Geometry)
     *   └── BuildingDoorwayLintel (Geometry)
     * </pre>
     *
     * @param app            the application (for asset manager access)
     * @param bulletAppState the physics state for registering collision bodies
     * @return the configured BuildingNode
     */
    private Node createBuilding(Application app, BulletAppState bulletAppState) {
        Node buildingNode = new Node("BuildingNode");

        float halfWidth = BUILDING_WIDTH / 2f;
        float halfDepth = BUILDING_DEPTH / 2f;
        float halfWallHeight = BUILDING_WALL_HEIGHT / 2f;
        float halfThick = BUILDING_WALL_THICKNESS / 2f;
        float halfFloorThick = BUILDING_FLOOR_THICKNESS / 2f;

        // -- Floor (sits on the ground plane at Y=0) -------------------
        Geometry floor = createBuildingBox(app, "BuildingFloor",
                new Vector3f(halfWidth, halfFloorThick, halfDepth),
                new Vector3f(0f, halfFloorThick, 0f),
                BUILDING_FLOOR_COLOR);
        buildingNode.attachChild(floor);
        addStaticPhysics(floor, bulletAppState);

        // -- Roof (sits on top of walls) -------------------------------
        Geometry roof = createBuildingBox(app, "BuildingRoof",
                new Vector3f(halfWidth, halfFloorThick, halfDepth),
                new Vector3f(0f, BUILDING_WALL_HEIGHT + halfFloorThick, 0f),
                BUILDING_ROOF_COLOR);
        buildingNode.attachChild(roof);
        addStaticPhysics(roof, bulletAppState);

        // -- Back wall (south side, +Z) — solid, no doorway ------------
        Geometry wallSouth = createBuildingBox(app, "BuildingWallSouth",
                new Vector3f(halfWidth, halfWallHeight, halfThick),
                new Vector3f(0f, halfWallHeight, halfDepth - halfThick),
                BUILDING_WALL_COLOR);
        buildingNode.attachChild(wallSouth);
        addStaticPhysics(wallSouth, bulletAppState);

        // -- East wall (+X side) — solid --------------------------------
        Geometry wallEast = createBuildingBox(app, "BuildingWallEast",
                new Vector3f(halfThick, halfWallHeight, halfDepth),
                new Vector3f(halfWidth - halfThick, halfWallHeight, 0f),
                BUILDING_WALL_COLOR);
        buildingNode.attachChild(wallEast);
        addStaticPhysics(wallEast, bulletAppState);

        // -- West wall (-X side) — solid --------------------------------
        Geometry wallWest = createBuildingBox(app, "BuildingWallWest",
                new Vector3f(halfThick, halfWallHeight, halfDepth),
                new Vector3f(-halfWidth + halfThick, halfWallHeight, 0f),
                BUILDING_WALL_COLOR);
        buildingNode.attachChild(wallWest);
        addStaticPhysics(wallWest, bulletAppState);

        // -- Front wall (north side, -Z) with doorway ------------------
        // The doorway is centered in the front wall. The wall is split
        // into a left segment, a right segment, and a lintel above the
        // doorway opening. The gap between left and right segments at
        // ground level IS the doorway.
        //
        // Front wall spans X from -halfWidth to +halfWidth at Z = -halfDepth.
        // Doorway gap: from -DOORWAY_WIDTH/2 to +DOORWAY_WIDTH/2 in X,
        //              from Y=0 to Y=DOORWAY_HEIGHT.
        float halfDoorway = DOORWAY_WIDTH / 2f;
        float sideSegWidth = halfWidth - halfDoorway;
        float sideSegHalfWidth = sideSegWidth / 2f;

        // Left segment of doorway wall (negative X side)
        Geometry doorLeft = createBuildingBox(app, "BuildingDoorwayLeft",
                new Vector3f(sideSegHalfWidth, halfWallHeight, halfThick),
                new Vector3f(-halfWidth + sideSegHalfWidth, halfWallHeight,
                        -halfDepth + halfThick),
                BUILDING_WALL_COLOR);
        buildingNode.attachChild(doorLeft);
        addStaticPhysics(doorLeft, bulletAppState);

        // Right segment of doorway wall (positive X side)
        Geometry doorRight = createBuildingBox(app, "BuildingDoorwayRight",
                new Vector3f(sideSegHalfWidth, halfWallHeight, halfThick),
                new Vector3f(halfWidth - sideSegHalfWidth, halfWallHeight,
                        -halfDepth + halfThick),
                BUILDING_WALL_COLOR);
        buildingNode.attachChild(doorRight);
        addStaticPhysics(doorRight, bulletAppState);

        // Lintel above the doorway (fills the gap above the opening)
        float lintelHeight = BUILDING_WALL_HEIGHT - DOORWAY_HEIGHT;
        float lintelHalfHeight = lintelHeight / 2f;
        Geometry lintel = createBuildingBox(app, "BuildingDoorwayLintel",
                new Vector3f(halfDoorway, lintelHalfHeight, halfThick),
                new Vector3f(0f, DOORWAY_HEIGHT + lintelHalfHeight,
                        -halfDepth + halfThick),
                BUILDING_WALL_COLOR);
        buildingNode.attachChild(lintel);
        addStaticPhysics(lintel, bulletAppState);

        // Position the entire building at the desired location
        buildingNode.setLocalTranslation(BUILDING_POSITION);

        LOG.info("Building created at " + BUILDING_POSITION
                + " — " + BUILDING_WIDTH + "x" + BUILDING_DEPTH
                + " footprint, doorway " + DOORWAY_WIDTH + "x" + DOORWAY_HEIGHT);
        return buildingNode;
    }

    /**
     * Creates a box geometry for the building with the given name, dimensions,
     * position (local to building node), and color.
     */
    private Geometry createBuildingBox(Application app, String name,
                                       Vector3f halfExtents, Vector3f position,
                                       ColorRGBA color) {
        Box box = new Box(halfExtents.x, halfExtents.y, halfExtents.z);
        Geometry geom = new Geometry(name, box);

        Material mat = createLightingMaterial(app, color);

        geom.setMaterial(mat);
        geom.setLocalTranslation(position);
        return geom;
    }

    // ------------------------------------------------------------------ //
    //  Obstacle factory
    // ------------------------------------------------------------------ //

    /**
     * Creates the obstacles Node containing freestanding walls, crates, and a
     * ramp. All geometry is built in local space and the parent Node is
     * positioned at the origin (obstacles use absolute map coordinates).
     *
     * <p>Scene graph structure:
     * <pre>
     *   ObstaclesNode
     *   ├── FreestandingWall (Geometry)
     *   ├── CrateSmall (Geometry)
     *   ├── CrateLarge (Geometry)
     *   └── Ramp (Geometry)
     * </pre>
     *
     * @param app            the application (for asset manager access)
     * @param bulletAppState the physics state for registering collision bodies
     * @return the configured ObstaclesNode
     */
    private Node createObstacles(Application app, BulletAppState bulletAppState) {
        Node obstaclesNode = new Node("ObstaclesNode");

        // -- Freestanding wall (partial cover) -------------------------
        // ~4 units wide × 2 units tall × 0.3 units thick
        // Positioned in the open area, not connected to perimeter or building
        Geometry freestandingWall = createObstacleBox(app, "FreestandingWall",
                new Vector3f(2f, 1f, 0.15f),
                new Vector3f(-5f, 1f, 5f),
                OBSTACLE_WALL_COLOR);
        obstaclesNode.attachChild(freestandingWall);
        addStaticPhysics(freestandingWall, bulletAppState);

        // -- Small crate (1×1×1) ---------------------------------------
        // Near the building for tactical cover
        Geometry crateSmall = createObstacleBox(app, "CrateSmall",
                new Vector3f(0.5f, 0.5f, 0.5f),
                new Vector3f(10f, 0.5f, -5f),
                CRATE_COLOR);
        obstaclesNode.attachChild(crateSmall);
        addStaticPhysics(crateSmall, bulletAppState);

        // -- Large crate (1.5×1.5×1.5) ---------------------------------
        // Near the freestanding wall for combined cover
        Geometry crateLarge = createObstacleBox(app, "CrateLarge",
                new Vector3f(0.75f, 0.75f, 0.75f),
                new Vector3f(-8f, 0.75f, 8f),
                CRATE_COLOR);
        obstaclesNode.attachChild(crateLarge);
        addStaticPhysics(crateLarge, bulletAppState);

        // -- Ramp (inclined surface for elevation change) ---------------
        // A box rotated around X axis to create an inclined plane.
        // Angle of ~30° — well under the 45° limit for BetterCharacterControl.
        // The ramp is 4 units long, 2 units wide, 0.2 units thick.
        Geometry ramp = createRamp(app);
        obstaclesNode.attachChild(ramp);
        addStaticPhysics(ramp, bulletAppState);

        LOG.info("Obstacles created — 1 freestanding wall, 2 crates, 1 ramp");
        return obstaclesNode;
    }

    /**
     * Creates a box geometry for an obstacle with the given name, dimensions,
     * position, and color. Follows the same pattern as
     * {@link #createBuildingBox(Application, String, Vector3f, Vector3f, ColorRGBA)}.
     *
     * @param app        the application (for asset manager access)
     * @param name       the name for the geometry
     * @param halfExtents half-extents of the box (x, y, z)
     * @param position   the world position of the box center
     * @param color      the material color
     * @return the configured obstacle Geometry
     */
    private Geometry createObstacleBox(Application app, String name,
                                       Vector3f halfExtents, Vector3f position,
                                       ColorRGBA color) {
        Box box = new Box(halfExtents.x, halfExtents.y, halfExtents.z);
        Geometry geom = new Geometry(name, box);

        Material mat = createLightingMaterial(app, color);

        geom.setMaterial(mat);
        geom.setLocalTranslation(position);
        return geom;
    }

    /**
     * Creates a ramp geometry — an inclined box that the player can walk up
     * to reach a higher elevation. The ramp is rotated ~30° around the X axis,
     * which is within the 45° limit for {@code BetterCharacterControl} slope
     * walking compatibility.
     *
     * <p>The ramp is 4 units long, 2 units wide, and 0.2 units thick. It is
     * positioned in the open area of the map at (5, 0, 10).
     *
     * @param app the application (for asset manager access)
     * @return the configured ramp Geometry
     */
    private Geometry createRamp(Application app) {
        // Ramp dimensions: 2 units half-length, 1 unit half-width, 0.1 unit half-thickness
        Box rampBox = new Box(1f, 0.1f, 2f);
        Geometry ramp = new Geometry("Ramp", rampBox);

        Material mat = createLightingMaterial(app, RAMP_COLOR);
        ramp.setMaterial(mat);

        // Rotate ~30° around the X axis to create the incline
        // sin(30°) = 0.5, so a 4-unit-long ramp rises ~2 units at the high end
        float angleRad = (float) Math.toRadians(30);
        Quaternion rotation = new Quaternion();
        rotation.fromAngleAxis(angleRad, Vector3f.UNIT_X);
        ramp.setLocalRotation(rotation);

        // Position the ramp so the low end rests on the ground.
        // With 30° rotation and 2-unit half-length along Z:
        //   vertical offset of center = sin(30°) * 2 = 1.0
        //   horizontal offset of center along Z = cos(30°) * 2 ≈ 1.73
        // Place center so that the low end touches the ground plane (Y=0).
        float rampHalfLength = 2f;
        float centerY = (float) (Math.sin(Math.toRadians(30)) * rampHalfLength);
        ramp.setLocalTranslation(5f, centerY, 10f);

        return ramp;
    }

    // ------------------------------------------------------------------ //
    //  Material factory
    // ------------------------------------------------------------------ //

    /**
     * Creates a {@code Lighting.j3md} material with the given diffuse color.
     * Lighting materials respond to directional and ambient lights, providing
     * depth-distinguishable shading on 3D geometry — faces angled toward the
     * light appear brighter, while faces away appear darker.
     *
     * <p>This method sets {@code UseMaterialColors = true} and configures both
     * the {@code Diffuse} and {@code Ambient} parameters so the material
     * responds to both {@link DirectionalLight} and {@link AmbientLight}.
     *
     * @param app   the application (for asset manager access)
     * @param color the diffuse color for the material
     * @return the configured Lighting material
     */
    private Material createLightingMaterial(Application app, ColorRGBA color) {
        Material mat = new Material(app.getAssetManager(),
                "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", color);
        mat.setColor("Ambient", color);
        return mat;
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
