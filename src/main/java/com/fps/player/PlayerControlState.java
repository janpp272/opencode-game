package com.fps.player;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.input.InputManager;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

import java.util.logging.Logger;

/**
 * First-person camera controller and movement processor.
 *
 * <p>This AppState implements the core FPS gameplay loop: it listens for the
 * input mappings declared by {@link PlayerInputState}, tracks which movement
 * keys are pressed, and on each frame update moves the camera accordingly.
 * Mouse input is processed via analog events for smooth yaw/pitch rotation.
 *
 * <p>Design decisions:
 * <ul>
 *   <li>Movement is frame-rate independent — all displacements are scaled by
 *       {@code tpf} (time per frame).</li>
 *   <li>Forward/backward direction is the camera's forward vector projected
 *       onto the XZ plane (Y zeroed, then normalized), so looking up or down
 *       does not change movement speed.</li>
 *   <li>Pitch is clamped to ~±89° to prevent the camera from flipping.</li>
 *   <li>The mouse cursor is captured (hidden and locked) during gameplay.</li>
 *   <li>FlyByCamera is NOT used — this is a fully custom camera controller.</li>
 * </ul>
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-002-05: First-person camera at eye height</li>
 *   <li>REQ-002-06: Mouse look (yaw + pitch)</li>
 *   <li>REQ-002-07: Pitch clamping</li>
 *   <li>REQ-002-08: Cursor captured</li>
 *   <li>REQ-002-09: WASD movement directions</li>
 *   <li>REQ-002-10: Constant, tpf-based speed</li>
 *   <li>REQ-002-12: Ground clamping</li>
 * </ul>
 */
public class PlayerControlState extends BaseAppState
        implements ActionListener, AnalogListener {

    private static final Logger LOG = Logger.getLogger(PlayerControlState.class.getName());

    /** Eye height above the ground plane (Y = 0). Approximately 1.7 meters. */
    public static final float EYE_HEIGHT = 1.7f;

    /**
     * Maximum absolute pitch angle in radians (~89°).
     * Slightly less than 90° to prevent the camera direction from becoming
     * parallel to the up vector, which would make the view matrix degenerate.
     */
    private static final float MAX_PITCH = FastMath.HALF_PI * 0.99f;

    // -- Runtime references (set during initialize) --------------------
    private InputManager inputManager;
    private Camera cam;

    // -- Movement key tracking -----------------------------------------
    private boolean forward;
    private boolean backward;
    private boolean left;
    private boolean right;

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

        // Position camera at eye height, facing along +Z initially
        cam.setLocation(new Vector3f(0f, EYE_HEIGHT, 0f));

        // Capture the mouse cursor
        inputManager.setCursorVisible(false);

        // Initialize pitch to 0 (looking straight ahead)
        pitchAngle = 0f;

        LOG.info("PlayerControlState initialization complete — camera at eye height, cursor captured");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up PlayerControlState");

        // Remove listeners
        inputManager.removeListener(this);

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

        // -- Calculate movement direction in the XZ plane ---------------
        // Project the camera's forward direction onto the XZ plane
        Vector3f camDir = cam.getDirection().clone();
        camDir.setY(0f);
        camDir.normalizeLocal();

        // Camera left vector for strafing (already in XZ plane after
        // zeroing Y and normalizing, but let's be explicit)
        Vector3f camLeft = cam.getLeft().clone();
        camLeft.setY(0f);
        camLeft.normalizeLocal();

        Vector3f moveDirection = new Vector3f(0f, 0f, 0f);

        if (forward) {
            moveDirection.addLocal(camDir);
        }
        if (backward) {
            moveDirection.subtractLocal(camDir);
        }
        if (left) {
            moveDirection.addLocal(camLeft);
        }
        if (right) {
            moveDirection.subtractLocal(camLeft);
        }

        // Normalize to prevent faster diagonal movement, but only if
        // there is actual movement to avoid dividing by zero.
        if (moveDirection.lengthSquared() > 0f) {
            moveDirection.normalizeLocal();

            Vector3f newLocation = cam.getLocation().add(
                    moveDirection.mult(PlayerInputState.MOVE_SPEED * tpf));

            // Ground clamping — keep Y at eye height
            newLocation.setY(EYE_HEIGHT);

            cam.setLocation(newLocation);
        }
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
                rotatePitch(value * sensitivity);
                break;
            case PlayerInputState.MAPPING_LOOK_DOWN:
                rotatePitch(-value * sensitivity);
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
     * The cumulative pitch is clamped to ±{@link #MAX_PITCH} to prevent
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
