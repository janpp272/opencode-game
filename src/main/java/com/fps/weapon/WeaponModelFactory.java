package com.fps.weapon;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;

/**
 * Factory for creating 3D weapon models from basic geometry.
 *
 * <p>All models are built programmatically using jME primitives (Box)
 * and use {@code Lighting.j3md} materials with {@code UseMaterialColors},
 * {@code Diffuse}, and {@code Ambient} parameters set (KL-020).
 *
 * <p>No external model files or textures are loaded — everything is
 * procedural so the game can run without asset files for weapons.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-007-14: 3D handgun model from basic geometry (body, grip, barrel)</li>
 *   <li>KL-020: Lighting.j3md with UseMaterialColors + Diffuse + Ambient</li>
 * </ul>
 */
public class WeaponModelFactory {

    /** Private constructor — utility class. */
    private WeaponModelFactory() {
    }

    /**
     * Creates a handgun model {@link Node} from basic geometry.
     *
     * <p>The returned node contains at least three child geometries:
     * <ul>
     *   <li><b>Body</b> — the main slide / receiver of the handgun</li>
     *   <li><b>Grip</b> — a vertical handle below the body</li>
     *   <li><b>Barrel</b> — a thin box extending forward from the body</li>
     * </ul>
     *
     * @param assetManager the application's asset manager (for material creation)
     * @return a new {@link Node} named "HandgunModel" with the assembled geometry
     */
    public static Node createHandgunModel(AssetManager assetManager) {
        Node weaponNode = new Node("HandgunModel");

        // Body — elongated box representing the slide / receiver
        Box bodyBox = new Box(0.15f, 0.08f, 0.25f);
        Geometry body = new Geometry("Body", bodyBox);
        body.setMaterial(createLightingMaterial(assetManager,
                new ColorRGBA(0.3f, 0.3f, 0.3f, 1f)));
        weaponNode.attachChild(body);

        // Grip — vertical box below and slightly behind the body
        Box gripBox = new Box(0.06f, 0.12f, 0.08f);
        Geometry grip = new Geometry("Grip", gripBox);
        grip.setMaterial(createLightingMaterial(assetManager,
                new ColorRGBA(0.2f, 0.15f, 0.1f, 1f)));
        grip.setLocalTranslation(0f, -0.18f, -0.05f);
        weaponNode.attachChild(grip);

        // Barrel — thin box extending forward from the body
        Box barrelBox = new Box(0.03f, 0.03f, 0.2f);
        Geometry barrel = new Geometry("Barrel", barrelBox);
        barrel.setMaterial(createLightingMaterial(assetManager,
                new ColorRGBA(0.25f, 0.25f, 0.25f, 1f)));
        barrel.setLocalTranslation(0f, 0.02f, 0.4f);
        weaponNode.attachChild(barrel);

        return weaponNode;
    }

    /**
     * Creates a {@code Lighting.j3md} material with the given diffuse/ambient
     * colour.
     *
     * <p>Sets:
     * <ul>
     *   <li>{@code UseMaterialColors = true}</li>
     *   <li>{@code Diffuse = color}</li>
     *   <li>{@code Ambient = color}</li>
     * </ul>
     *
     * @param assetManager the application's asset manager
     * @param color        the RGBA colour for diffuse and ambient
     * @return a configured {@link Material}
     */
    private static Material createLightingMaterial(AssetManager assetManager,
                                                   ColorRGBA color) {
        Material mat = new Material(assetManager,
                "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", color);
        mat.setColor("Ambient", color);
        return mat;
    }
}
