package com.fps.character;

import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.control.AbstractControl;

/**
 * Procedural walking animation for block characters built by
 * {@link BlockCharacterFactory}.
 *
 * <p>This control produces a natural walking animation by rotating the four
 * limb pivot Nodes (left/right arm and left/right leg) around the X axis using
 * sinusoidal functions. The animation uses an <b>opposition gait</b>: left arm
 * and right leg swing forward together, while right arm and left leg swing
 * forward together (matching natural human walking).
 *
 * <p>The control is toggled via {@link #setWalking(boolean)}. When walking is
 * disabled, all limb pivot rotations are reset to identity (neutral position)
 * and the internal animation timer is reset to zero.
 *
 * <p>Pivot Nodes are looked up by name using the constants defined in
 * {@link BlockCharacterFactory} (e.g., {@link BlockCharacterFactory#LEFT_ARM_PIVOT}).
 * The control must be attached to the root character Node returned by
 * {@link BlockCharacterFactory#createBlockCharacter}.
 *
 * <p>This is the first {@link AbstractControl} subclass authored by this
 * project, following the pattern documented in ADR-008: per-entity behavior
 * attached to individual Nodes, with its own update loop driven by jME's
 * scene graph update cycle.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-011-06: WalkAnimationControl extends AbstractControl</li>
 *   <li>REQ-011-07: Opposition gait — left arm + right leg same sign</li>
 *   <li>REQ-011-08: setWalking(boolean) toggle with identity reset</li>
 *   <li>REQ-011-09: Named constants for swing parameters</li>
 *   <li>REQ-011-12: Optional head bob (P3)</li>
 * </ul>
 */
public class WalkAnimationControl extends AbstractControl {

    // ================================================================== //
    //  Swing constants (REQ-011-09)
    // ================================================================== //

    /**
     * Maximum swing angle in radians (~28 degrees). Controls how far limbs
     * swing forward and backward from the neutral position.
     */
    public static final float MAX_SWING_ANGLE = 0.5f;

    /**
     * Swing speed / frequency multiplier. Controls how fast the limbs swing.
     * At 6.0, a full cycle (forward-back-forward) takes approximately 1 second.
     */
    public static final float SWING_SPEED = 6.0f;

    /**
     * Maximum head bob angle in radians (~3 degrees). A subtle forward/backward
     * tilt of the head during walking for added realism (P3, optional).
     */
    public static final float HEAD_BOB_ANGLE = 0.05f;

    /**
     * Head bob frequency multiplier. The head bobs at twice the limb swing
     * frequency (one bob per step — each step is half a limb cycle).
     */
    public static final float HEAD_BOB_SPEED = 12.0f;

    // ================================================================== //
    //  Internal state
    // ================================================================== //

    /** Current animation time, advances by tpf * SWING_SPEED each frame. */
    private float animTime;

    /** Whether the walking animation is currently active. */
    private boolean walking;

    // ================================================================== //
    //  Cached pivot Node references (looked up lazily)
    // ================================================================== //

    private Node leftArmPivot;
    private Node rightArmPivot;
    private Node leftLegPivot;
    private Node rightLegPivot;
    private Spatial head;

    // ================================================================== //
    //  Public API
    // ================================================================== //

    /**
     * Enables or disables the walking animation.
     *
     * <p>When set to {@code false}, all limb pivot rotations are immediately
     * reset to {@link Quaternion#IDENTITY} (neutral/straight down position)
     * and the internal animation timer is reset to zero.
     *
     * @param walking {@code true} to start the walking animation,
     *                {@code false} to stop and reset
     */
    public void setWalking(boolean walking) {
        this.walking = walking;
        if (!walking) {
            animTime = 0f;
            resetPivotRotations();
        }
    }

    /**
     * Returns whether the walking animation is currently active.
     *
     * @return {@code true} if walking, {@code false} otherwise
     */
    public boolean isWalking() {
        return walking;
    }

    // ================================================================== //
    //  AbstractControl implementation
    // ================================================================== //

    /**
     * Advances the walking animation by one frame.
     *
     * <p>Each frame, {@code animTime} is advanced by {@code tpf * SWING_SPEED}.
     * Limb pivot rotations are computed using {@code sin(animTime) * MAX_SWING_ANGLE}
     * with opposition gait:
     * <ul>
     *   <li>Left arm pivot and right leg pivot: {@code +sin(animTime) * MAX_SWING_ANGLE}</li>
     *   <li>Right arm pivot and left leg pivot: {@code -sin(animTime) * MAX_SWING_ANGLE}</li>
     * </ul>
     *
     * <p>Rotation is around the X axis (forward/backward swing) using
     * {@link Quaternion#fromAngleAxis(float, Vector3f)}.
     *
     * @param tpf time per frame in seconds
     */
    @Override
    protected void controlUpdate(float tpf) {
        if (!walking) {
            return;
        }

        lookupPivots();

        animTime += tpf * SWING_SPEED;

        float angle = (float) Math.sin(animTime) * MAX_SWING_ANGLE;

        // Opposition gait:
        // Left arm + right leg swing with +angle (same direction)
        // Right arm + left leg swing with -angle (opposite direction)
        Quaternion forwardSwing = new Quaternion().fromAngleAxis(angle, Vector3f.UNIT_X);
        Quaternion backwardSwing = new Quaternion().fromAngleAxis(-angle, Vector3f.UNIT_X);

        if (leftArmPivot != null) {
            leftArmPivot.setLocalRotation(forwardSwing);
        }
        if (rightLegPivot != null) {
            rightLegPivot.setLocalRotation(forwardSwing);
        }
        if (rightArmPivot != null) {
            rightArmPivot.setLocalRotation(backwardSwing);
        }
        if (leftLegPivot != null) {
            leftLegPivot.setLocalRotation(backwardSwing);
        }

        // P3 (optional): Head bob — subtle forward/backward tilt
        if (head != null) {
            float bobAngle = (float) Math.sin(animTime * (HEAD_BOB_SPEED / SWING_SPEED))
                    * HEAD_BOB_ANGLE;
            Quaternion headBob = new Quaternion().fromAngleAxis(bobAngle, Vector3f.UNIT_X);
            head.setLocalRotation(headBob);
        }
    }

    /**
     * No-op — this control does not perform render-phase updates.
     *
     * @param rm the render manager (unused)
     * @param vp the viewport (unused)
     */
    @Override
    protected void controlRender(RenderManager rm, ViewPort vp) {
        // No-op: animation is purely scene-graph based, no render-phase work needed.
    }

    // ================================================================== //
    //  Private helpers
    // ================================================================== //

    /**
     * Looks up the limb pivot Nodes from the spatial (character Node) by name.
     * Results are cached so lookup is only performed once.
     */
    private void lookupPivots() {
        if (leftArmPivot != null) {
            return; // Already looked up
        }
        if (getSpatial() instanceof Node characterNode) {
            leftArmPivot = (Node) characterNode.getChild(
                    BlockCharacterFactory.LEFT_ARM_PIVOT);
            rightArmPivot = (Node) characterNode.getChild(
                    BlockCharacterFactory.RIGHT_ARM_PIVOT);
            leftLegPivot = (Node) characterNode.getChild(
                    BlockCharacterFactory.LEFT_LEG_PIVOT);
            rightLegPivot = (Node) characterNode.getChild(
                    BlockCharacterFactory.RIGHT_LEG_PIVOT);
            head = characterNode.getChild(
                    BlockCharacterFactory.HEAD);
        }
    }

    /**
     * Resets all cached pivot rotations to identity (neutral position).
     * Called when walking is disabled via {@link #setWalking(boolean)}.
     */
    private void resetPivotRotations() {
        if (leftArmPivot != null) {
            leftArmPivot.setLocalRotation(Quaternion.IDENTITY);
        }
        if (rightArmPivot != null) {
            rightArmPivot.setLocalRotation(Quaternion.IDENTITY);
        }
        if (leftLegPivot != null) {
            leftLegPivot.setLocalRotation(Quaternion.IDENTITY);
        }
        if (rightLegPivot != null) {
            rightLegPivot.setLocalRotation(Quaternion.IDENTITY);
        }
        if (head != null) {
            head.setLocalRotation(Quaternion.IDENTITY);
        }
    }
}
