package com.fps.weapon;

import com.fps.character.BlockCharacterFactory;
import com.fps.enemy.EnemyBehaviorControl;
import com.fps.enemy.EnemyHealthControl;
import com.fps.inventory.InventoryState;
import com.fps.inventory.Item;
import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.audio.AudioData;
import com.jme3.audio.AudioNode;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.effect.ParticleEmitter;
import com.jme3.effect.ParticleMesh;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.texture.Image;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;

import java.nio.ByteBuffer;
import java.util.logging.Logger;

/**
 * Manages the active weapon lifecycle: firing, reloading, weapon switching,
 * 3D weapon model positioning, recoil animation, and reload animation.
 *
 * <p>Each frame, queries {@link InventoryState} for the active hotbar item.
 * If the active item is a {@link Weapon}, this state manages its fire/reload
 * input and update loop. If the active item is null or not a weapon, no weapon
 * is active.
 *
 * <p>Owns the {@code MAPPING_SHOOT} (left mouse button) and
 * {@code MAPPING_RELOAD} (R key) input mappings.
 *
 * <p>The 3D weapon model is created via {@link WeaponModelFactory} and
 * positioned relative to the camera every frame using the camera-following
 * Node pattern (KL-007). Recoil and reload animations are driven by
 * offset fields that lerp back to zero over time.
 *
 * <p>Migrates muzzle flash (ParticleEmitter) and gunshot sound (AudioNode)
 * from the former ShootingState. The muzzle flash follows the camera via a
 * camera-following Node pattern (KL-007).
 *
 * <p>When the player fires, a scene-graph raycast determines what was hit.
 * A {@link Ray} is cast from the camera position in the camera's forward
 * direction using {@code collideWith()} on the scene root. The closest hit
 * is examined: if the hit Geometry's parent chain contains a Node named
 * {@link BlockCharacterFactory#CHARACTER_NODE}, it is identified as an enemy
 * hit. Otherwise it is treated as world geometry. If the ray hits nothing,
 * a max-range point is calculated. Hit detection is extracted into
 * {@code performHitDetection()} for maintainability (REQ-014-17).
 *
 * <p>After hit detection, a visual tracer is spawned via
 * {@link TracerFactory#createTracer} from the weapon muzzle position to
 * the hit point (or max-range point). The tracer is attached to rootNode
 * on every fire event regardless of what was hit (REQ-014-16).
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-007-08: WeaponState queries InventoryState for active weapon</li>
 *   <li>REQ-007-09: Left-click fires with muzzle flash and sound</li>
 *   <li>REQ-007-10: R key reloads the active weapon</li>
 *   <li>REQ-007-11: Input mappings are public static final, cleaned up</li>
 *   <li>REQ-007-12: ShootingState replaced by WeaponState</li>
 *   <li>REQ-007-13: Registered in Main after InventoryState</li>
 *   <li>REQ-007-14: 3D handgun model with recoil and reload animation</li>
 *   <li>REQ-007-16: Weapon switching preserves ammo state</li>
 *   <li>REQ-014-01: Scene-graph raycast for hit detection</li>
 *   <li>REQ-014-02: Parent-chain traversal to CHARACTER_NODE for enemy identification</li>
 *   <li>REQ-014-16: Handle hit-nothing case with max-range point</li>
 *   <li>REQ-014-17: Extract hit detection into separate method</li>
 *   <li>REQ-014-18: Store hit result for subsequent damage and tracer tickets</li>
 *   <li>REQ-014-09: TracerControl lerps from muzzle to hit point</li>
 *   <li>REQ-014-10: Tracer uses Box geometry with Unshaded.j3md material</li>
 *   <li>REQ-014-11: TracerFactory creates tracer Spatial with TracerControl</li>
 *   <li>REQ-014-12: Tracer spawned on every fire event via TracerFactory</li>
 * </ul>
 */
public class WeaponState extends BaseAppState implements ActionListener {

    private static final Logger LOG = Logger.getLogger(WeaponState.class.getName());

    /** Named input mapping for the shoot action (left mouse button). */
    public static final String MAPPING_SHOOT = "Shoot";

    /** Named input mapping for the reload action (R key). */
    public static final String MAPPING_RELOAD = "Reload";

    /** Camera-forward offset for weapon model positioning. */
    public static final float WEAPON_FORWARD_OFFSET = 1.0f;

    /** Camera-downward offset for weapon model positioning. */
    public static final float WEAPON_DOWN_OFFSET = 0.5f;

    /** Camera-rightward offset for weapon model positioning. */
    public static final float WEAPON_RIGHT_OFFSET = 0.4f;

    /** Maximum range for the hitscan ray when nothing is hit (units). */
    public static final float MAX_RANGE = 200f;

    // -- Runtime references (set during initialize) --------------------
    private InputManager inputManager;
    private Camera cam;
    private Node rootNode;

    // -- Audio -----------------------------------------------------------
    private AudioNode shotSound;

    // -- Scene graph nodes ---------------------------------------------
    private Node flashNode;
    private ParticleEmitter emitter;
    private Node weaponModelNode;

    // -- Weapon tracking ------------------------------------------------
    private Weapon activeWeapon;

    /**
     * Returns the currently active weapon, or {@code null} if no weapon is active.
     * Used by HudState to display ammo count and reload status.
     */
    public Weapon getActiveWeapon() {
        return activeWeapon;
    }

    /**
     * Returns the hit point from the last shot, or {@code null} if no shot
     * has been fired. For enemy or world-geometry hits this is the contact
     * point; for misses this is the max-range point along the camera direction.
     */
    public Vector3f getLastHitPoint() {
        return lastHitPoint;
    }

    /**
     * Returns the enemy Node hit by the last shot, or {@code null} if the
     * last shot hit world geometry, hit nothing, or no shot has been fired.
     */
    public Node getLastHitEnemy() {
        return lastHitEnemy;
    }

    // -- Animation offsets ----------------------------------------------
    private float recoilOffset;
    private float reloadAnimOffset;

    // -- Last hit detection result (available for subsequent tickets) ----
    private Vector3f lastHitPoint;
    private Node lastHitEnemy;

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing WeaponState");

        inputManager = app.getInputManager();
        cam = app.getCamera();

        // -- Input mappings -----------------------------------------------
        inputManager.addMapping(MAPPING_SHOOT,
                new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addMapping(MAPPING_RELOAD,
                new KeyTrigger(KeyInput.KEY_R));
        inputManager.addListener(this, MAPPING_SHOOT, MAPPING_RELOAD);

        // -- Muzzle flash emitter (KL-013: programmatic 1x1 white pixel) --
        emitter = new ParticleEmitter("MuzzleFlash", ParticleMesh.Type.Triangle, 20);
        Material mat = new Material(app.getAssetManager(),
                "Common/MatDefs/Misc/Particle.j3md");
        ByteBuffer buf = BufferUtils.createByteBuffer(4);
        buf.put((byte) 0xFF).put((byte) 0xFF).put((byte) 0xFF).put((byte) 0xFF);
        buf.flip();
        Image img = new Image(Image.Format.RGBA8, 1, 1, buf, null, ColorSpace.sRGB);
        Texture2D tex = new Texture2D(img);
        mat.setTexture("Texture", tex);
        emitter.setMaterial(mat);
        emitter.setStartColor(new ColorRGBA(1f, 0.8f, 0.2f, 1f));
        emitter.setEndColor(new ColorRGBA(1f, 0.4f, 0f, 0f));
        emitter.setStartSize(0.3f);
        emitter.setEndSize(0.1f);
        emitter.setLowLife(0.05f);
        emitter.setHighLife(0.15f);
        emitter.getParticleInfluencer().setInitialVelocity(new Vector3f(0, 0, 3f));
        emitter.getParticleInfluencer().setVelocityVariation(0.5f);
        emitter.setGravity(0, 0, 0);
        emitter.setParticlesPerSec(0); // Manual burst only

        // -- Flash node (follows camera, KL-007) --------------------------
        flashNode = new Node("FlashNode");
        flashNode.attachChild(emitter);
        ((Node) app.getViewPort().getScenes().get(0)).attachChild(flashNode);

        // -- Gunshot sound (KL-008: Buffer mode, playInstance) -------------
        shotSound = new AudioNode(app.getAssetManager(),
                "Sounds/shot.wav", AudioData.DataType.Buffer);
        shotSound.setPositional(false);
        shotSound.setLooping(false);
        shotSound.setVolume(0.5f);

        // -- 3D weapon model (KL-020, KL-007) --------------------------------
        weaponModelNode = WeaponModelFactory.createHandgunModel(app.getAssetManager());
        rootNode = (Node) app.getViewPort().getScenes().get(0);
        rootNode.attachChild(weaponModelNode);

        // -- Initial weapon from inventory --------------------------------
        InventoryState inventoryState = getState(InventoryState.class);
        if (inventoryState != null) {
            Item activeItem = inventoryState.getInventory().getActiveItem();
            if (activeItem instanceof Weapon) {
                activeWeapon = (Weapon) activeItem;
            }
        }

        // Show weapon model only if there is an active weapon initially
        if (activeWeapon == null) {
            weaponModelNode.setCullHint(com.jme3.scene.Spatial.CullHint.Always);
        }

        LOG.info("WeaponState initialization complete — model, muzzle flash, sound, and input ready");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up WeaponState");

        // Remove input mappings and listener
        inputManager.removeListener(this);
        if (inputManager.hasMapping(MAPPING_SHOOT)) {
            inputManager.deleteMapping(MAPPING_SHOOT);
        }
        if (inputManager.hasMapping(MAPPING_RELOAD)) {
            inputManager.deleteMapping(MAPPING_RELOAD);
        }

        // Detach scene graph nodes
        flashNode.removeFromParent();
        weaponModelNode.removeFromParent();

        LOG.info("WeaponState cleanup complete");
    }

    @Override
    protected void onEnable() {
        // No action needed.
    }

    @Override
    protected void onDisable() {
        // No action needed.
    }

    @Override
    public void update(float tpf) {
        if (!isEnabled()) {
            return;
        }

        // -- Check for weapon switching -----------------------------------
        InventoryState inventoryState = getState(InventoryState.class);
        if (inventoryState != null) {
            Item activeItem = inventoryState.getInventory().getActiveItem();
            Weapon currentWeapon = null;
            if (activeItem instanceof Weapon) {
                currentWeapon = (Weapon) activeItem;
            }

            if (currentWeapon != activeWeapon) {
                // Weapon changed — unequip old, equip new
                if (activeWeapon != null) {
                    LOG.info("Unequipping weapon: " + activeWeapon.getName());
                }
                activeWeapon = currentWeapon;
                if (activeWeapon != null) {
                    LOG.info("Equipping weapon: " + activeWeapon.getName());
                    weaponModelNode.setCullHint(com.jme3.scene.Spatial.CullHint.Inherit);
                } else {
                    weaponModelNode.setCullHint(com.jme3.scene.Spatial.CullHint.Always);
                }
            }
        }

        // -- Update active weapon timers ----------------------------------
        if (activeWeapon != null) {
            activeWeapon.update(tpf);
        }

        // -- Animate recoil (recover toward 0) ----------------------------
        if (recoilOffset < 0) {
            recoilOffset += tpf * 0.5f;
            if (recoilOffset > 0) {
                recoilOffset = 0f;
            }
        }

        // -- Animate reload offset ----------------------------------------
        if (activeWeapon != null && activeWeapon.isReloading()) {
            reloadAnimOffset = -0.3f;
        } else if (reloadAnimOffset < 0) {
            reloadAnimOffset += tpf * 0.3f;
            if (reloadAnimOffset > 0) {
                reloadAnimOffset = 0f;
            }
        }

        // -- Position weapon model relative to camera (KL-007) ------------
        Vector3f weaponPos = cam.getLocation()
                .add(cam.getDirection().mult(WEAPON_FORWARD_OFFSET))
                .add(cam.getUp().mult(-WEAPON_DOWN_OFFSET))
                .add(cam.getLeft().mult(-WEAPON_RIGHT_OFFSET));
        // Apply recoil offset (backward along camera direction)
        weaponPos.addLocal(cam.getDirection().mult(recoilOffset));
        // Apply reload animation offset (downward)
        weaponPos.addLocal(cam.getUp().mult(reloadAnimOffset));
        weaponModelNode.setLocalTranslation(weaponPos);
        weaponModelNode.setLocalRotation(cam.getRotation());

        // -- Position flash node at barrel tip ----------------------------
        Vector3f flashPos = weaponPos.add(cam.getDirection().mult(0.6f));
        flashNode.setLocalTranslation(flashPos);
        flashNode.lookAt(flashPos.add(cam.getDirection()), cam.getUp());
    }

    // ------------------------------------------------------------------ //
    //  ActionListener — shoot and reload
    // ------------------------------------------------------------------ //

    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        if (!isPressed) {
            return;
        }

        if (MAPPING_SHOOT.equals(name)) {
            if (activeWeapon != null && activeWeapon.fire()) {
                emitter.emitAllParticles();
                shotSound.playInstance();
                recoilOffset = -0.05f;
                performHitDetection();
                spawnTracer();
            }
        } else if (MAPPING_RELOAD.equals(name)) {
            if (activeWeapon != null) {
                activeWeapon.startReload();
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  Hit detection (scene-graph raycast)
    // ------------------------------------------------------------------ //

    /**
     * Performs hitscan hit detection by casting a scene-graph ray from the
     * camera position in the camera's forward direction. Uses
     * {@code collideWith()} on {@code rootNode} with {@link CollisionResults}.
     *
     * <p>The closest collision is examined. The parent chain of the hit
     * Geometry is traversed via {@code getParent()} looking for a Node named
     * {@link BlockCharacterFactory#CHARACTER_NODE}. If found, the hit is an
     * enemy hit and the enemy Node is stored. Otherwise the hit is on world
     * geometry. If no collision occurs, a max-range point is calculated at
     * {@code cam.getLocation() + cam.getDirection() * MAX_RANGE}.
     *
     * <p>Results are stored in {@link #lastHitPoint} and
     * {@link #lastHitEnemy} for use by subsequent tickets (damage, tracers).
     */
    private void performHitDetection() {
        Ray ray = new Ray(cam.getLocation(), cam.getDirection());
        CollisionResults results = new CollisionResults();
        rootNode.collideWith(ray, results);

        if (results.size() > 0) {
            CollisionResult closest = results.getClosestCollision();
            lastHitPoint = closest.getContactPoint();

            // Walk up the parent chain to find an enemy CHARACTER_NODE
            lastHitEnemy = findCharacterAncestor(closest.getGeometry());

            if (lastHitEnemy != null) {
                LOG.info("Hit enemy at " + lastHitPoint);
                // Deal damage to the enemy (ADR-010 Decision 4: direct control lookup)
                EnemyHealthControl healthControl =
                        lastHitEnemy.getControl(EnemyHealthControl.class);
                if (healthControl != null) {
                    healthControl.takeDamage(EnemyHealthControl.DAMAGE_PER_SHOT);
                }
                // Alert enemy to player presence (ADR-010 Decision 7: aggro-on-hit)
                EnemyBehaviorControl behaviorControl =
                        lastHitEnemy.getControl(EnemyBehaviorControl.class);
                if (behaviorControl != null) {
                    behaviorControl.alertToPlayer();
                }
            } else {
                LOG.info("Hit world geometry at " + lastHitPoint);
            }
        } else {
            // No collision — calculate max-range point
            lastHitPoint = cam.getLocation().add(
                    cam.getDirection().mult(MAX_RANGE));
            lastHitEnemy = null;
            LOG.info("Hit nothing — max range point at " + lastHitPoint);
        }
    }

    /**
     * Traverses the parent chain of the given Spatial looking for a Node
     * named {@link BlockCharacterFactory#CHARACTER_NODE}.
     *
     * @param spatial the starting Spatial (typically the hit Geometry)
     * @return the ancestor Node named CHARACTER_NODE, or {@code null} if
     *         no such ancestor exists
     */
    private Node findCharacterAncestor(Spatial spatial) {
        Spatial current = spatial;
        while (current != null) {
            if (current instanceof Node
                    && BlockCharacterFactory.CHARACTER_NODE.equals(current.getName())) {
                return (Node) current;
            }
            current = current.getParent();
        }
        return null;
    }

    // ------------------------------------------------------------------ //
    //  Tracer spawning
    // ------------------------------------------------------------------ //

    /**
     * Spawns a visual tracer from the weapon muzzle position to the last hit
     * point. Called on every fire event regardless of what was hit (enemy,
     * world geometry, or nothing) per REQ-014-16.
     *
     * <p>The muzzle position is calculated using the same camera-relative
     * offsets as the weapon model positioning (KL-007). The tracer is created
     * via {@link TracerFactory#createTracer} and attached to rootNode.
     */
    private void spawnTracer() {
        if (lastHitPoint == null) {
            return;
        }

        // Muzzle position: camera + forward/right/down offsets (same as weapon model)
        Vector3f muzzlePos = cam.getLocation()
                .add(cam.getDirection().mult(WEAPON_FORWARD_OFFSET))
                .add(cam.getUp().mult(-WEAPON_DOWN_OFFSET))
                .add(cam.getLeft().mult(-WEAPON_RIGHT_OFFSET));

        Spatial tracer = TracerFactory.createTracer(
                getApplication().getAssetManager(), muzzlePos, lastHitPoint);
        rootNode.attachChild(tracer);
    }
}
