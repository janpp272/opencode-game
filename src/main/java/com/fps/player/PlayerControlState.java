package com.fps.player;

import com.fps.map.MapState;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.control.BetterCharacterControl;
import com.jme3.input.InputManager;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;

import java.util.logging.Logger;

/**
 * Physics-based first-person player controller using {@link BetterCharacterControl}.
 *
 * <p>This AppState creates a player {@link Node} with a {@link BetterCharacterControl}
 * attached, providing capsule-based collision, gravity, and ground detection via
 * the Bullet physics engine. WASD movement is computed relative to the camera's
 * facing direction and applied via {@code setWalkDirection()}. The camera tracks
 * the player node's position at eye height each frame.
 *
 * <p>Design decisions:
 * <ul>
 *   <li>Movement direction is computed from the camera's forward/left vectors
 *       projected onto the XZ plane, then scaled by {@link #MOVE_SPEED}.</li>
 *   <li>The camera follows the player node: each frame,
 *       {@code cam.setLocation(playerNode.getWorldTranslation() + eyeHeight)}.</li>
 *   <li>Pitch is clamped to ~89 degrees to prevent the camera from flipping.</li>
 *   <li>The mouse cursor is captured (hidden and locked) during gameplay.</li>
 *   <li>All physics parameters are defined as named constants (ADR-004, REQ-004-10).</li>
 *   <li>{@link #SPAWN_POINT} defines the initial player position (REQ-004-09).</li>
 * </ul>
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-004-02: Player Node with BetterCharacterControl</li>
 *   <li>REQ-004-03: Gravity</li>
 *   <li>REQ-004-04: Ground collision</li>
 *   <li>REQ-004-06: Camera follows player node at eye height</li>
 *   <li>REQ-004-08: WASD movement relative to camera facing</li>
 *   <li>REQ-004-09: Configurable spawn point</li>
 *   <li>REQ-004-10: Named physics constants</li>
 * </ul>
 */
public class PlayerControlState extends BaseAppState
        implements ActionListener, AnalogListener {

    private static final Logger LOG = Logger.getLogger(PlayerControlState.class.getName());

    // ------------------------------------------------------------------ //
    //  Physics constants (REQ-004-10)
    // ------------------------------------------------------------------ //

    /** Gravity strength applied to the player character (m/s^2). */
    public static final float GRAVITY = 30f;

    /** Capsule collision shape radius in world units (~0.4m half-width). */
    public static final float CAPSULE_RADIUS = 0.4f;

    /** Capsule collision shape height in world units (~1.8m tall). */
    public static final float CAPSULE_HEIGHT = 1.8f;

    /** Player character mass in physics units. */
    public static final float MASS = 80f;

    /**
     * Eye height offset above the player node's position.
     * The camera is placed at playerNode.worldTranslation + (0, EYE_HEIGHT, 0).
     */
    public static final float EYE_HEIGHT = 1.6f;

    /** Movement speed in world units per second (base walk speed). */
    public static final float MOVE_SPEED = 2.0f;

    /** Sprint speed multiplier (applied on top of MOVE_SPEED). */
    public static final float SPRINT_MULTIPLIER = 1.3f;

    /** Sneak speed multiplier (applied on top of MOVE_SPEED). */
    public static final float SNEAK_MULTIPLIER = 0.5f;

    /**
     * Acceleration rate in units per second per second.
     * With MOVE_SPEED=2.0, reaches full speed in ~0.5s (2.0/4.0 = 0.5s).
     */
    public static final float ACCEL_RATE = 4.0f;

    /**
     * Deceleration rate in units per second per second.
     * With MOVE_SPEED=2.0, stops from full speed in ~0.25s (2.0/8.0 = 0.25s).
     */
    public static final float DECEL_RATE = 8.0f;

    /** Initial spawn position for the player (read from MapState). */
    public static final Vector3f SPAWN_POINT = MapState.SPAWN_POINT;

    /** Jump force applied when the player presses spacebar (REQ-004-05). */
    public static final Vector3f JUMP_FORCE = new Vector3f(0f, 300f, 0f);

    /**
     * Maximum absolute pitch angle in radians (~89 degrees).
     * Slightly less than 90 degrees to prevent the camera direction from becoming
     * parallel to the up vector, which would make the view matrix degenerate.
     */
    private static final float MAX_PITCH = FastMath.HALF_PI * 0.99f;

    // -- Runtime references (set during initialize) --------------------
    private InputManager inputManager;
    private Camera cam;

    // -- Physics -------------------------------------------------------
    private Node playerNode;
    private BetterCharacterControl characterControl;

    // -- Movement key tracking -----------------------------------------
    private boolean forward;
    private boolean backward;
    private boolean left;
    private boolean right;

    // -- Sprint/sneak key tracking -------------------------------------
    private boolean sprint;
    private boolean sneak;

    /** Current interpolated speed (scalar, units per second). */
    private float currentSpeed;

    // -- Airborne movement lockout (ADR-007 Decision 1/3) ---------------
    /** Captured movement direction (normalized) at moment of leaving the ground. */
    private Vector3f airborneDirection = new Vector3f();

    /** Captured movement speed (scalar) at moment of leaving the ground. */
    private float airborneSpeed;

    /** Whether the player was on the ground last frame (for transition detection). */
    private boolean wasOnGround = true;

    /** Cumulative pitch angle (radians). Positive = looking up. */
    private float pitchAngle;

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing PlayerControlState");

        inputManager = app.getInputManager();
        cam = app.getCamera();

        // Register as listener for all mappings declared by PlayerInputState
        inputManager.addListener(this, PlayerInputState.ALL_MAPPINGS);

        // -- Create player Node with BetterCharacterControl ---------------
        playerNode = new Node("PlayerNode");
        characterControl = new BetterCharacterControl(CAPSULE_RADIUS, CAPSULE_HEIGHT, MASS);
        characterControl.setGravity(new Vector3f(0f, -GRAVITY, 0f));
        characterControl.setJumpForce(JUMP_FORCE);
        playerNode.addControl(characterControl);

        // Position the player at the spawn point
        playerNode.setLocalTranslation(SPAWN_POINT.clone());
        // Also warp the character control to the spawn point so physics
        // starts at the correct location
        characterControl.warp(SPAWN_POINT.clone());

        // Attach player node to the scene graph
        Node rootNode = ((SimpleApplication) app).getRootNode();
        rootNode.attachChild(playerNode);

        // Add character control to the physics space
        BulletAppState bulletAppState = getState(BulletAppState.class);
        bulletAppState.getPhysicsSpace().add(characterControl);

        // Position camera at spawn point + eye height, facing along +Z initially
        cam.setLocation(SPAWN_POINT.add(0f, EYE_HEIGHT, 0f));

        // Capture the mouse cursor
        inputManager.setCursorVisible(false);

        // Initialize pitch to 0 (looking straight ahead)
        pitchAngle = 0f;

        LOG.info("PlayerControlState initialization complete — player node created with "
                + "BetterCharacterControl, camera at eye height, cursor captured");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up PlayerControlState");

        // Remove listeners
        inputManager.removeListener(this);

        // Remove character control from physics space
        BulletAppState bulletAppState = getState(BulletAppState.class);
        if (bulletAppState != null) {
            bulletAppState.getPhysicsSpace().remove(characterControl);
        }

        // Detach player node from scene graph
        playerNode.removeFromParent();

        // Restore cursor visibility
        inputManager.setCursorVisible(true);

        LOG.info("PlayerControlState cleanup complete");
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

        boolean onGround = characterControl.isOnGround();

        // -- Calculate desired movement direction in the XZ plane --------
        // Project the camera's forward direction onto the XZ plane
        Vector3f camDir = cam.getDirection().clone();
        camDir.setY(0f);
        camDir.normalizeLocal();

        // Camera left vector for strafing
        Vector3f camLeft = cam.getLeft().clone();
        camLeft.setY(0f);
        camLeft.normalizeLocal();

        Vector3f desiredDirection = new Vector3f(0f, 0f, 0f);

        if (forward) {
            desiredDirection.addLocal(camDir);
        }
        if (backward) {
            desiredDirection.subtractLocal(camDir);
        }
        if (left) {
            desiredDirection.addLocal(camLeft);
        }
        if (right) {
            desiredDirection.subtractLocal(camLeft);
        }

        // Normalize to prevent faster diagonal movement
        if (desiredDirection.lengthSquared() > 0f) {
            desiredDirection.normalizeLocal();
        }

        Vector3f walkDirection;

        if (onGround) {
            // -- Grounded movement: WASD input + accel/decel ---------------

            // Compute target speed: sprint priority over sneak (ADR-007 Decision 5)
            float targetSpeed;
            if (sprint) {
                targetSpeed = MOVE_SPEED * SPRINT_MULTIPLIER;
            } else if (sneak) {
                targetSpeed = MOVE_SPEED * SNEAK_MULTIPLIER;
            } else {
                targetSpeed = MOVE_SPEED;
            }

            // If no movement keys are pressed, target speed is 0 (decelerate to stop)
            if (desiredDirection.lengthSquared() == 0f) {
                targetSpeed = 0f;
            }

            // Smooth acceleration/deceleration (ADR-007 Decision 2)
            float rate = (targetSpeed > currentSpeed) ? ACCEL_RATE : DECEL_RATE;
            currentSpeed = moveToward(currentSpeed, targetSpeed, rate * tpf);

            walkDirection = desiredDirection.mult(currentSpeed * tpf);

            // Store grounded direction and speed for airborne capture
            // (updated every grounded frame so the transition captures the latest)
            if (desiredDirection.lengthSquared() > 0f) {
                airborneDirection.set(desiredDirection);
            }
            airborneSpeed = currentSpeed;

        } else {
            // -- Airborne movement: locked direction and speed (ADR-007 Decision 3) --

            // Detect grounded→airborne transition: capture velocity at moment of jump
            if (wasOnGround) {
                // airborneDirection and airborneSpeed already set from last grounded frame
                LOG.fine("Grounded→airborne transition — captured direction="
                        + airborneDirection + " speed=" + airborneSpeed);
            }

            // Replay captured direction and speed each frame (no WASD influence)
            walkDirection = airborneDirection.mult(airborneSpeed * tpf);
        }

        wasOnGround = onGround;

        characterControl.setWalkDirection(walkDirection);

        // -- Camera follows player node at eye height ---------------------
        Vector3f playerPos = playerNode.getWorldTranslation();
        cam.setLocation(new Vector3f(playerPos.x, playerPos.y + EYE_HEIGHT, playerPos.z));
    }

    // ------------------------------------------------------------------ //
    //  ActionListener — WASD key press/release
    // ------------------------------------------------------------------ //

    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        switch (name) {
            case PlayerInputState.MAPPING_MOVE_FORWARD:
                forward = isPressed;
                break;
            case PlayerInputState.MAPPING_MOVE_BACKWARD:
                backward = isPressed;
                break;
            case PlayerInputState.MAPPING_MOVE_LEFT:
                left = isPressed;
                break;
            case PlayerInputState.MAPPING_MOVE_RIGHT:
                right = isPressed;
                break;
            case PlayerInputState.MAPPING_JUMP:
                // Jump guard: only allow jump when grounded (REQ-009-14)
                if (isPressed && characterControl.isOnGround()) {
                    characterControl.jump();
                }
                break;
            case PlayerInputState.MAPPING_SPRINT:
                sprint = isPressed;
                break;
            case PlayerInputState.MAPPING_SNEAK:
                sneak = isPressed;
                break;
            default:
                // Ignore — analog-only mappings may fire here with no effect
                break;
        }
    }

    // ------------------------------------------------------------------ //
    //  AnalogListener — mouse look
    // ------------------------------------------------------------------ //

    @Override
    public void onAnalog(String name, float value, float tpf) {
        float sensitivity = PlayerInputState.MOUSE_SENSITIVITY;

        switch (name) {
            case PlayerInputState.MAPPING_LOOK_LEFT:
                rotateYaw(value * sensitivity);
                break;
            case PlayerInputState.MAPPING_LOOK_RIGHT:
                rotateYaw(-value * sensitivity);
                break;
            case PlayerInputState.MAPPING_LOOK_UP:
                rotatePitch(-value * sensitivity);
                break;
            case PlayerInputState.MAPPING_LOOK_DOWN:
                rotatePitch(value * sensitivity);
                break;
            default:
                break;
        }
    }

    // ------------------------------------------------------------------ //
    //  Camera rotation helpers
    // ------------------------------------------------------------------ //

    /**
     * Rotates the camera horizontally (yaw) around the world Y axis.
     *
     * @param angle rotation in radians (positive = turn left)
     */
    private void rotateYaw(float angle) {
        Quaternion yawRotation = new Quaternion();
        yawRotation.fromAngleAxis(angle, Vector3f.UNIT_Y);

        Vector3f newDirection = yawRotation.mult(cam.getDirection());
        Vector3f newUp = yawRotation.mult(cam.getUp());

        cam.lookAtDirection(newDirection, newUp);
    }

    /**
     * Tilts the camera vertically (pitch) around its local left axis.
     * The cumulative pitch is clamped to +/-{@link #MAX_PITCH} to prevent
     * the camera from flipping upside down.
     *
     * @param angle rotation in radians (positive = look up)
     */
    private void rotatePitch(float angle) {
        float newPitch = pitchAngle + angle;

        // Clamp to prevent flipping
        if (newPitch > MAX_PITCH) {
            angle = MAX_PITCH - pitchAngle;
            newPitch = MAX_PITCH;
        } else if (newPitch < -MAX_PITCH) {
            angle = -MAX_PITCH - pitchAngle;
            newPitch = -MAX_PITCH;
        }

        pitchAngle = newPitch;

        // Rotate around the camera's local left axis
        Quaternion pitchRotation = new Quaternion();
        pitchRotation.fromAngleAxis(angle, cam.getLeft());

        Vector3f newDirection = pitchRotation.mult(cam.getDirection());
        Vector3f newUp = pitchRotation.mult(cam.getUp());

        cam.lookAtDirection(newDirection, newUp);
    }

    // ------------------------------------------------------------------ //
    //  Movement helpers
    // ------------------------------------------------------------------ //

    /**
     * Moves {@code current} toward {@code target} by at most {@code maxDelta}.
     * Clamps the result so it never overshoots the target.
     *
     * @param current  the current value
     * @param target   the target value
     * @param maxDelta the maximum change (must be non-negative)
     * @return the new value, clamped to {@code target}
     */
    private static float moveToward(float current, float target, float maxDelta) {
        if (current < target) {
            return Math.min(current + maxDelta, target);
        } else {
            return Math.max(current - maxDelta, target);
        }
    }
}
