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
 * Structural tests for {@link PlayerInputState} — verifies class hierarchy,
 * public API, and constant declarations without starting the jME rendering
 * pipeline.
 */
class PlayerInputStateTest {

    @Test
    void extendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(PlayerInputState.class),
                "PlayerInputState must extend BaseAppState");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(PlayerInputState.class.getModifiers()),
                "PlayerInputState must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(PlayerInputState.class.getModifiers()),
                "PlayerInputState must not be abstract");
    }

    @Test
    void canBeInstantiated() {
        PlayerInputState state = new PlayerInputState();
        assertNotNull(state, "PlayerInputState instance should be created successfully");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.player", PlayerInputState.class.getPackageName(),
                "PlayerInputState must be in the com.fps.player package");
    }

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = PlayerInputState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "PlayerInputState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = PlayerInputState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "PlayerInputState must override cleanup(Application)");
    }

    // ------------------------------------------------------------------ //
    //  Mapping name constants
    // ------------------------------------------------------------------ //

    @Test
    void hasMoveForwardConstant() throws NoSuchFieldException {
        assertMappingConstant("MAPPING_MOVE_FORWARD", "MoveForward");
    }

    @Test
    void hasMoveBackwardConstant() throws NoSuchFieldException {
        assertMappingConstant("MAPPING_MOVE_BACKWARD", "MoveBackward");
    }

    @Test
    void hasMoveLeftConstant() throws NoSuchFieldException {
        assertMappingConstant("MAPPING_MOVE_LEFT", "MoveLeft");
    }

    @Test
    void hasMoveRightConstant() throws NoSuchFieldException {
        assertMappingConstant("MAPPING_MOVE_RIGHT", "MoveRight");
    }

    @Test
    void hasLookLeftConstant() throws NoSuchFieldException {
        assertMappingConstant("MAPPING_LOOK_LEFT", "LookLeft");
    }

    @Test
    void hasLookRightConstant() throws NoSuchFieldException {
        assertMappingConstant("MAPPING_LOOK_RIGHT", "LookRight");
    }

    @Test
    void hasLookUpConstant() throws NoSuchFieldException {
        assertMappingConstant("MAPPING_LOOK_UP", "LookUp");
    }

    @Test
    void hasLookDownConstant() throws NoSuchFieldException {
        assertMappingConstant("MAPPING_LOOK_DOWN", "LookDown");
    }

    // ------------------------------------------------------------------ //
    //  Tuning constants
    // ------------------------------------------------------------------ //

    @Test
    void moveSpeedMigratedToPlayerControlState() {
        // MOVE_SPEED was migrated from PlayerInputState to PlayerControlState
        // per SA guidance (TICKET-004-02). Verify it no longer exists here.
        assertThrows(NoSuchFieldException.class,
                () -> PlayerInputState.class.getField("MOVE_SPEED"),
                "MOVE_SPEED should have been migrated to PlayerControlState");
        // Verify it exists in PlayerControlState instead
        assertDoesNotThrow(
                () -> PlayerControlState.class.getField("MOVE_SPEED"),
                "MOVE_SPEED must exist in PlayerControlState after migration");
    }

    @Test
    void hasMouseSensitivityConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerInputState.class.getField("MOUSE_SENSITIVITY");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MOUSE_SENSITIVITY must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MOUSE_SENSITIVITY must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MOUSE_SENSITIVITY must be final");
        assertEquals(float.class, field.getType(), "MOUSE_SENSITIVITY must be of type float");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "MOUSE_SENSITIVITY must be positive");
    }

    // ------------------------------------------------------------------ //
    //  ALL_MAPPINGS convenience array
    // ------------------------------------------------------------------ //

    @Test
    void allMappingsContainsAllEightMappings() {
        String[] all = PlayerInputState.ALL_MAPPINGS;
        assertNotNull(all, "ALL_MAPPINGS must not be null");
        assertEquals(8, all.length, "ALL_MAPPINGS must contain exactly 8 entries");
    }

    @Test
    void allMappingsContainsExpectedValues() {
        String[] all = PlayerInputState.ALL_MAPPINGS;
        assertNotNull(all);

        // Collect into a set for order-independent checking
        java.util.Set<String> mappingSet = java.util.Set.of(all);
        assertTrue(mappingSet.contains(PlayerInputState.MAPPING_MOVE_FORWARD));
        assertTrue(mappingSet.contains(PlayerInputState.MAPPING_MOVE_BACKWARD));
        assertTrue(mappingSet.contains(PlayerInputState.MAPPING_MOVE_LEFT));
        assertTrue(mappingSet.contains(PlayerInputState.MAPPING_MOVE_RIGHT));
        assertTrue(mappingSet.contains(PlayerInputState.MAPPING_LOOK_LEFT));
        assertTrue(mappingSet.contains(PlayerInputState.MAPPING_LOOK_RIGHT));
        assertTrue(mappingSet.contains(PlayerInputState.MAPPING_LOOK_UP));
        assertTrue(mappingSet.contains(PlayerInputState.MAPPING_LOOK_DOWN));
    }

    // ------------------------------------------------------------------ //
    //  Helper
    // ------------------------------------------------------------------ //

    /**
     * Asserts that a public static final String field exists with the expected value.
     */
    private void assertMappingConstant(String fieldName, String expectedValue)
            throws NoSuchFieldException {
        Field field = PlayerInputState.class.getField(fieldName);
        assertTrue(Modifier.isPublic(field.getModifiers()),
                fieldName + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                fieldName + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                fieldName + " must be final");
        assertEquals(String.class, field.getType(),
                fieldName + " must be of type String");
        try {
            assertEquals(expectedValue, field.get(null),
                    fieldName + " must have value \"" + expectedValue + "\"");
        } catch (IllegalAccessException e) {
            fail(fieldName + " should be accessible: " + e.getMessage());
        }
    }
}
