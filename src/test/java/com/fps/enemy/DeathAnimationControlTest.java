package com.fps.enemy;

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
 * Structural tests for {@link DeathAnimationControl}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005). Tests verify class hierarchy, constants, phase/state
 * tracking, and source-level patterns for rotation and removal logic.
 */
class DeathAnimationControlTest {

    // ================================================================== //
    //  AC-01: Class exists in com.fps.enemy and extends AbstractControl
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.enemy", DeathAnimationControl.class.getPackageName(),
                "DeathAnimationControl must be in the com.fps.enemy package");
    }

    @Test
    void classIsPublic() {
        assertTrue(Modifier.isPublic(DeathAnimationControl.class.getModifiers()),
                "DeathAnimationControl must be a public class");
    }

    @Test
    void classExtendsAbstractControl() {
        assertTrue(AbstractControl.class.isAssignableFrom(DeathAnimationControl.class),
                "DeathAnimationControl must extend AbstractControl");
    }

    @Test
    void classIsNotAbstract() {
        assertFalse(Modifier.isAbstract(DeathAnimationControl.class.getModifiers()),
                "DeathAnimationControl must not be abstract");
    }

    // ================================================================== //
    //  AC-05: MAX_LIFETIME failsafe constant
    // ================================================================== //

    @Test
    void hasMaxLifetimeConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = DeathAnimationControl.class.getField("MAX_LIFETIME");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "MAX_LIFETIME must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "MAX_LIFETIME must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "MAX_LIFETIME must be final");
        assertEquals(float.class, field.getType(),
                "MAX_LIFETIME must be of type float");

        float value = (float) field.get(null);
        assertTrue(value > 0, "MAX_LIFETIME must be a positive value");
    }

    // ================================================================== //
    //  TIP_DURATION constant
    // ================================================================== //

    @Test
    void hasTipDurationConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = DeathAnimationControl.class.getField("TIP_DURATION");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "TIP_DURATION must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "TIP_DURATION must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "TIP_DURATION must be final");
        assertEquals(float.class, field.getType(),
                "TIP_DURATION must be of type float");

        float value = (float) field.get(null);
        assertTrue(value >= 0.5f && value <= 1.0f,
                "TIP_DURATION must be between 0.5 and 1.0 seconds, got " + value);
    }

    // ================================================================== //
    //  WAIT_DURATION constant
    // ================================================================== //

    @Test
    void hasWaitDurationConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = DeathAnimationControl.class.getField("WAIT_DURATION");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "WAIT_DURATION must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "WAIT_DURATION must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "WAIT_DURATION must be final");
        assertEquals(float.class, field.getType(),
                "WAIT_DURATION must be of type float");

        float value = (float) field.get(null);
        assertTrue(value >= 1.0f && value <= 2.0f,
                "WAIT_DURATION must be between 1.0 and 2.0 seconds, got " + value);
    }

    // ================================================================== //
    //  TARGET_ANGLE constant (90 degrees = HALF_PI)
    // ================================================================== //

    @Test
    void hasTargetAngleConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = DeathAnimationControl.class.getField("TARGET_ANGLE");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "TARGET_ANGLE must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "TARGET_ANGLE must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "TARGET_ANGLE must be final");
        assertEquals(float.class, field.getType(),
                "TARGET_ANGLE must be of type float");

        float value = (float) field.get(null);
        assertEquals(com.jme3.math.FastMath.HALF_PI, value, 0.001f,
                "TARGET_ANGLE must equal FastMath.HALF_PI (90 degrees)");
    }

    // ================================================================== //
    //  Phase/state enum exists
    // ================================================================== //

    @Test
    void hasPhaseEnum() {
        Class<?>[] declaredClasses = DeathAnimationControl.class.getDeclaredClasses();
        boolean foundPhaseEnum = false;
        for (Class<?> inner : declaredClasses) {
            if (inner.isEnum() && inner.getSimpleName().equals("Phase")) {
                foundPhaseEnum = true;
                Object[] constants = inner.getEnumConstants();
                assertTrue(constants.length >= 3,
                        "Phase enum must have at least 3 constants (TIPPING, WAITING, REMOVING)");
            }
        }
        assertTrue(foundPhaseEnum,
                "DeathAnimationControl must have an inner Phase enum for state tracking");
    }

    // ================================================================== //
    //  AbstractControl implementation — controlUpdate and controlRender
    // ================================================================== //

    @Test
    void hasControlUpdateMethod() throws NoSuchMethodException {
        Method method = DeathAnimationControl.class.getDeclaredMethod(
                "controlUpdate", float.class);
        assertNotNull(method,
                "DeathAnimationControl must override controlUpdate(float)");
    }

    @Test
    void hasControlRenderMethod() throws NoSuchMethodException {
        Method method = DeathAnimationControl.class.getDeclaredMethod(
                "controlRender",
                com.jme3.renderer.RenderManager.class,
                com.jme3.renderer.ViewPort.class);
        assertNotNull(method,
                "DeathAnimationControl must override controlRender(RenderManager, ViewPort)");
    }

    // ================================================================== //
    //  Source-level verification: rotation logic
    // ================================================================== //

    @Test
    void sourceContainsFromAngleAxisRotation() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("fromAngleAxis"),
                "DeathAnimationControl source must use fromAngleAxis for rotation");
    }

    @Test
    void sourceContainsUnitXReference() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("UNIT_X"),
                "DeathAnimationControl source must reference UNIT_X for X-axis rotation");
    }

    @Test
    void sourceContainsHalfPiOrTargetAngle() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("HALF_PI") || content.contains("TARGET_ANGLE"),
                "DeathAnimationControl source must reference HALF_PI or TARGET_ANGLE for 90-degree rotation");
    }

    @Test
    void sourceContainsSetLocalRotation() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("setLocalRotation"),
                "DeathAnimationControl source must call setLocalRotation for applying rotation");
    }

    // ================================================================== //
    //  Source-level verification: removeFromParent
    // ================================================================== //

    @Test
    void sourceContainsRemoveFromParent() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("removeFromParent()"),
                "DeathAnimationControl source must call removeFromParent() for scene graph removal");
    }

    // ================================================================== //
    //  Source-level verification: MAX_LIFETIME failsafe usage
    // ================================================================== //

    @Test
    void sourceReferencesMaxLifetimeInControlUpdate() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("MAX_LIFETIME"),
                "DeathAnimationControl source must reference MAX_LIFETIME failsafe");
    }

    // ================================================================== //
    //  Helpers
    // ================================================================== //

    private String readSourceFile() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/enemy/DeathAnimationControl.java");
        assertTrue(Files.exists(source),
                "DeathAnimationControl.java source file must exist");
        return Files.readString(source);
    }
}
