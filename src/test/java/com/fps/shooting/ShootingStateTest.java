package com.fps.shooting;

import com.jme3.app.state.BaseAppState;
import com.jme3.input.controls.ActionListener;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link ShootingState} — verifies class hierarchy,
 * interface implementation, public API, and constant declarations without
 * starting the jME rendering pipeline.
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
}
