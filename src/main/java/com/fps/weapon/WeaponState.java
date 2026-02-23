package com.fps.weapon;

import com.fps.inventory.InventoryState;
import com.fps.inventory.Item;
import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.audio.AudioData;
import com.jme3.audio.AudioNode;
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
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.texture.Image;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;

import java.nio.ByteBuffer;
import java.util.logging.Logger;

/**
 * Manages the active weapon lifecycle: firing, reloading, and weapon switching.
 *
 * <p>Each frame, queries {@link InventoryState} for the active hotbar item.
 * If the active item is a {@link Weapon}, this state manages its fire/reload
 * input and update loop. If the active item is null or not a weapon, no weapon
 * is active.
 *
 * <p>Owns the {@code MAPPING_SHOOT} (left mouse button) and
 * {@code MAPPING_RELOAD} (R key) input mappings.
 *
 * <p>Migrates muzzle flash (ParticleEmitter) and gunshot sound (AudioNode)
 * from the former ShootingState. The muzzle flash follows the camera via a
 * camera-following Node pattern (KL-007).
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-007-08: WeaponState queries InventoryState for active weapon</li>
 *   <li>REQ-007-09: Left-click fires with muzzle flash and sound</li>
 *   <li>REQ-007-10: R key reloads the active weapon</li>
 *   <li>REQ-007-11: Input mappings are public static final, cleaned up</li>
 *   <li>REQ-007-12: ShootingState replaced by WeaponState</li>
 *   <li>REQ-007-13: Registered in Main after InventoryState</li>
 *   <li>REQ-007-16: Weapon switching preserves ammo state</li>
 * </ul>
 */
public class WeaponState extends BaseAppState implements ActionListener {

    private static final Logger LOG = Logger.getLogger(WeaponState.class.getName());

    /** Named input mapping for the shoot action (left mouse button). */
    public static final String MAPPING_SHOOT = "Shoot";

    /** Named input mapping for the reload action (R key). */
    public static final String MAPPING_RELOAD = "Reload";

    // -- Runtime references (set during initialize) --------------------
    private InputManager inputManager;
    private Camera cam;

    // -- Audio -----------------------------------------------------------
    private AudioNode shotSound;

    // -- Scene graph nodes ---------------------------------------------
    private Node flashNode;
    private ParticleEmitter emitter;

    // -- Weapon tracking ------------------------------------------------
    private Weapon activeWeapon;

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

        // -- Initial weapon from inventory --------------------------------
        InventoryState inventoryState = getState(InventoryState.class);
        if (inventoryState != null) {
            Item activeItem = inventoryState.getInventory().getActiveItem();
            if (activeItem instanceof Weapon) {
                activeWeapon = (Weapon) activeItem;
            }
        }

        LOG.info("WeaponState initialization complete — muzzle flash, sound, and input ready");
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

        // Detach flash node from the scene graph
        flashNode.removeFromParent();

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
                }
            }
        }

        // -- Update active weapon timers ----------------------------------
        if (activeWeapon != null) {
            activeWeapon.update(tpf);
        }

        // -- Position flash node relative to camera (KL-007) --------------
        Vector3f flashPos = cam.getLocation()
                .add(cam.getDirection().mult(1.5f))
                .add(cam.getUp().mult(-0.3f))
                .add(cam.getLeft().mult(-0.4f));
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
            }
        } else if (MAPPING_RELOAD.equals(name)) {
            if (activeWeapon != null) {
                activeWeapon.startReload();
            }
        }
    }
}
