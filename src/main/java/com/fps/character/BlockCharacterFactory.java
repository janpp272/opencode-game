package com.fps.character;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;

/**
 * Factory for creating Minecraft-style block character models from basic geometry.
 *
 * <p>The character is assembled as a {@link Node} hierarchy with a head, body,
 * two arm pivots (with arm geometry children), and two leg pivots (with leg
 * geometry children). Each limb uses a <b>pivot Node pattern</b>: the pivot
 * is positioned at the joint (shoulder or hip), and the limb geometry is a
 * child offset downward by half the limb height. When the pivot is rotated
 * around the X axis, the limb swings like a pendulum from the joint.
 *
 * <p>The assembled character is approximately 1.8 units tall, matching
 * {@code PlayerControlState.CAPSULE_HEIGHT}.
 *
 * <p>All geometry uses {@code Lighting.j3md} materials with
 * {@code UseMaterialColors}, {@code Diffuse}, and {@code Ambient} parameters
 * set (KL-020). Each body part has a distinct color for visual clarity.
 *
 * <p>Follows the static factory pattern established by
 * {@code WeaponModelFactory} in {@code com.fps.weapon}.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-011-01: BlockCharacterFactory in com.fps.character</li>
 *   <li>REQ-011-02: Pivot Node hierarchy for limb animation</li>
 *   <li>REQ-011-03: Character ~1.8 units tall</li>
 *   <li>REQ-011-04: Lighting.j3md materials with distinct colors</li>
 *   <li>REQ-011-05: Static factory method with AssetManager parameter</li>
 *   <li>REQ-011-10: Named String constants for node names</li>
 *   <li>REQ-011-11: Optional color scheme support</li>
 * </ul>
 */
public class BlockCharacterFactory {

    // ================================================================== //
    //  Named constants for child node / geometry names
    // ================================================================== //

    /** Name of the root character Node. */
    public static final String CHARACTER_NODE = "BlockCharacter";

    /** Name of the head Geometry. */
    public static final String HEAD = "Head";

    /** Name of the body Geometry. */
    public static final String BODY = "Body";

    /** Name of the left arm pivot Node (at the left shoulder joint). */
    public static final String LEFT_ARM_PIVOT = "LeftArmPivot";

    /** Name of the right arm pivot Node (at the right shoulder joint). */
    public static final String RIGHT_ARM_PIVOT = "RightArmPivot";

    /** Name of the left arm Geometry (child of {@link #LEFT_ARM_PIVOT}). */
    public static final String LEFT_ARM = "LeftArm";

    /** Name of the right arm Geometry (child of {@link #RIGHT_ARM_PIVOT}). */
    public static final String RIGHT_ARM = "RightArm";

    /** Name of the left leg pivot Node (at the left hip joint). */
    public static final String LEFT_LEG_PIVOT = "LeftLegPivot";

    /** Name of the right leg pivot Node (at the right hip joint). */
    public static final String RIGHT_LEG_PIVOT = "RightLegPivot";

    /** Name of the left leg Geometry (child of {@link #LEFT_LEG_PIVOT}). */
    public static final String LEFT_LEG = "LeftLeg";

    /** Name of the right leg Geometry (child of {@link #RIGHT_LEG_PIVOT}). */
    public static final String RIGHT_LEG = "RightLeg";

    // ================================================================== //
    //  Character dimensions (full sizes, not half-extents)
    // ================================================================== //

    /** Head width/height/depth — a cube. */
    private static final float HEAD_SIZE = 0.4f;

    /** Body width (X). */
    private static final float BODY_WIDTH = 0.4f;

    /** Body height (Y). */
    private static final float BODY_HEIGHT = 0.6f;

    /** Body depth (Z). */
    private static final float BODY_DEPTH = 0.2f;

    /** Arm/leg width (X) and depth (Z). */
    private static final float LIMB_WIDTH = 0.15f;

    /** Arm/leg height (Y). */
    private static final float LIMB_HEIGHT = 0.5f;

    // ================================================================== //
    //  Vertical layout (Y positions, bottom of character at y=0)
    //
    //  Legs:  y=0.0  to y=0.5   (height 0.5)
    //  Gap:   y=0.5  to y=0.6   (hip gap 0.1)
    //  Body:  y=0.6  to y=1.2   (height 0.6)
    //  Gap:   y=1.2  to y=1.4   (neck gap 0.2)
    //  Head:  y=1.4  to y=1.8   (height 0.4)
    //
    //  Total: 1.8 units
    // ================================================================== //

    /** Y coordinate of the center of the head. */
    private static final float HEAD_CENTER_Y = 1.6f;

    /** Y coordinate of the center of the body. */
    private static final float BODY_CENTER_Y = 0.9f;

    /** Y coordinate of hip pivot nodes (top of legs / bottom of body gap). */
    private static final float HIP_PIVOT_Y = 0.6f;

    /** Y coordinate of shoulder pivot nodes (top of body). */
    private static final float SHOULDER_PIVOT_Y = 1.2f;

    /** X offset for arm pivots (body half-width + arm half-width). */
    private static final float ARM_X_OFFSET = BODY_WIDTH / 2f + LIMB_WIDTH / 2f;

    /** X offset for leg pivots (centered under body). */
    private static final float LEG_X_OFFSET = LIMB_WIDTH / 2f + 0.025f;

    // ================================================================== //
    //  Default colors
    // ================================================================== //

    /** Default head color — skin tone. */
    private static final ColorRGBA DEFAULT_HEAD_COLOR =
            new ColorRGBA(0.9f, 0.75f, 0.6f, 1f);

    /** Default body color — dark teal shirt. */
    private static final ColorRGBA DEFAULT_BODY_COLOR =
            new ColorRGBA(0.2f, 0.5f, 0.5f, 1f);

    /** Default arm color — slightly lighter teal (sleeves). */
    private static final ColorRGBA DEFAULT_ARM_COLOR =
            new ColorRGBA(0.25f, 0.55f, 0.55f, 1f);

    /** Default leg color — dark blue trousers. */
    private static final ColorRGBA DEFAULT_LEG_COLOR =
            new ColorRGBA(0.15f, 0.15f, 0.4f, 1f);

    // ================================================================== //
    //  Private constructor — utility class
    // ================================================================== //

    /** Private constructor — this is a utility class with static methods only. */
    private BlockCharacterFactory() {
    }

    // ================================================================== //
    //  Public factory methods
    // ================================================================== //

    /**
     * Creates a Minecraft-style block character model with default colors.
     *
     * <p>The returned {@link Node} hierarchy:
     * <pre>
     * BlockCharacter (Node)
     * ├── Head (Geometry)
     * ├── Body (Geometry)
     * ├── LeftArmPivot (Node)
     * │   └── LeftArm (Geometry)
     * ├── RightArmPivot (Node)
     * │   └── RightArm (Geometry)
     * ├── LeftLegPivot (Node)
     * │   └── LeftLeg (Geometry)
     * └── RightLegPivot (Node)
     *     └── RightLeg (Geometry)
     * </pre>
     *
     * @param assetManager the application's asset manager (for material creation)
     * @return a new {@link Node} named "BlockCharacter" with the assembled character
     */
    public static Node createBlockCharacter(AssetManager assetManager) {
        return createBlockCharacter(assetManager,
                DEFAULT_HEAD_COLOR, DEFAULT_BODY_COLOR,
                DEFAULT_ARM_COLOR, DEFAULT_LEG_COLOR);
    }

    /**
     * Creates a Minecraft-style block character model with custom colors.
     *
     * @param assetManager the application's asset manager (for material creation)
     * @param headColor    color for the head
     * @param bodyColor    color for the body/torso
     * @param armColor     color for both arms
     * @param legColor     color for both legs
     * @return a new {@link Node} named "BlockCharacter" with the assembled character
     */
    public static Node createBlockCharacter(AssetManager assetManager,
                                            ColorRGBA headColor,
                                            ColorRGBA bodyColor,
                                            ColorRGBA armColor,
                                            ColorRGBA legColor) {
        Node characterNode = new Node(CHARACTER_NODE);

        // -- Head --
        Box headBox = new Box(HEAD_SIZE / 2f, HEAD_SIZE / 2f, HEAD_SIZE / 2f);
        Geometry head = new Geometry(HEAD, headBox);
        head.setMaterial(createLightingMaterial(assetManager, headColor));
        head.setLocalTranslation(0f, HEAD_CENTER_Y, 0f);
        characterNode.attachChild(head);

        // -- Body --
        Box bodyBox = new Box(BODY_WIDTH / 2f, BODY_HEIGHT / 2f, BODY_DEPTH / 2f);
        Geometry body = new Geometry(BODY, bodyBox);
        body.setMaterial(createLightingMaterial(assetManager, bodyColor));
        body.setLocalTranslation(0f, BODY_CENTER_Y, 0f);
        characterNode.attachChild(body);

        // -- Left Arm (pivot at left shoulder) --
        Node leftArmPivot = new Node(LEFT_ARM_PIVOT);
        leftArmPivot.setLocalTranslation(-ARM_X_OFFSET, SHOULDER_PIVOT_Y, 0f);
        Box armBox = new Box(LIMB_WIDTH / 2f, LIMB_HEIGHT / 2f, LIMB_WIDTH / 2f);
        Geometry leftArm = new Geometry(LEFT_ARM, armBox);
        leftArm.setMaterial(createLightingMaterial(assetManager, armColor));
        leftArm.setLocalTranslation(0f, -LIMB_HEIGHT / 2f, 0f);
        leftArmPivot.attachChild(leftArm);
        characterNode.attachChild(leftArmPivot);

        // -- Right Arm (pivot at right shoulder) --
        Node rightArmPivot = new Node(RIGHT_ARM_PIVOT);
        rightArmPivot.setLocalTranslation(ARM_X_OFFSET, SHOULDER_PIVOT_Y, 0f);
        Geometry rightArm = new Geometry(RIGHT_ARM, armBox);
        rightArm.setMaterial(createLightingMaterial(assetManager, armColor));
        rightArm.setLocalTranslation(0f, -LIMB_HEIGHT / 2f, 0f);
        rightArmPivot.attachChild(rightArm);
        characterNode.attachChild(rightArmPivot);

        // -- Left Leg (pivot at left hip) --
        Node leftLegPivot = new Node(LEFT_LEG_PIVOT);
        leftLegPivot.setLocalTranslation(-LEG_X_OFFSET, HIP_PIVOT_Y, 0f);
        Box legBox = new Box(LIMB_WIDTH / 2f, LIMB_HEIGHT / 2f, LIMB_WIDTH / 2f);
        Geometry leftLeg = new Geometry(LEFT_LEG, legBox);
        leftLeg.setMaterial(createLightingMaterial(assetManager, legColor));
        leftLeg.setLocalTranslation(0f, -LIMB_HEIGHT / 2f, 0f);
        leftLegPivot.attachChild(leftLeg);
        characterNode.attachChild(leftLegPivot);

        // -- Right Leg (pivot at right hip) --
        Node rightLegPivot = new Node(RIGHT_LEG_PIVOT);
        rightLegPivot.setLocalTranslation(LEG_X_OFFSET, HIP_PIVOT_Y, 0f);
        Geometry rightLeg = new Geometry(RIGHT_LEG, legBox);
        rightLeg.setMaterial(createLightingMaterial(assetManager, legColor));
        rightLeg.setLocalTranslation(0f, -LIMB_HEIGHT / 2f, 0f);
        rightLegPivot.attachChild(rightLeg);
        characterNode.attachChild(rightLegPivot);

        return characterNode;
    }

    // ================================================================== //
    //  Private helper
    // ================================================================== //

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
