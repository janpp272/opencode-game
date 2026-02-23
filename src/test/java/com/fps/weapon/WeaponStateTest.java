package com.fps.weapon;

import com.jme3.app.state.BaseAppState;
import com.jme3.audio.AudioNode;
import com.jme3.input.controls.ActionListener;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link WeaponState} — verifies class hierarchy,
 * interface implementation, public API, constant declarations, audio resource,
 * and ShootingState deletion without starting the jME rendering pipeline (KL-005).
 */
class WeaponStateTest {

    // ------------------------------------------------------------------ //
    //  Class hierarchy and modifiers
    // ------------------------------------------------------------------ //

    @Test
    void extendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(WeaponState.class),
                "WeaponState must extend BaseAppState");
    }

    @Test
    void implementsActionListener() {
        assertTrue(ActionListener.class.isAssignableFrom(WeaponState.class),
                "WeaponState must implement ActionListener");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(WeaponState.class.getModifiers()),
                "WeaponState must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(WeaponState.class.getModifiers()),
                "WeaponState must not be abstract");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.weapon", WeaponState.class.getPackageName(),
                "WeaponState must be in the com.fps.weapon package");
    }

    // ------------------------------------------------------------------ //
    //  Constants
    // ------------------------------------------------------------------ //

    @Test
    void hasMappingShootConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = WeaponState.class.getField("MAPPING_SHOOT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_SHOOT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_SHOOT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_SHOOT must be final");
        assertEquals(String.class, field.getType(), "MAPPING_SHOOT must be of type String");

        String value = (String) field.get(null);
        assertNotNull(value, "MAPPING_SHOOT must not be null");
        assertEquals("Shoot", value, "MAPPING_SHOOT must equal \"Shoot\"");
    }

    @Test
    void hasMappingReloadConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = WeaponState.class.getField("MAPPING_RELOAD");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_RELOAD must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_RELOAD must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_RELOAD must be final");
        assertEquals(String.class, field.getType(), "MAPPING_RELOAD must be of type String");

        String value = (String) field.get(null);
        assertNotNull(value, "MAPPING_RELOAD must not be null");
        assertEquals("Reload", value, "MAPPING_RELOAD must equal \"Reload\"");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "WeaponState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "WeaponState must override cleanup(Application)");
    }

    @Test
    void declaresUpdateMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getDeclaredMethod("update", float.class);
        assertNotNull(method, "WeaponState must override update(float)");
    }

    // ------------------------------------------------------------------ //
    //  ActionListener interface
    // ------------------------------------------------------------------ //

    @Test
    void declaresOnActionMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getMethod("onAction",
                String.class, boolean.class, float.class);
        assertNotNull(method, "WeaponState must implement onAction(String, boolean, float)");
    }

    // ------------------------------------------------------------------ //
    //  Audio resource
    // ------------------------------------------------------------------ //

    @Test
    void shotSoundResourceExistsOnClasspath() {
        InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("Sounds/shot.wav");
        assertNotNull(stream, "Sounds/shot.wav must exist on the classpath");
    }

    // ------------------------------------------------------------------ //
    //  ShootingState deletion verification
    // ------------------------------------------------------------------ //

    @Test
    void shootingStateClassDoesNotExist() {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.fps.shooting.ShootingState"),
                "ShootingState must not exist — it has been replaced by WeaponState");
    }

    @Test
    void mainSourceDoesNotContainShootingState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java source file must exist");
        String content = Files.readString(mainSource);
        assertFalse(content.contains("ShootingState"),
                "Main.java must not reference ShootingState — it has been replaced by WeaponState");
    }
}
