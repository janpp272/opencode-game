package com.fps.shooting;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.audio.AudioData;
import com.jme3.audio.AudioNode;
import com.jme3.effect.ParticleEmitter;
import com.jme3.effect.ParticleMesh;
import com.jme3.input.InputManager;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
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
 * Handles the shooting mechanic: left mouse button triggers a muzzle flash
 * and plays a placeholder shooting sound effect.
 *
 * <p>This AppState creates a {@link ParticleEmitter} for a brief, bright
 * muzzle flash effect. The emitter is created once during initialization and
 * reused for every shot via {@link ParticleEmitter#emitAllParticles()}, avoiding
 * garbage-collection pressure from repeated instantiation.
 *
 * <p>The flash is attached to a camera-following {@link Node} that is
 * repositioned every frame to stay slightly in front of and below the player's
 * viewpoint, regardless of look direction.
 *
 * <p>A cooldown timer limits the fire rate to approximately 10 shots per second.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-003-01: Left-click fires (input mapping)</li>
 *   <li>REQ-003-02: Visual feedback (muzzle flash)</li>
 *   <li>REQ-003-03: Brief flash effect (&lt; 0.5 s)</li>
 *   <li>REQ-003-04: No visual artifacts after flash ends</li>
 *   <li>REQ-003-05: Flash follows camera direction</li>
 *   <li>REQ-003-06: Emitter reuse (no per-click instantiation)</li>
 *   <li>REQ-003-07: Fire-rate cooldown (~10 shots/sec)</li>
 *   <li>REQ-003-08: Placeholder shooting sound effect (audio feedback)</li>
 *   <li>REQ-003-09: Registration in Main after PlayerControlState</li>
 * </ul>
 */
public class ShootingState extends BaseAppState implements ActionListener {

    private static final Logger LOG = Logger.getLogger(ShootingState.class.getName());

    /** Named input mapping for the shoot action. */
    public static final String MAPPING_SHOOT = "Shoot";

    /**
     * Minimum time in seconds between consecutive shots.
     * At 0.1 s this allows approximately 10 shots per second.
     */
    public static final float SHOOT_COOLDOWN = 0.1f;

    // -- Runtime references (set during initialize) --------------------
    private InputManager inputManager;
    private Camera cam;

    // -- Audio -----------------------------------------------------------
    private AudioNode shotSound;

    // -- Scene graph nodes ---------------------------------------------
    private Node flashNode;
    private ParticleEmitter emitter;

    // -- Cooldown tracking ---------------------------------------------
    private float timeSinceLastShot;

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing ShootingState");

        inputManager = app.getInputManager();
        cam = app.getCamera();

        // -- Input mapping ------------------------------------------------
        inputManager.addMapping(MAPPING_SHOOT,
                new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addListener(this, MAPPING_SHOOT);

        // -- Muzzle flash emitter -----------------------------------------
        emitter = new ParticleEmitter("MuzzleFlash", ParticleMesh.Type.Triangle, 20);
        Material mat = new Material(app.getAssetManager(),
                "Common/MatDefs/Misc/Particle.j3md");
        // Create a 1x1 white pixel texture programmatically so Particle.j3md
        // has a valid Texture parameter.  Actual particle colours are driven
        // by emitter.setStartColor / setEndColor below.
        ByteBuffer buf = BufferUtils.createByteBuffer(4);
        buf.put((byte) 0xFF).put((byte) 0xFF).put((byte) 0xFF).put((byte) 0xFF);
        buf.flip();
        Image img = new Image(Image.Format.RGBA8, 1, 1, buf, null, ColorSpace.sRGB);
        Texture2D tex = new Texture2D(img);
        mat.setTexture("Texture", tex);
        emitter.setMaterial(mat);
        emitter.setStartColor(new ColorRGBA(1f, 0.8f, 0.2f, 1f));   // bright yellow-orange
        emitter.setEndColor(new ColorRGBA(1f, 0.4f, 0f, 0f));        // fade to transparent orange
        emitter.setStartSize(0.3f);
        emitter.setEndSize(0.1f);
        emitter.setLowLife(0.05f);
        emitter.setHighLife(0.15f);
        emitter.getParticleInfluencer().setInitialVelocity(new Vector3f(0, 0, 3f));
        emitter.getParticleInfluencer().setVelocityVariation(0.5f);
        emitter.setGravity(0, 0, 0);
        emitter.setParticlesPerSec(0);  // Don't auto-emit; we trigger manually

        // -- Flash node (follows camera) ----------------------------------
        flashNode = new Node("FlashNode");
        flashNode.attachChild(emitter);

        ((Node) app.getViewPort().getScenes().get(0)).attachChild(flashNode);

        // Start with cooldown expired so the player can fire immediately
        timeSinceLastShot = SHOOT_COOLDOWN;

        // -- Shot sound (placeholder beep) --------------------------------
        shotSound = new AudioNode(app.getAssetManager(),
                "Sounds/shot.wav", AudioData.DataType.Buffer);
        shotSound.setPositional(false);
        shotSound.setLooping(false);
        shotSound.setVolume(0.5f);

        LOG.info("ShootingState initialization complete — muzzle flash and sound ready");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up ShootingState");

        // Remove input mapping and listener
        inputManager.removeListener(this);
        if (inputManager.hasMapping(MAPPING_SHOOT)) {
            inputManager.deleteMapping(MAPPING_SHOOT);
        }

        // Detach flash node from the scene graph
        flashNode.removeFromParent();

        LOG.info("ShootingState cleanup complete");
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

        // Accumulate cooldown timer
        timeSinceLastShot += tpf;

        // Position the flash node relative to the camera
        Vector3f flashPos = cam.getLocation()
                .add(cam.getDirection().mult(1.5f))    // slightly in front
                .add(cam.getUp().mult(-0.3f))           // slightly below center
                .add(cam.getLeft().mult(-0.4f));        // slightly to the right
        flashNode.setLocalTranslation(flashPos);
        flashNode.lookAt(flashPos.add(cam.getDirection()), cam.getUp());
    }

    // ------------------------------------------------------------------ //
    //  ActionListener — shoot on left mouse button
    // ------------------------------------------------------------------ //

    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        if (!MAPPING_SHOOT.equals(name) || !isPressed) {
            return;
        }

        if (timeSinceLastShot < SHOOT_COOLDOWN) {
            return;
        }

        // Fire the muzzle flash and play shot sound
        emitter.emitAllParticles();
        shotSound.playInstance();
        timeSinceLastShot = 0f;
    }
}
