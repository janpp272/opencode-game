package com.fps.player;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural/reflective tests for TICKET-009-01: Base Speed, Sprint/Sneak
 * Input Mappings and Processing.
 *
 * <p>Verifies constant declarations, field existence, mapping registrations,
 * and sprint priority over sneak — all without starting the jME rendering
 * pipeline (per KL-005).
 */
class SprintSneakTest {

    // ------------------------------------------------------------------ //
    //  AC-01: MOVE_SPEED equals 2.0f
    // ------------------------------------------------------------------ //

    @Test
    void moveSpeedEquals2() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("MOVE_SPEED");
        float value = (float) field.get(null);
        assertEquals(2.0f, value, "MOVE_SPEED must equal 2.0f (REQ-009-01)");
    }

    // ------------------------------------------------------------------ //
    //  AC-05: SPRINT_MULTIPLIER and SNEAK_MULTIPLIER constants
    // ------------------------------------------------------------------ //

    @Test
    void hasSprintMultiplierConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("SPRINT_MULTIPLIER");
        assertPublicStaticFinalFloat(field, "SPRINT_MULTIPLIER");
        float value = (float) field.get(null);
        assertEquals(1.3f, value, "SPRINT_MULTIPLIER must equal 1.3f (REQ-009-02)");
    }

    @Test
    void hasSneakMultiplierConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("SNEAK_MULTIPLIER");
        assertPublicStaticFinalFloat(field, "SNEAK_MULTIPLIER");
        float value = (float) field.get(null);
        assertEquals(0.5f, value, "SNEAK_MULTIPLIER must equal 0.5f (REQ-009-03)");
    }

    // ------------------------------------------------------------------ //
    //  AC-02/AC-03: Speed calculations
    // ------------------------------------------------------------------ //

    @Test
    void sprintSpeedIs2Point6() throws NoSuchFieldException, IllegalAccessException {
        float moveSpeed = (float) PlayerControlState.class.getField("MOVE_SPEED").get(null);
        float sprintMul = (float) PlayerControlState.class.getField("SPRINT_MULTIPLIER").get(null);
        assertEquals(2.6f, moveSpeed * sprintMul, 0.001f,
                "Sprint speed must be 2.6 units/sec (2.0 * 1.3)");
    }

    @Test
    void sneakSpeedIs1Point0() throws NoSuchFieldException, IllegalAccessException {
        float moveSpeed = (float) PlayerControlState.class.getField("MOVE_SPEED").get(null);
        float sneakMul = (float) PlayerControlState.class.getField("SNEAK_MULTIPLIER").get(null);
        assertEquals(1.0f, moveSpeed * sneakMul, 0.001f,
                "Sneak speed must be 1.0 units/sec (2.0 * 0.5)");
    }

    // ------------------------------------------------------------------ //
    //  AC-06: MAPPING_SPRINT and MAPPING_SNEAK in PlayerInputState
    // ------------------------------------------------------------------ //

    @Test
    void hasMappingSprintConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerInputState.class.getField("MAPPING_SPRINT");
        assertPublicStaticFinalString(field, "MAPPING_SPRINT");
        String value = (String) field.get(null);
        assertEquals("Sprint", value, "MAPPING_SPRINT must have value 'Sprint'");
    }

    @Test
    void hasMappingSneakConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerInputState.class.getField("MAPPING_SNEAK");
        assertPublicStaticFinalString(field, "MAPPING_SNEAK");
        String value = (String) field.get(null);
        assertEquals("Sneak", value, "MAPPING_SNEAK must have value 'Sneak'");
    }

    @Test
    void allMappingsContainsSprint() {
        String[] all = PlayerInputState.ALL_MAPPINGS;
        boolean found = false;
        for (String mapping : all) {
            if ("Sprint".equals(mapping)) {
                found = true;
                break;
            }
        }
        assertTrue(found, "ALL_MAPPINGS must contain MAPPING_SPRINT");
    }

    @Test
    void allMappingsContainsSneak() {
        String[] all = PlayerInputState.ALL_MAPPINGS;
        boolean found = false;
        for (String mapping : all) {
            if ("Sneak".equals(mapping)) {
                found = true;
                break;
            }
        }
        assertTrue(found, "ALL_MAPPINGS must contain MAPPING_SNEAK");
    }

    // ------------------------------------------------------------------ //
    //  AC-06: Sprint/sneak KeyTrigger bindings in source
    // ------------------------------------------------------------------ //

    @Test
    void sourceBindsLShiftToSprint() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerInputState.java");
        assertTrue(Files.exists(source), "PlayerInputState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("KEY_LSHIFT"),
                "PlayerInputState must bind L-Shift (KEY_LSHIFT) for sprint mapping");
    }

    @Test
    void sourceBindsLControlToSneak() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerInputState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("KEY_LCONTROL"),
                "PlayerInputState must bind L-Control (KEY_LCONTROL) for sneak mapping");
    }

    // ------------------------------------------------------------------ //
    //  Sprint/sneak boolean fields in PlayerControlState
    // ------------------------------------------------------------------ //

    @Test
    void hasSprintField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("sprint");
        assertEquals(boolean.class, field.getType(),
                "sprint field must be of type boolean");
    }

    @Test
    void hasSneakField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("sneak");
        assertEquals(boolean.class, field.getType(),
                "sneak field must be of type boolean");
    }

    // ------------------------------------------------------------------ //
    //  AC-04: Sprint priority over sneak in source
    // ------------------------------------------------------------------ //

    @Test
    void sourceShowsSprintPriorityOverSneak() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        // Sprint check must come before sneak check (if sprint → else if sneak)
        int sprintIdx = content.indexOf("if (sprint)");
        int sneakIdx = content.indexOf("else if (sneak)");
        assertTrue(sprintIdx > 0, "Source must contain sprint check");
        assertTrue(sneakIdx > 0, "Source must contain sneak check");
        assertTrue(sprintIdx < sneakIdx,
                "Sprint check must come before sneak check (sprint priority over sneak)");
    }

    // ------------------------------------------------------------------ //
    //  Source-level: onAction handles Sprint and Sneak
    // ------------------------------------------------------------------ //

    @Test
    void sourceHandlesSprintInOnAction() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("MAPPING_SPRINT"),
                "PlayerControlState must handle MAPPING_SPRINT in onAction");
    }

    @Test
    void sourceHandlesSneakInOnAction() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("MAPPING_SNEAK"),
                "PlayerControlState must handle MAPPING_SNEAK in onAction");
    }

    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //

    private void assertPublicStaticFinalFloat(Field field, String name) {
        assertTrue(Modifier.isPublic(field.getModifiers()), name + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), name + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), name + " must be final");
        assertEquals(float.class, field.getType(), name + " must be of type float");
    }

    private void assertPublicStaticFinalString(Field field, String name) {
        assertTrue(Modifier.isPublic(field.getModifiers()), name + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), name + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), name + " must be final");
        assertEquals(String.class, field.getType(), name + " must be of type String");
    }
}
