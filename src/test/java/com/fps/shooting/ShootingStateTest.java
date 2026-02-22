package com.fps.shooting;

import com.jme3.app.state.BaseAppState;
import com.jme3.audio.AudioNode;
import com.jme3.input.controls.ActionListener;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link ShootingState} — verifies class hierarchy,
 * interface implementation, public API, constant declarations, audio field,
 * and placeholder sound resource without starting the jME rendering pipeline.
 */
class ShootingStateTest {

    @Test
    void extendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(ShootingState.class),
                "ShootingState must extend BaseAppState");
    }

    @Test
    void implementsActionListener() {
        assertTrue(ActionListener.class.isAssignableFrom(ShootingState.class),
                "ShootingState must implement ActionListener");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(ShootingState.class.getModifiers()),
                "ShootingState must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(ShootingState.class.getModifiers()),
                "ShootingState must not be abstract");
    }

    @Test
    void canBeInstantiated() {
        ShootingState state = new ShootingState();
        assertNotNull(state, "ShootingState instance should be created successfully");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.shooting", ShootingState.class.getPackageName(),
                "ShootingState must be in the com.fps.shooting package");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = ShootingState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "ShootingState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = ShootingState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "ShootingState must override cleanup(Application)");
    }

    @Test
    void declaresUpdateMethod() throws NoSuchMethodException {
        Method method = ShootingState.class.getDeclaredMethod("update", float.class);
        assertNotNull(method, "ShootingState must override update(float)");
    }

    // ------------------------------------------------------------------ //
    //  Listener interface methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresOnActionMethod() throws NoSuchMethodException {
        Method method = ShootingState.class.getMethod("onAction",
                String.class, boolean.class, float.class);
        assertNotNull(method, "ShootingState must implement onAction(String, boolean, float)");
    }

    // ------------------------------------------------------------------ //
    //  Constants
    // ------------------------------------------------------------------ //

    @Test
    void hasMappingShootConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = ShootingState.class.getField("MAPPING_SHOOT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_SHOOT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_SHOOT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_SHOOT must be final");
        assertEquals(String.class, field.getType(), "MAPPING_SHOOT must be of type String");

        String value = (String) field.get(null);
        assertNotNull(value, "MAPPING_SHOOT must not be null");
        assertFalse(value.isBlank(), "MAPPING_SHOOT must not be blank");
        assertEquals("Shoot", value, "MAPPING_SHOOT must equal \"Shoot\"");
    }

    @Test
    void hasShootCooldownConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = ShootingState.class.getField("SHOOT_COOLDOWN");
        assertTrue(Modifier.isPublic(field.getModifiers()), "SHOOT_COOLDOWN must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "SHOOT_COOLDOWN must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "SHOOT_COOLDOWN must be final");
        assertEquals(float.class, field.getType(), "SHOOT_COOLDOWN must be of type float");

        float value = (float) field.get(null);
        assertTrue(value > 0f, "SHOOT_COOLDOWN must be positive");
        assertTrue(value <= 1f, "SHOOT_COOLDOWN should be a reasonable cooldown (≤ 1 second)");
    }

    // ------------------------------------------------------------------ //
    //  Audio field and resource (TICKET-003-02)
    // ------------------------------------------------------------------ //

    @Test
    void hasShotSoundField() throws NoSuchFieldException {
        Field field = ShootingState.class.getDeclaredField("shotSound");
        assertEquals(AudioNode.class, field.getType(),
                "shotSound field must be of type AudioNode");
        assertFalse(Modifier.isStatic(field.getModifiers()),
                "shotSound must be an instance field");
    }

    @Test
    void shotSoundResourceExistsOnClasspath() {
        InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("Sounds/shot.wav");
        assertNotNull(stream, "Sounds/shot.wav must exist on the classpath");
    }

    @Test
    void shotSoundResourceIsValidWav() throws Exception {
        InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("Sounds/shot.wav");
        assertNotNull(stream, "Sounds/shot.wav must exist on the classpath");

        byte[] header = new byte[44];
        int bytesRead = stream.read(header);
        assertTrue(bytesRead >= 44, "WAV file must have at least a 44-byte header");

        // Check RIFF header magic bytes
        assertEquals('R', (char) header[0], "WAV must start with 'R'");
        assertEquals('I', (char) header[1], "WAV must start with 'RI'");
        assertEquals('F', (char) header[2], "WAV must start with 'RIF'");
        assertEquals('F', (char) header[3], "WAV must start with 'RIFF'");

        // Check WAVE format
        assertEquals('W', (char) header[8], "WAV must contain 'WAVE' format");
        assertEquals('A', (char) header[9]);
        assertEquals('V', (char) header[10]);
        assertEquals('E', (char) header[11]);

        stream.close();
    }
}
