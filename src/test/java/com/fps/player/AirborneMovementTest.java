package com.fps.player;

import com.jme3.math.Vector3f;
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
 * <p>Verifies airborneDirection, airborneSpeed fields, absence of isAirborne
 * boolean, isOnGround() usage, and jump guard — all without starting the
 * jME rendering pipeline (per KL-005).
 */
class AirborneMovementTest {

    // ------------------------------------------------------------------ //
    //  AC-02: airborneDirection and airborneSpeed fields
    // ------------------------------------------------------------------ //

    @Test
    void hasAirborneDirectionField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("airborneDirection");
        assertEquals(Vector3f.class, field.getType(),
                "airborneDirection must be of type Vector3f");
        assertFalse(Modifier.isStatic(field.getModifiers()),
                "airborneDirection must be an instance field (not static)");
    }

    @Test
    void hasAirborneSpeedField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("airborneSpeed");
        assertEquals(float.class, field.getType(),
                "airborneSpeed must be of type float");
        assertFalse(Modifier.isStatic(field.getModifiers()),
                "airborneSpeed must be an instance field (not static)");
    }

    // ------------------------------------------------------------------ //
    //  AC-04: No isAirborne boolean field
    // ------------------------------------------------------------------ //

    @Test
    void noIsAirborneField() {
        assertThrows(NoSuchFieldException.class,
                () -> PlayerControlState.class.getDeclaredField("isAirborne"),
                "PlayerControlState must NOT have an isAirborne field — use isOnGround() instead");
    }

    @Test
    void noAirborneField() {
        assertThrows(NoSuchFieldException.class,
                () -> PlayerControlState.class.getDeclaredField("airborne"),
                "PlayerControlState must NOT have an airborne field — use isOnGround() instead");
    }

    // ------------------------------------------------------------------ //
    //  AC-04: isOnGround() used in update logic
    // ------------------------------------------------------------------ //

    @Test
    void sourceUsesIsOnGroundInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("isOnGround()"),
                "PlayerControlState must use isOnGround() for grounded/airborne detection");
    }

    // ------------------------------------------------------------------ //
    //  AC-05: Jump guard — only when grounded
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasJumpGroundedGuard() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        // The jump action must check isOnGround before calling jump
        assertTrue(content.contains("isPressed && characterControl.isOnGround()"),
                "Jump must be guarded by isOnGround() check");
    }

    // ------------------------------------------------------------------ //
    //  AC-02: Airborne walkDirection uses airborneDirection * airborneSpeed * tpf
    // ------------------------------------------------------------------ //

    @Test
    void sourceUsesAirborneDirectionInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("airborneDirection.mult(airborneSpeed * tpf)"),
                "Airborne movement must use airborneDirection.mult(airborneSpeed * tpf)");
    }

    // ------------------------------------------------------------------ //
    //  Grounded → airborne transition detection
    // ------------------------------------------------------------------ //

    @Test
    void hasWasOnGroundField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("wasOnGround");
        assertEquals(boolean.class, field.getType(),
                "wasOnGround must be of type boolean for transition detection");
    }

    // ------------------------------------------------------------------ //
    //  Source-level: grounded/airborne branching structure
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasGroundedAirborneBranching() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("if (onGround)"),
                "PlayerControlState must branch on grounded/airborne state in update");
    }
}
