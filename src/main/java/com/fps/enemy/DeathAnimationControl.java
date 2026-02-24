package com.fps.enemy;

import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;

/**
 * Stub for the death animation control. Handles the tip-over animation
 * and delayed removal of a dead enemy from the scene graph.
 *
 * <p>This is a minimal placeholder created in TICKET-014-02 so that
 * {@link EnemyHealthControl} can attach it on death. The full animation
 * logic (rotation, timer, removal) will be implemented in TICKET-014-04.
 */
public class DeathAnimationControl extends AbstractControl {

    @Override
    protected void controlUpdate(float tpf) {
        // Stub — TICKET-014-04 will implement tip-over rotation + delayed removal.
    }

    @Override
    protected void controlRender(RenderManager rm, ViewPort vp) {
        // No-op: death animation is purely scene-graph based.
    }
}
