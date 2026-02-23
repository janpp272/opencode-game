package com.fps.player;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural/reflective tests for TICKET-009-03: Mid-Air Movement Lockout
 * and Airborne Velocity Preservation.
 *
 * <p>Verifies field existence, absence of forbidden fields, transition
 * detection state, and source-level usage of {@code isOnGround()} — all
 * without starting the jME rendering pipeline (per KL-005).
 */
class AirborneMovementTest {

    // ------------------------------------------------------------------ //
    //  AC-02/AC-06: airborneDirection field exists
    // ------------------------------------------------------------------ //

    @Test
    void hasAirborneDirectionField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("airborneDirection");
        assertEquals(com.jme3.math.Vector3f.class, field.getType(),
                "airborneDirection field must be of type Vector3f");
        assertTrue(Modifier.isPrivate(field.getModifiers()),
                "airborneDirection must be private");
    }

    @Test
    void airborneDirectionInitializedToZeroVector() throws Exception {
        Field field = PlayerControlState.class.getDeclaredField("airborneDirection");
        field.setAccessible(true);
        PlayerControlState state = new PlayerControlState();
        com.jme3.math.Vector3f value = (com.jme3.math.Vector3f) field.get(state);
        assertNotNull(value, "airborneDirection must not be null");
        assertEquals(0f, value.x, 0.001f, "airborneDirection.x must be 0");
        assertEquals(0f, value.y, 0.001f, "airborneDirection.y must be 0");
        assertEquals(0f, value.z, 0.001f, "airborneDirection.z must be 0");
    }

    // ------------------------------------------------------------------ //
    //  AC-02/AC-06: airborneSpeed field exists
    // ------------------------------------------------------------------ //

    @Test
    void hasAirborneSpeedField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("airborneSpeed");
        assertEquals(float.class, field.getType(),
                "airborneSpeed field must be of type float");
        assertTrue(Modifier.isPrivate(field.getModifiers()),
                "airborneSpeed must be private");
    }

    @Test
    void airborneSpeedInitializedToZero() throws Exception {
        Field field = PlayerControlState.class.getDeclaredField("airborneSpeed");
        field.setAccessible(true);
        PlayerControlState state = new PlayerControlState();
        float value = (float) field.get(state);
        assertEquals(0f, value, "airborneSpeed must be initialized to 0");
    }

    // ------------------------------------------------------------------ //
    //  AC-04/AC-06: NO isAirborne boolean field (negative test)
    // ------------------------------------------------------------------ //

    @Test
    void noIsAirborneBooleanField() {
        Field[] fields = PlayerControlState.class.getDeclaredFields();
        for (Field field : fields) {
            if (field.getType() == boolean.class || field.getType() == Boolean.class) {
                assertFalse("isAirborne".equals(field.getName()),
                        "PlayerControlState must NOT declare a boolean 'isAirborne' field "
                                + "(ADR-007 Decision 1: use isOnGround() as authoritative signal)");
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  AC-06: wasOnGround field exists (transition detection)
    // ------------------------------------------------------------------ //

    @Test
    void hasWasOnGroundField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("wasOnGround");
        assertEquals(boolean.class, field.getType(),
                "wasOnGround field must be of type boolean");
        assertTrue(Modifier.isPrivate(field.getModifiers()),
                "wasOnGround must be private");
    }

    @Test
    void wasOnGroundInitializedToTrue() throws Exception {
        Field field = PlayerControlState.class.getDeclaredField("wasOnGround");
        field.setAccessible(true);
        PlayerControlState state = new PlayerControlState();
        boolean value = (boolean) field.get(state);
        assertTrue(value, "wasOnGround must be initialized to true (assume starting on ground)");
    }

    // ------------------------------------------------------------------ //
    //  AC-04/AC-06: Source uses isOnGround() in update logic
    // ------------------------------------------------------------------ //

    @Test
    void sourceUsesIsOnGround() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        assertTrue(Files.exists(source), "PlayerControlState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("isOnGround()"),
                "PlayerControlState must call isOnGround() for grounded/airborne detection");
    }

    @Test
    void sourceUsesIsOnGroundInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        // isOnGround() should appear in the update method context
        assertTrue(content.contains("characterControl.isOnGround()"),
                "update() must call characterControl.isOnGround() as authoritative signal");
    }

    // ------------------------------------------------------------------ //
    //  AC-01/AC-02: Source has grounded/airborne branching
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasGroundedAirborneBranching() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("if (onGround)"),
                "update() must branch on onGround for grounded/airborne behavior");
    }

    @Test
    void sourceUsesAirborneDirectionInAirbornePath() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("airborneDirection"),
                "Airborne path must use airborneDirection field");
    }

    @Test
    void sourceUsesAirborneSpeedInAirbornePath() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("airborneSpeed"),
                "Airborne path must use airborneSpeed field");
    }

    // ------------------------------------------------------------------ //
    //  AC-02: Airborne walk direction does NOT use tpf (corrected from KL-018)
    // ------------------------------------------------------------------ //

    @Test
    void sourceUsesAirborneSpeedWithoutTpf() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains(".mult(airborneSpeed)"),
                "Airborne walk direction must use airborneSpeed without tpf "
                        + "(BetterCharacterControl.setWalkDirection() is already framerate-independent)");
        assertFalse(content.contains("airborneSpeed * tpf"),
                "Airborne walk direction must NOT include tpf scaling — "
                        + "setWalkDirection() handles framerate independence internally");
    }

    // ------------------------------------------------------------------ //
    //  AC-03: Sprint/sneak only in grounded path (source-level)
    // ------------------------------------------------------------------ //

    @Test
    void sprintCheckOnlyInGroundedPath() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        // The sprint/sneak target speed computation should be inside the
        // grounded (onGround) branch, not in the airborne branch.
        // Verify that "if (sprint)" appears before the airborne section.
        int groundedBranch = content.indexOf("if (onGround)");
        int sprintCheck = content.indexOf("if (sprint)");
        int airborneBranch = content.indexOf("} else {", groundedBranch);
        assertTrue(groundedBranch > 0, "Source must contain grounded branch");
        assertTrue(sprintCheck > 0, "Source must contain sprint check");
        assertTrue(airborneBranch > 0, "Source must contain airborne branch");
        assertTrue(sprintCheck > groundedBranch && sprintCheck < airborneBranch,
                "Sprint check must be inside grounded branch, not airborne branch");
    }

    // ------------------------------------------------------------------ //
    //  AC-05: Jump guard — isOnGround() checked before jump()
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasJumpGuard() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        // The jump action should check isOnGround() before calling jump()
        assertTrue(content.contains("isPressed && characterControl.isOnGround()"),
                "Jump must be guarded by isOnGround() check to prevent double-jumping");
    }

    // ------------------------------------------------------------------ //
    //  Velocity capture at grounded→airborne transition
    // ------------------------------------------------------------------ //

    @Test
    void sourceCapturesVelocityOnTransition() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        // When wasOnGround is true and we're in the airborne branch,
        // we should capture the direction and speed
        assertTrue(content.contains("if (wasOnGround)"),
                "Airborne branch must detect grounded→airborne transition via wasOnGround");
        assertTrue(content.contains("airborneDirection.set("),
                "Transition must capture direction into airborneDirection");
        assertTrue(content.contains("airborneSpeed = currentSpeed"),
                "Transition must capture currentSpeed into airborneSpeed");
    }

    @Test
    void sourceUpdatesWasOnGround() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("wasOnGround = onGround"),
                "wasOnGround must be updated each frame for transition detection");
    }
}
