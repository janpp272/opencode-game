package com.fps.player;

import com.fps.core.GameManager;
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
 *   <li>Cursor visibility is managed centrally by {@code GameManager} (ADR-011).</li>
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
     * Acceleration rate in units per second squared.
     * With base speed 2.0, this produces 0 → full speed in ~0.5s (2.0 / 0.5 = 4.0).
     * Per ADR-007 Decision 2: linear interpolation with asymmetric rates.
     */
    public static final float ACCEL_RATE = 4.0f;

    /**
     * Deceleration rate in units per second squared.
     * With base speed 2.0, this produces full speed → 0 in ~0.25s (2.0 / 0.25 = 8.0).
     * Per ADR-007 Decision 2: deceleration faster than acceleration for snappy stops.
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

    /**
     * Zeros the player's walk direction on the {@link BetterCharacterControl},
     * stopping all physics-driven movement immediately.
     *
     * <p>Called by {@link PlayerHealthState} before disabling this AppState
     * on player death (REQ-013-25) to prevent the player from sliding with
     * residual velocity after death.
     *
     * <p>Per KL-018, {@code setWalkDirection()} does NOT use tpf — just pass
     * {@link Vector3f#ZERO}.
     */
    public void stopMovement() {
        if (characterControl != null) {
            characterControl.setWalkDirection(Vector3f.ZERO);
        }
        currentSpeed = 0f;
    }

    // -- Physics -------------------------------------------------------
    private Node playerNode;
    private BetterCharacterControl characterControl;

    /**
     * Returns the player's scene graph Node. Used by other AppStates
     * (e.g., EnemyState) to obtain the player's world position for
     * distance checks and AI targeting.
     *
     * @return the player Node, or {@code null} if not yet initialized
     */
    public Node getPlayerNode() {
        return playerNode;
    }

    // -- Movement key tracking -----------------------------------------
    private boolean forward;
    private boolean backward;
    private boolean left;
    private boolean right;

    // -- Sprint/sneak key tracking -------------------------------------
    private boolean sprint;
    private boolean sneak;

    // -- Acceleration/deceleration (ADR-007 Decision 2) ----------------
    /** Current scalar speed, ramped toward target via linear interpolation. */
    private float currentSpeed = 0f;

    /** Last non-zero normalized walk direction, used for deceleration slide. */
    private Vector3f lastDirection = new Vector3f(0f, 0f, 0f);

    // -- Airborne velocity preservation (ADR-007 Decisions 1, 3) ------
    /** Normalized walk direction captured at the moment of leaving the ground. */
    private Vector3f airborneDirection = new Vector3f();

    /** Scalar speed captured at the moment of leaving the ground. */
    private float airborneSpeed = 0f;

    /** Tracks whether the player was on the ground last frame (for transition detection). */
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

        // -- Grounded/airborne state detection (ADR-007 Decision 1) ----
        boolean onGround = characterControl.isOnGround();

        if (onGround) {
            // -- GROUNDED BEHAVIOR ------------------------------------

            // Detect transition from airborne to grounded (landing)
            // (no special action needed beyond resuming normal input)

            // Calculate movement direction in the XZ plane
            Vector3f camDir = cam.getDirection().clone();
            camDir.setY(0f);
            camDir.normalizeLocal();

            Vector3f camLeft = cam.getLeft().clone();
            camLeft.setY(0f);
            camLeft.normalizeLocal();

            Vector3f walkDirection = new Vector3f(0f, 0f, 0f);

            if (forward) {
                walkDirection.addLocal(camDir);
            }
            if (backward) {
                walkDirection.subtractLocal(camDir);
            }
            if (left) {
                walkDirection.addLocal(camLeft);
            }
            if (right) {
                walkDirection.subtractLocal(camLeft);
            }

            // Normalize to prevent faster diagonal movement.
            // Sprint/sneak modify the target speed (ADR-007 Decision 4/5).
            boolean isMoving = walkDirection.lengthSquared() > 0f;
            if (isMoving) {
                walkDirection.normalizeLocal();
                lastDirection.set(walkDirection);
            }

            // Compute target speed: sprint priority over sneak (ADR-007 Decision 5)
            float targetSpeed;
            if (sprint) {
                targetSpeed = MOVE_SPEED * SPRINT_MULTIPLIER;
            } else if (sneak) {
                targetSpeed = MOVE_SPEED * SNEAK_MULTIPLIER;
            } else {
                targetSpeed = MOVE_SPEED;
            }

            // Accelerate/decelerate currentSpeed toward target (ADR-007 Decision 2).
            if (isMoving) {
                currentSpeed = moveToward(currentSpeed, targetSpeed, ACCEL_RATE, tpf);
            } else {
                currentSpeed = moveToward(currentSpeed, 0f, DECEL_RATE, tpf);
            }

            // Use lastDirection for deceleration slide (player keeps sliding
            // in the last movement direction while currentSpeed ramps to 0).
            Vector3f effectiveDirection = isMoving ? walkDirection : lastDirection;
            Vector3f finalWalkDir = effectiveDirection.mult(currentSpeed);

            characterControl.setWalkDirection(finalWalkDir);

        } else {
            // -- AIRBORNE BEHAVIOR (ADR-007 Decisions 1, 3, 4) --------

            // Detect transition from grounded to airborne: capture velocity
            if (wasOnGround) {
                airborneDirection.set(lastDirection);
                airborneSpeed = currentSpeed;
            }

            // Ignore WASD input for movement direction while airborne.
            // Ignore sprint/sneak for speed modifications while airborne.
            // No acceleration or deceleration while airborne.
            // Apply preserved velocity each frame (ADR-007 Decision 3).
            characterControl.setWalkDirection(airborneDirection.mult(airborneSpeed));
        }

        // Update transition detector for next frame
        wasOnGround = onGround;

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
                // Jump guard: only allow jump when grounded (REQ-009-14, ADR-007)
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
        GameManager gameManager = getState(GameManager.class);
        float sensitivity = (gameManager != null)
                ? gameManager.getGameSettings().getSensitivity()
                : PlayerInputState.MOUSE_SENSITIVITY;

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
    //  Movement interpolation helper (ADR-007 Decision 2)
    // ------------------------------------------------------------------ //

    /**
     * Moves {@code current} toward {@code target} at a constant {@code rate} per second,
     * scaled by {@code tpf}. Clamps to avoid overshooting the target.
     *
     * @param current the current value
     * @param target  the target value to move toward
     * @param rate    the rate of change in units per second
     * @param tpf     time per frame in seconds
     * @return the new value after applying the rate for this frame
     */
    private float moveToward(float current, float target, float rate, float tpf) {
        if (current < target) return Math.min(current + rate * tpf, target);
        if (current > target) return Math.max(current - rate * tpf, target);
        return current;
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
}
