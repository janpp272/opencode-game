package com.fps.weapon;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;

/**
 * Factory for creating tracer visuals — small elongated Box geometries with
 * an {@code Unshaded.j3md} material and a {@link TracerControl} attached.
 *
 * <p>The tracer is positioned at the start (muzzle) position and the
 * {@link TracerControl} drives it toward the end (hit point) position.
 * The returned Spatial is ready to attach to rootNode.
 *
 * <p>Uses {@code Unshaded.j3md} for flat-color rendering that is unaffected
 * by scene lighting (KL-020). Box geometry is used per ADR-010 Decision 5.
 *
 * <p>Requirements addressed: REQ-014-09, REQ-014-10, REQ-014-11, REQ-014-12
 */
public class TracerFactory {

    /**
     * Creates a tracer Spatial: a small elongated Box with an Unshaded
     * yellow material and a {@link TracerControl} that lerps it from
     * {@code start} to {@code end}.
     *
     * @param assetManager the application's asset manager for material creation
     * @param start        the muzzle position (tracer origin)
     * @param end          the hit point or max-range point (tracer destination)
     * @return a Spatial ready to attach to the scene graph
     */
    public static Spatial createTracer(AssetManager assetManager,
                                       Vector3f start, Vector3f end) {
        // Small elongated box (~0.05 x 0.05 x 0.2)
        Box box = new Box(0.05f, 0.05f, 0.2f);
        Geometry geometry = new Geometry("Tracer", box);

        // Unshaded material with yellow color (KL-020: flat-color effect)
        Material mat = new Material(assetManager,
                "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", ColorRGBA.Yellow);
        geometry.setMaterial(mat);

        // Position at start
        geometry.setLocalTranslation(start);

        // Attach TracerControl to drive the lerp
        TracerControl tracerControl = new TracerControl(start, end);
        geometry.addControl(tracerControl);

        return geometry;
    }
}
