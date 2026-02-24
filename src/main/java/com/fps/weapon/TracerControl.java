package com.fps.weapon;

import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;

/**
 * Drives a tracer Spatial from a start position (weapon muzzle) to an end
 * position (hit point or max-range point) over a short duration, then
 * self-removes via {@code removeFromParent()}.
 *
 * <p>The tracer lerps linearly from start to end based on elapsed time and
 * travel duration. When the interpolation factor reaches 1.0 or beyond, the
 * tracer removes itself from the scene graph. A {@link #MAX_LIFETIME}
 * failsafe ensures removal even if the lerp logic does not complete normally.
 *
 * <p>This control is attached to a small Box geometry created by
 * {@link TracerFactory}. It extends {@link AbstractControl} per ADR-008/ADR-010.
 *
 * <p>Requirements addressed: REQ-014-09, REQ-014-10, REQ-014-11, REQ-014-12
 */
public class TracerControl extends AbstractControl {

    /** Failsafe maximum lifetime in seconds. If elapsed time exceeds this,
     *  the tracer is forcibly removed regardless of lerp state. */
    public static final float MAX_LIFETIME = 2.0f;

    private final Vector3f startPosition;
    private final Vector3f endPosition;
    private final float travelDuration;

    private float elapsedTime;

    /**
     * Creates a TracerControl that lerps from start to end over a calculated
     * travel duration based on distance and speed.
     *
     * @param start the muzzle position (tracer origin)
     * @param end   the hit point or max-range point (tracer destination)
     */
    public TracerControl(Vector3f start, Vector3f end) {
        this.startPosition = start.clone();
        this.endPosition = end.clone();
        // Travel duration: distance / speed. Speed ~2000 units/sec for a fast tracer.
        float distance = start.distance(end);
        this.travelDuration = Math.max(distance / 2000f, 0.01f);
        this.elapsedTime = 0f;
    }

    @Override
    protected void controlUpdate(float tpf) {
        elapsedTime += tpf;

        // Failsafe: force removal if MAX_LIFETIME exceeded
        if (elapsedTime >= MAX_LIFETIME) {
            spatial.removeFromParent();
            return;
        }

        // Calculate interpolation factor (0.0 to 1.0+)
        float t = elapsedTime / travelDuration;

        if (t >= 1.0f) {
            // Lerp complete — remove tracer from scene graph
            spatial.removeFromParent();
            return;
        }

        // Lerp position from start to end
        Vector3f currentPos = new Vector3f();
        currentPos.interpolateLocal(startPosition, endPosition, t);
        spatial.setLocalTranslation(currentPos);
    }

    @Override
    protected void controlRender(RenderManager rm, ViewPort vp) {
        // No render-phase logic needed.
    }
}
