package com.fps.character;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link BlockCharacterFactory}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005). Tests verify class structure, method signatures,
 * named constants, and source-level patterns.
 *
 * <p>TICKET-011-01: Verifies AC-01 through AC-09 structurally.
 */
class BlockCharacterFactoryTest {

    // ================================================================== //
    //  AC-01: Class exists in com.fps.character
    // ================================================================== //

    @Test
    void factoryClassExistsInCorrectPackage() {
        assertEquals("com.fps.character", BlockCharacterFactory.class.getPackageName(),
                "BlockCharacterFactory must be in the com.fps.character package");
    }

    @Test
    void factoryClassIsPublic() {
        assertTrue(Modifier.isPublic(BlockCharacterFactory.class.getModifiers()),
                "BlockCharacterFactory must be a public class");
    }

    @Test
    void factoryClassIsNotAbstract() {
        assertFalse(Modifier.isAbstract(BlockCharacterFactory.class.getModifiers()),
                "BlockCharacterFactory must not be abstract");
    }

    // ================================================================== //
    //  AC-07: Private constructor — utility class
    // ================================================================== //

    @Test
    void constructorIsPrivate() throws NoSuchMethodException {
        Constructor<?> constructor = BlockCharacterFactory.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()),
                "BlockCharacterFactory constructor must be private (utility class)");
    }

    @Test
    void hasExactlyOneConstructor() {
        Constructor<?>[] constructors = BlockCharacterFactory.class.getDeclaredConstructors();
        assertEquals(1, constructors.length,
                "BlockCharacterFactory must have exactly one constructor (the private no-arg)");
    }

    // ================================================================== //
    //  AC-02: createBlockCharacter method — default colors
    // ================================================================== //

    @Test
    void createBlockCharacterMethodExists() throws NoSuchMethodException {
        Method method = BlockCharacterFactory.class.getDeclaredMethod(
                "createBlockCharacter", AssetManager.class);
        assertNotNull(method,
                "BlockCharacterFactory must declare createBlockCharacter(AssetManager)");
    }

    @Test
    void createBlockCharacterIsPublicStatic() throws NoSuchMethodException {
        Method method = BlockCharacterFactory.class.getDeclaredMethod(
                "createBlockCharacter", AssetManager.class);
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "createBlockCharacter must be public");
        assertTrue(Modifier.isStatic(method.getModifiers()),
                "createBlockCharacter must be static");
    }

    @Test
    void createBlockCharacterReturnsNode() throws NoSuchMethodException {
        Method method = BlockCharacterFactory.class.getDeclaredMethod(
                "createBlockCharacter", AssetManager.class);
        assertEquals(Node.class, method.getReturnType(),
                "createBlockCharacter must return com.jme3.scene.Node");
    }

    // ================================================================== //
    //  AC-08: Overloaded method with custom colors
    // ================================================================== //

    @Test
    void createBlockCharacterWithColorsMethodExists() throws NoSuchMethodException {
        Method method = BlockCharacterFactory.class.getDeclaredMethod(
                "createBlockCharacter", AssetManager.class,
                ColorRGBA.class, ColorRGBA.class,
                ColorRGBA.class, ColorRGBA.class);
        assertNotNull(method,
                "BlockCharacterFactory must declare createBlockCharacter(AssetManager, ColorRGBA x4)");
    }

    @Test
    void createBlockCharacterWithColorsIsPublicStatic() throws NoSuchMethodException {
        Method method = BlockCharacterFactory.class.getDeclaredMethod(
                "createBlockCharacter", AssetManager.class,
                ColorRGBA.class, ColorRGBA.class,
                ColorRGBA.class, ColorRGBA.class);
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "createBlockCharacter (with colors) must be public");
        assertTrue(Modifier.isStatic(method.getModifiers()),
                "createBlockCharacter (with colors) must be static");
    }

    @Test
    void createBlockCharacterWithColorsReturnsNode() throws NoSuchMethodException {
        Method method = BlockCharacterFactory.class.getDeclaredMethod(
                "createBlockCharacter", AssetManager.class,
                ColorRGBA.class, ColorRGBA.class,
                ColorRGBA.class, ColorRGBA.class);
        assertEquals(Node.class, method.getReturnType(),
                "createBlockCharacter (with colors) must return Node");
    }

    // ================================================================== //
    //  AC-09: Private createLightingMaterial helper
    // ================================================================== //

    @Test
    void createLightingMaterialMethodExists() throws NoSuchMethodException {
        Method method = BlockCharacterFactory.class.getDeclaredMethod(
                "createLightingMaterial", AssetManager.class, ColorRGBA.class);
        assertNotNull(method,
                "BlockCharacterFactory must declare createLightingMaterial(AssetManager, ColorRGBA)");
        assertTrue(Modifier.isPrivate(method.getModifiers()),
                "createLightingMaterial must be private");
        assertTrue(Modifier.isStatic(method.getModifiers()),
                "createLightingMaterial must be static");
    }

    // ================================================================== //
    //  AC-06: Named String constants for node/geometry names
    // ================================================================== //

    @Test
    void hasCharacterNodeConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("CHARACTER_NODE"), "CHARACTER_NODE");
    }

    @Test
    void hasHeadConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("HEAD"), "HEAD");
    }

    @Test
    void hasBodyConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("BODY"), "BODY");
    }

    @Test
    void hasLeftArmPivotConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("LEFT_ARM_PIVOT"), "LEFT_ARM_PIVOT");
    }

    @Test
    void hasRightArmPivotConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("RIGHT_ARM_PIVOT"), "RIGHT_ARM_PIVOT");
    }

    @Test
    void hasLeftArmConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("LEFT_ARM"), "LEFT_ARM");
    }

    @Test
    void hasRightArmConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("RIGHT_ARM"), "RIGHT_ARM");
    }

    @Test
    void hasLeftLegPivotConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("LEFT_LEG_PIVOT"), "LEFT_LEG_PIVOT");
    }

    @Test
    void hasRightLegPivotConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("RIGHT_LEG_PIVOT"), "RIGHT_LEG_PIVOT");
    }

    @Test
    void hasLeftLegConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("LEFT_LEG"), "LEFT_LEG");
    }

    @Test
    void hasRightLegConstant() throws NoSuchFieldException {
        assertPublicStaticFinalString(
                BlockCharacterFactory.class.getField("RIGHT_LEG"), "RIGHT_LEG");
    }

    // ================================================================== //
    //  AC-06: Constant values match expected names
    // ================================================================== //

    @Test
    void constantValuesAreCorrect() {
        assertEquals("BlockCharacter", BlockCharacterFactory.CHARACTER_NODE);
        assertEquals("Head", BlockCharacterFactory.HEAD);
        assertEquals("Body", BlockCharacterFactory.BODY);
        assertEquals("LeftArmPivot", BlockCharacterFactory.LEFT_ARM_PIVOT);
        assertEquals("RightArmPivot", BlockCharacterFactory.RIGHT_ARM_PIVOT);
        assertEquals("LeftArm", BlockCharacterFactory.LEFT_ARM);
        assertEquals("RightArm", BlockCharacterFactory.RIGHT_ARM);
        assertEquals("LeftLegPivot", BlockCharacterFactory.LEFT_LEG_PIVOT);
        assertEquals("RightLegPivot", BlockCharacterFactory.RIGHT_LEG_PIVOT);
        assertEquals("LeftLeg", BlockCharacterFactory.LEFT_LEG);
        assertEquals("RightLeg", BlockCharacterFactory.RIGHT_LEG);
    }

    // ================================================================== //
    //  AC-09: Source-level verification — Lighting.j3md usage
    // ================================================================== //

    @Test
    void sourceUsesLightingMaterial() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        assertTrue(Files.exists(source),
                "BlockCharacterFactory.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("Common/MatDefs/Light/Lighting.j3md"),
                "BlockCharacterFactory must use Lighting.j3md material (KL-020)");
    }

    @Test
    void sourceSetsUseMaterialColors() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"UseMaterialColors\""),
                "BlockCharacterFactory must set UseMaterialColors parameter (KL-020)");
    }

    @Test
    void sourceSetsDiffuseColor() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"Diffuse\""),
                "BlockCharacterFactory must set Diffuse color parameter (KL-020)");
    }

    @Test
    void sourceSetsAmbientColor() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"Ambient\""),
                "BlockCharacterFactory must set Ambient color parameter (KL-020)");
    }

    // ================================================================== //
    //  AC-03 & AC-09: Source-level verification — pivot Node pattern
    // ================================================================== //

    @Test
    void sourceCreatesPivotNodes() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new Node(LEFT_ARM_PIVOT)"),
                "BlockCharacterFactory must create LeftArmPivot Node");
        assertTrue(content.contains("new Node(RIGHT_ARM_PIVOT)"),
                "BlockCharacterFactory must create RightArmPivot Node");
        assertTrue(content.contains("new Node(LEFT_LEG_PIVOT)"),
                "BlockCharacterFactory must create LeftLegPivot Node");
        assertTrue(content.contains("new Node(RIGHT_LEG_PIVOT)"),
                "BlockCharacterFactory must create RightLegPivot Node");
    }

    @Test
    void sourceCreatesLimbGeometries() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new Geometry(LEFT_ARM"),
                "BlockCharacterFactory must create LeftArm Geometry");
        assertTrue(content.contains("new Geometry(RIGHT_ARM"),
                "BlockCharacterFactory must create RightArm Geometry");
        assertTrue(content.contains("new Geometry(LEFT_LEG"),
                "BlockCharacterFactory must create LeftLeg Geometry");
        assertTrue(content.contains("new Geometry(RIGHT_LEG"),
                "BlockCharacterFactory must create RightLeg Geometry");
    }

    @Test
    void sourceCreatesHeadAndBodyGeometries() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new Geometry(HEAD"),
                "BlockCharacterFactory must create Head Geometry");
        assertTrue(content.contains("new Geometry(BODY"),
                "BlockCharacterFactory must create Body Geometry");
    }

    @Test
    void sourceAttachesLimbsAsPivotChildren() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        // Verify limbs are attached to pivot nodes, not directly to the character node
        assertTrue(content.contains("leftArmPivot.attachChild(leftArm)"),
                "Left arm must be a child of leftArmPivot");
        assertTrue(content.contains("rightArmPivot.attachChild(rightArm)"),
                "Right arm must be a child of rightArmPivot");
        assertTrue(content.contains("leftLegPivot.attachChild(leftLeg)"),
                "Left leg must be a child of leftLegPivot");
        assertTrue(content.contains("rightLegPivot.attachChild(rightLeg)"),
                "Right leg must be a child of rightLegPivot");
    }

    @Test
    void sourceAttachesPivotsToCharacterNode() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("characterNode.attachChild(leftArmPivot)"),
                "leftArmPivot must be attached to characterNode");
        assertTrue(content.contains("characterNode.attachChild(rightArmPivot)"),
                "rightArmPivot must be attached to characterNode");
        assertTrue(content.contains("characterNode.attachChild(leftLegPivot)"),
                "leftLegPivot must be attached to characterNode");
        assertTrue(content.contains("characterNode.attachChild(rightLegPivot)"),
                "rightLegPivot must be attached to characterNode");
    }

    // ================================================================== //
    //  AC-09: Source-level — distinct colors per body part
    // ================================================================== //

    @Test
    void sourceHasDistinctDefaultColors() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("DEFAULT_HEAD_COLOR"),
                "BlockCharacterFactory must define DEFAULT_HEAD_COLOR");
        assertTrue(content.contains("DEFAULT_BODY_COLOR"),
                "BlockCharacterFactory must define DEFAULT_BODY_COLOR");
        assertTrue(content.contains("DEFAULT_ARM_COLOR"),
                "BlockCharacterFactory must define DEFAULT_ARM_COLOR");
        assertTrue(content.contains("DEFAULT_LEG_COLOR"),
                "BlockCharacterFactory must define DEFAULT_LEG_COLOR");
    }

    // ================================================================== //
    //  AC-09: Source-level — limb offset pattern (pendulum swing)
    // ================================================================== //

    @Test
    void sourceOffsetsLimbsDownwardFromPivot() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/BlockCharacterFactory.java");
        String content = Files.readString(source);
        // Limbs must be offset by -LIMB_HEIGHT/2 in Y from their pivot
        assertTrue(content.contains("-LIMB_HEIGHT / 2f"),
                "Limb geometry must be offset downward by half limb height from pivot");
    }

    // ================================================================== //
    //  Helper
    // ================================================================== //

    private void assertPublicStaticFinalString(Field field, String name) {
        assertTrue(Modifier.isPublic(field.getModifiers()),
                name + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                name + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                name + " must be final");
        assertEquals(String.class, field.getType(),
                name + " must be of type String");
    }
}
