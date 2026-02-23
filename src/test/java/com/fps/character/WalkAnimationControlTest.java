package com.fps.character;

import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link WalkAnimationControl}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005). Tests verify class structure, method signatures,
 * named constants, and source-level patterns.
 *
 * <p>TICKET-011-02: Verifies AC-01 through AC-08 structurally.
 */
class WalkAnimationControlTest {

    // ================================================================== //
    //  AC-01: Class exists in com.fps.character and extends AbstractControl
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.character", WalkAnimationControl.class.getPackageName(),
                "WalkAnimationControl must be in the com.fps.character package");
    }

    @Test
    void classIsPublic() {
        assertTrue(Modifier.isPublic(WalkAnimationControl.class.getModifiers()),
                "WalkAnimationControl must be a public class");
    }

    @Test
    void classExtendsAbstractControl() {
        assertTrue(AbstractControl.class.isAssignableFrom(WalkAnimationControl.class),
                "WalkAnimationControl must extend AbstractControl");
    }

    @Test
    void classIsNotAbstract() {
        assertFalse(Modifier.isAbstract(WalkAnimationControl.class.getModifiers()),
                "WalkAnimationControl must not be abstract (it is a concrete control)");
    }

    // ================================================================== //
    //  AC-02: controlUpdate method exists
    // ================================================================== //

    @Test
    void controlUpdateMethodExists() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod(
                "controlUpdate", float.class);
        assertNotNull(method,
                "WalkAnimationControl must declare controlUpdate(float)");
    }

    @Test
    void controlUpdateIsProtected() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod(
                "controlUpdate", float.class);
        assertTrue(Modifier.isProtected(method.getModifiers()),
                "controlUpdate must be protected (overrides AbstractControl)");
    }

    @Test
    void controlUpdateReturnsVoid() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod(
                "controlUpdate", float.class);
        assertEquals(void.class, method.getReturnType(),
                "controlUpdate must return void");
    }

    // ================================================================== //
    //  AC-04: setWalking method exists
    // ================================================================== //

    @Test
    void setWalkingMethodExists() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod(
                "setWalking", boolean.class);
        assertNotNull(method,
                "WalkAnimationControl must declare setWalking(boolean)");
    }

    @Test
    void setWalkingIsPublic() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod(
                "setWalking", boolean.class);
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "setWalking must be public");
    }

    @Test
    void setWalkingReturnsVoid() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod(
                "setWalking", boolean.class);
        assertEquals(void.class, method.getReturnType(),
                "setWalking must return void");
    }

    @Test
    void isWalkingMethodExists() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod("isWalking");
        assertNotNull(method,
                "WalkAnimationControl must declare isWalking()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "isWalking must be public");
        assertEquals(boolean.class, method.getReturnType(),
                "isWalking must return boolean");
    }

    // ================================================================== //
    //  controlRender method exists (required by AbstractControl)
    // ================================================================== //

    @Test
    void controlRenderMethodExists() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod(
                "controlRender", RenderManager.class, ViewPort.class);
        assertNotNull(method,
                "WalkAnimationControl must declare controlRender(RenderManager, ViewPort)");
    }

    @Test
    void controlRenderIsProtected() throws NoSuchMethodException {
        Method method = WalkAnimationControl.class.getDeclaredMethod(
                "controlRender", RenderManager.class, ViewPort.class);
        assertTrue(Modifier.isProtected(method.getModifiers()),
                "controlRender must be protected (overrides AbstractControl)");
    }

    // ================================================================== //
    //  AC-05: Swing constants exist
    // ================================================================== //

    @Test
    void hasMaxSwingAngleConstant() throws NoSuchFieldException {
        Field field = WalkAnimationControl.class.getField("MAX_SWING_ANGLE");
        assertPublicStaticFinalFloat(field, "MAX_SWING_ANGLE");
    }

    @Test
    void maxSwingAngleValueIsApproximatelyHalf() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = WalkAnimationControl.class.getField("MAX_SWING_ANGLE");
        float value = field.getFloat(null);
        assertEquals(0.5f, value, 0.01f,
                "MAX_SWING_ANGLE should be approximately 0.5 radians");
    }

    @Test
    void hasSwingSpeedConstant() throws NoSuchFieldException {
        Field field = WalkAnimationControl.class.getField("SWING_SPEED");
        assertPublicStaticFinalFloat(field, "SWING_SPEED");
    }

    @Test
    void swingSpeedValueIsApproximatelySix() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = WalkAnimationControl.class.getField("SWING_SPEED");
        float value = field.getFloat(null);
        assertEquals(6.0f, value, 0.01f,
                "SWING_SPEED should be approximately 6.0");
    }

    // ================================================================== //
    //  AC-07 (P3, optional): Head bob constants
    // ================================================================== //

    @Test
    void hasHeadBobAngleConstant() throws NoSuchFieldException {
        Field field = WalkAnimationControl.class.getField("HEAD_BOB_ANGLE");
        assertPublicStaticFinalFloat(field, "HEAD_BOB_ANGLE");
    }

    @Test
    void hasHeadBobSpeedConstant() throws NoSuchFieldException {
        Field field = WalkAnimationControl.class.getField("HEAD_BOB_SPEED");
        assertPublicStaticFinalFloat(field, "HEAD_BOB_SPEED");
    }

    // ================================================================== //
    //  AC-06: Source-level — uses BlockCharacterFactory constants
    // ================================================================== //

    @Test
    void sourceUsesFactoryLeftArmPivotConstant() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("BlockCharacterFactory.LEFT_ARM_PIVOT"),
                "WalkAnimationControl must reference BlockCharacterFactory.LEFT_ARM_PIVOT");
    }

    @Test
    void sourceUsesFactoryRightArmPivotConstant() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("BlockCharacterFactory.RIGHT_ARM_PIVOT"),
                "WalkAnimationControl must reference BlockCharacterFactory.RIGHT_ARM_PIVOT");
    }

    @Test
    void sourceUsesFactoryLeftLegPivotConstant() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("BlockCharacterFactory.LEFT_LEG_PIVOT"),
                "WalkAnimationControl must reference BlockCharacterFactory.LEFT_LEG_PIVOT");
    }

    @Test
    void sourceUsesFactoryRightLegPivotConstant() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("BlockCharacterFactory.RIGHT_LEG_PIVOT"),
                "WalkAnimationControl must reference BlockCharacterFactory.RIGHT_LEG_PIVOT");
    }

    @Test
    void sourceDoesNotDuplicatePivotStrings() throws IOException {
        String content = readSourceFile();
        // The source should NOT contain hardcoded pivot name strings
        assertFalse(content.contains("\"LeftArmPivot\""),
                "WalkAnimationControl must not hardcode \"LeftArmPivot\" — use BlockCharacterFactory constant");
        assertFalse(content.contains("\"RightArmPivot\""),
                "WalkAnimationControl must not hardcode \"RightArmPivot\" — use BlockCharacterFactory constant");
        assertFalse(content.contains("\"LeftLegPivot\""),
                "WalkAnimationControl must not hardcode \"LeftLegPivot\" — use BlockCharacterFactory constant");
        assertFalse(content.contains("\"RightLegPivot\""),
                "WalkAnimationControl must not hardcode \"RightLegPivot\" — use BlockCharacterFactory constant");
    }

    // ================================================================== //
    //  AC-03: Source-level — opposition gait pattern
    // ================================================================== //

    @Test
    void sourceUsesSinForAnimation() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("Math.sin"),
                "WalkAnimationControl must use Math.sin for sinusoidal animation");
    }

    @Test
    void sourceUsesQuaternionFromAngleAxis() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("fromAngleAxis"),
                "WalkAnimationControl must use Quaternion.fromAngleAxis for rotation");
    }

    @Test
    void sourceUsesUnitXForRotation() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("Vector3f.UNIT_X"),
                "WalkAnimationControl must rotate around Vector3f.UNIT_X (forward/backward swing)");
    }

    @Test
    void sourceUsesOppositeAnglesForOppositionGait() throws IOException {
        String content = readSourceFile();
        // There should be both positive and negative angle application
        assertTrue(content.contains("-angle") || content.contains("- angle"),
                "WalkAnimationControl must apply negative angle for opposition gait");
    }

    // ================================================================== //
    //  AC-04: Source-level — setWalking resets to identity
    // ================================================================== //

    @Test
    void sourceResetsToIdentityWhenNotWalking() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("Quaternion.IDENTITY"),
                "WalkAnimationControl must reset rotations to Quaternion.IDENTITY");
    }

    @Test
    void sourceResetsAnimTimeWhenNotWalking() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("animTime = 0") || content.contains("animTime=0"),
                "WalkAnimationControl must reset animTime to 0 when walking is disabled");
    }

    // ================================================================== //
    //  Source-level — imports BlockCharacterFactory
    // ================================================================== //

    @Test
    void sourceImportsBlockCharacterFactory() throws IOException {
        String content = readSourceFile();
        // Since they're in the same package, no import is needed —
        // verify the class is referenced directly
        assertTrue(content.contains("BlockCharacterFactory"),
                "WalkAnimationControl must reference BlockCharacterFactory");
    }

    // ================================================================== //
    //  Source-level — extends AbstractControl
    // ================================================================== //

    @Test
    void sourceExtendsAbstractControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("extends AbstractControl"),
                "WalkAnimationControl source must declare 'extends AbstractControl'");
    }

    // ================================================================== //
    //  Helpers
    // ================================================================== //

    private void assertPublicStaticFinalFloat(Field field, String name) {
        assertTrue(Modifier.isPublic(field.getModifiers()),
                name + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                name + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                name + " must be final");
        assertEquals(float.class, field.getType(),
                name + " must be of type float");
    }

    private String readSourceFile() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/character/WalkAnimationControl.java");
        assertTrue(Files.exists(source),
                "WalkAnimationControl.java source must exist");
        return Files.readString(source);
    }
}
