package com.fps.player;

import com.jme3.app.state.BaseAppState;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link PlayerControlState} — verifies class hierarchy,
 * interface implementation, public API, and constant declarations without
 * starting the jME rendering pipeline.
 */
class PlayerControlStateTest {

    @Test
    void extendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(PlayerControlState.class),
                "PlayerControlState must extend BaseAppState");
    }

    @Test
    void implementsActionListener() {
        assertTrue(ActionListener.class.isAssignableFrom(PlayerControlState.class),
                "PlayerControlState must implement ActionListener");
    }

    @Test
    void implementsAnalogListener() {
        assertTrue(AnalogListener.class.isAssignableFrom(PlayerControlState.class),
                "PlayerControlState must implement AnalogListener");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(PlayerControlState.class.getModifiers()),
                "PlayerControlState must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(PlayerControlState.class.getModifiers()),
                "PlayerControlState must not be abstract");
    }

    @Test
    void canBeInstantiated() {
        PlayerControlState state = new PlayerControlState();
        assertNotNull(state, "PlayerControlState instance should be created successfully");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.player", PlayerControlState.class.getPackageName(),
                "PlayerControlState must be in the com.fps.player package");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "PlayerControlState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "PlayerControlState must override cleanup(Application)");
    }

    @Test
    void declaresUpdateMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getDeclaredMethod("update", float.class);
        assertNotNull(method, "PlayerControlState must override update(float)");
    }

    // ------------------------------------------------------------------ //
    //  Listener interface methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresOnActionMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getMethod("onAction",
                String.class, boolean.class, float.class);
        assertNotNull(method, "PlayerControlState must implement onAction(String, boolean, float)");
    }

    @Test
    void declaresOnAnalogMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getMethod("onAnalog",
                String.class, float.class, float.class);
        assertNotNull(method, "PlayerControlState must implement onAnalog(String, float, float)");
    }

    // ------------------------------------------------------------------ //
    //  Constants
    // ------------------------------------------------------------------ //

    @Test
    void hasEyeHeightConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("EYE_HEIGHT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "EYE_HEIGHT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "EYE_HEIGHT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "EYE_HEIGHT must be final");
        assertEquals(float.class, field.getType(), "EYE_HEIGHT must be of type float");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "EYE_HEIGHT must be positive");
        assertTrue(value < 5f, "EYE_HEIGHT should be a reasonable human eye height (< 5m)");
    }

    // ------------------------------------------------------------------ //
    //  Cross-reference: uses PlayerInputState constants
    // ------------------------------------------------------------------ //

    @Test
    void playerInputStateConstantsAreAccessible() {
        // Verify that PlayerControlState can reference the mapping constants
        // from PlayerInputState. This test ensures the coupling contract.
        assertNotNull(PlayerInputState.MAPPING_MOVE_FORWARD);
        assertNotNull(PlayerInputState.MAPPING_MOVE_BACKWARD);
        assertNotNull(PlayerInputState.MAPPING_MOVE_LEFT);
        assertNotNull(PlayerInputState.MAPPING_MOVE_RIGHT);
        assertNotNull(PlayerInputState.MAPPING_LOOK_LEFT);
        assertNotNull(PlayerInputState.MAPPING_LOOK_RIGHT);
        assertNotNull(PlayerInputState.MAPPING_LOOK_UP);
        assertNotNull(PlayerInputState.MAPPING_LOOK_DOWN);
        assertNotNull(PlayerInputState.ALL_MAPPINGS);
        assertTrue(PlayerInputState.MOVE_SPEED > 0f);
        assertTrue(PlayerInputState.MOUSE_SENSITIVITY > 0f);
    }
}
