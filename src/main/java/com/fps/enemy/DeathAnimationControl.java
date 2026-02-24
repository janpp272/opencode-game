package com.fps.enemy;

import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;

/**
 * Controls the death animation for an enemy: tips the enemy Node over by
 * rotating 90 degrees around the X axis, waits briefly, then removes the
 * enemy from the scene graph.
 *
 * <p>The control progresses through three phases:
 * <ol>
 *   <li><b>TIPPING</b> — smoothly rotates the enemy Node from upright to
 *       lying flat (90 degrees around X) over {@link #TIP_DURATION} seconds.</li>
 *   <li><b>WAITING</b> — holds the tipped-over pose for {@link #WAIT_DURATION}
 *       seconds so the player can see the fallen enemy.</li>
 *   <li><b>REMOVING</b> — calls {@code removeFromParent()} to remove the
 *       enemy from the scene graph.</li>
 * </ol>
 *
 * <p>A {@link #MAX_LIFETIME} failsafe ensures forcible removal regardless of
 * the current phase, preventing orphaned enemy Nodes if the animation logic
 * stalls or takes unexpectedly long.
 *
 * <p>Rotation uses {@link Quaternion#fromAngleAxis(float, Vector3f)} around
 * {@link Vector3f#UNIT_X}. Per KL-028, the scene graph correctly composes
 * parent and child rotations, so this death rotation on the parent Node works
 * correctly with any existing child transforms.
 *
 * @see EnemyHealthControl
 */
public class DeathAnimationControl extends AbstractControl {

    /** Duration of the tip-over rotation phase in seconds. */
    public static final float TIP_DURATION = 0.75f;

    /** Duration of the waiting phase (after tip-over) in seconds. */
    public static final float WAIT_DURATION = 1.5f;

    /** Maximum total lifetime in seconds — forcible removal failsafe. */
    public static final float MAX_LIFETIME = 5.0f;

    /** Target rotation angle: 90 degrees (half pi) around the X axis. */
    public static final float TARGET_ANGLE = FastMath.HALF_PI;

    /** The three phases of the death animation. */
    enum Phase {
        TIPPING,
        WAITING,
        REMOVING
    }

    /** Current phase of the death animation. */
    private Phase phase = Phase.TIPPING;

    /** Elapsed time within the current phase. */
    private float phaseTime = 0f;

    /** Total elapsed time across all phases (for MAX_LIFETIME failsafe). */
    private float totalTime = 0f;

    @Override
    protected void controlUpdate(float tpf) {
        totalTime += tpf;

        // MAX_LIFETIME failsafe — force removal regardless of phase
        if (totalTime >= MAX_LIFETIME) {
            spatial.removeFromParent();
            return;
        }

        switch (phase) {
            case TIPPING:
                phaseTime += tpf;
                float progress = Math.min(phaseTime / TIP_DURATION, 1.0f);
                float currentAngle = progress * TARGET_ANGLE;
                spatial.setLocalRotation(
                        new Quaternion().fromAngleAxis(currentAngle, Vector3f.UNIT_X));
                if (progress >= 1.0f) {
                    phase = Phase.WAITING;
                    phaseTime = 0f;
                }
                break;

            case WAITING:
                phaseTime += tpf;
                if (phaseTime >= WAIT_DURATION) {
                    phase = Phase.REMOVING;
                }
                break;

            case REMOVING:
                spatial.removeFromParent();
                break;
        }
    }

    @Override
    protected void controlRender(RenderManager rm, ViewPort vp) {
        // No-op: death animation is purely scene-graph based.
    }
}
