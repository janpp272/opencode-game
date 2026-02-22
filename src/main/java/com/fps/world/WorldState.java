package com.fps.world;

import com.jme3.app.Application;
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
 * Sets up the visible 3D world: a flat ground plane, ambient and directional
 * lighting, sky color, and placeholder objects for spatial reference.
 *
 * <p>This AppState should be registered before any player-related states so
 * that the world is fully initialized before the player spawns.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-002-01: Flat ground plane with placeholder visuals</li>
 *   <li>REQ-002-02: Ground plane ≥ 100×100 units</li>
 *   <li>REQ-002-11: Ambient lighting (P2)</li>
 *   <li>REQ-002-13: Sky color (P3)</li>
 *   <li>REQ-002-14: Placeholder objects (P3)</li>
 * </ul>
 */
public class WorldState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(WorldState.class.getName());

    /** Half-extent of the ground plane along X and Z (full extent = 2× this value). */
    private static final float GROUND_HALF_EXTENT = 100f;

    /** Half-thickness of the ground plane slab along Y. */
    private static final float GROUND_HALF_THICKNESS = 0.1f;

    /** Light blue sky color used as viewport background. */
    private static final ColorRGBA SKY_COLOR = new ColorRGBA(0.5f, 0.7f, 1.0f, 1.0f);

    /** Parent node for all world geometry — makes cleanup straightforward. */
    private Node worldNode;

    private AmbientLight ambientLight;
    private DirectionalLight directionalLight;

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing WorldState");

        worldNode = new Node("WorldNode");

        // -- Sky color -------------------------------------------------
        app.getViewPort().setBackgroundColor(SKY_COLOR.clone());

        // -- Ground plane (200×200 units, thin slab) -------------------
        Geometry ground = createGround(app);
        worldNode.attachChild(ground);

        // Add physics collision to the ground so the player cannot fall through.
        // RigidBodyControl with mass=0 creates a static, immovable physics body.
        // The collision shape is auto-generated from the geometry's mesh (ADR-004).
        RigidBodyControl groundPhysics = new RigidBodyControl(0f);
        ground.addControl(groundPhysics);
        BulletAppState bulletAppState = getState(BulletAppState.class);
        bulletAppState.getPhysicsSpace().add(groundPhysics);

        // -- Placeholder objects ---------------------------------------
        Geometry redPillar = createPlaceholder(app, "RedPillar",
                ColorRGBA.Red, new Vector3f(10f, 1f, 10f));
        Geometry greenPillar = createPlaceholder(app, "GreenPillar",
                ColorRGBA.Green, new Vector3f(-15f, 1f, -8f));
        Geometry bluePillar = createPlaceholder(app, "BluePillar",
                ColorRGBA.Blue, new Vector3f(5f, 1f, -20f));
        worldNode.attachChild(redPillar);
        worldNode.attachChild(greenPillar);
        worldNode.attachChild(bluePillar);

        // Add physics collision to placeholders so the player cannot walk through them
        addStaticPhysics(redPillar, bulletAppState);
        addStaticPhysics(greenPillar, bulletAppState);
        addStaticPhysics(bluePillar, bulletAppState);

        // -- Lighting --------------------------------------------------
        ambientLight = new AmbientLight();
        ambientLight.setColor(new ColorRGBA(0.4f, 0.4f, 0.4f, 1.0f));

        directionalLight = new DirectionalLight();
        directionalLight.setDirection(new Vector3f(-0.5f, -1f, -0.5f).normalizeLocal());
        directionalLight.setColor(ColorRGBA.White);

        // Attach everything to the scene
        Node rootNode = ((com.jme3.app.SimpleApplication) app).getRootNode();
        rootNode.attachChild(worldNode);
        rootNode.addLight(ambientLight);
        rootNode.addLight(directionalLight);

        LOG.info("WorldState initialization complete");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up WorldState");

        Node rootNode = ((com.jme3.app.SimpleApplication) app).getRootNode();
        worldNode.removeFromParent();
        rootNode.removeLight(ambientLight);
        rootNode.removeLight(directionalLight);

        LOG.info("WorldState cleanup complete");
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
     */
    private Geometry createGround(Application app) {
        Box groundBox = new Box(GROUND_HALF_EXTENT, GROUND_HALF_THICKNESS, GROUND_HALF_EXTENT);
        Geometry ground = new Geometry("Ground", groundBox);

        Material mat = new Material(app.getAssetManager(),
                "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", new ColorRGBA(0.45f, 0.55f, 0.35f, 1.0f)); // muted green
        mat.setColor("Ambient", new ColorRGBA(0.45f, 0.55f, 0.35f, 1.0f));

        ground.setMaterial(mat);
        // Position so the top face sits at Y = 0
        ground.setLocalTranslation(0f, -GROUND_HALF_THICKNESS, 0f);
        return ground;
    }

    /**
     * Creates a placeholder pillar (Box 1×2×1) at the given position.
     */
    private Geometry createPlaceholder(Application app, String name,
                                       ColorRGBA color, Vector3f position) {
        Box box = new Box(0.5f, 1f, 0.5f);
        Geometry geom = new Geometry(name, box);

        Material mat = new Material(app.getAssetManager(),
                "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", color);
        mat.setColor("Ambient", color);

        geom.setMaterial(mat);
        geom.setLocalTranslation(position);
        return geom;
    }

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
}
