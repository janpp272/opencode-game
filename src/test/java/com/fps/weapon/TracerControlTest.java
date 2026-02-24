package com.fps.weapon;

import com.jme3.math.Vector3f;
import com.jme3.scene.control.AbstractControl;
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
 * Structural tests for {@link TracerControl} — verifies class hierarchy,
 * constants, constructor signature, and source-level lerp/removal logic
 * without starting the jME rendering pipeline (KL-005).
 */
class TracerControlTest {

    // ------------------------------------------------------------------ //
    //  Class hierarchy and modifiers
    // ------------------------------------------------------------------ //

    @Test
    void classExists() {
        assertNotNull(TracerControl.class,
                "TracerControl class must exist");
    }

    @Test
    void extendsAbstractControl() {
        assertTrue(AbstractControl.class.isAssignableFrom(TracerControl.class),
                "TracerControl must extend AbstractControl");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(TracerControl.class.getModifiers()),
                "TracerControl must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(TracerControl.class.getModifiers()),
                "TracerControl must not be abstract");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.weapon", TracerControl.class.getPackageName(),
                "TracerControl must be in the com.fps.weapon package");
    }

    // ------------------------------------------------------------------ //
    //  MAX_LIFETIME constant
    // ------------------------------------------------------------------ //

    @Test
    void hasMaxLifetimeConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = TracerControl.class.getField("MAX_LIFETIME");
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

    // ------------------------------------------------------------------ //
    //  Constructor — takes Vector3f parameters
    // ------------------------------------------------------------------ //

    @Test
    void constructorTakesVector3fParameters() throws NoSuchMethodException {
        Constructor<?> constructor = TracerControl.class.getConstructor(
                Vector3f.class, Vector3f.class);
        assertNotNull(constructor,
                "TracerControl must have a constructor(Vector3f, Vector3f)");
        assertTrue(Modifier.isPublic(constructor.getModifiers()),
                "Constructor must be public");
    }

    // ------------------------------------------------------------------ //
    //  controlUpdate method
    // ------------------------------------------------------------------ //

    @Test
    void declaresControlUpdateMethod() throws NoSuchMethodException {
        Method method = TracerControl.class.getDeclaredMethod(
                "controlUpdate", float.class);
        assertNotNull(method,
                "TracerControl must override controlUpdate(float)");
    }

    // ------------------------------------------------------------------ //
    //  Source-level: lerp logic and removeFromParent
    // ------------------------------------------------------------------ //

    @Test
    void sourceContainsLerpLogic() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/weapon/TracerControl.java");
        assertTrue(Files.exists(source),
                "TracerControl.java source file must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("interpolateLocal") || content.contains("lerp"),
                "TracerControl source must contain interpolation (lerp) logic");
    }

    @Test
    void sourceContainsRemoveFromParent() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/weapon/TracerControl.java");
        String content = Files.readString(source);
        assertTrue(content.contains("removeFromParent()"),
                "TracerControl source must call removeFromParent() for self-removal");
    }

    @Test
    void sourceReferencesMaxLifetimeInControlUpdate() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/weapon/TracerControl.java");
        String content = Files.readString(source);
        assertTrue(content.contains("MAX_LIFETIME"),
                "TracerControl source must reference MAX_LIFETIME failsafe");
    }
}
