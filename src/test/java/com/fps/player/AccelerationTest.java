package com.fps.player;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural/reflective tests for TICKET-009-02: Acceleration and Deceleration
 * System.
 *
 * <p>Verifies ACCEL_RATE, DECEL_RATE constants, currentSpeed field, and
 * moveToward helper — all without starting the jME rendering pipeline (per KL-005).
 */
class AccelerationTest {

    // ------------------------------------------------------------------ //
    //  AC-01: ACCEL_RATE constant
    // ------------------------------------------------------------------ //

    @Test
    void hasAccelRateConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("ACCEL_RATE");
        assertPublicStaticFinalFloat(field, "ACCEL_RATE");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "ACCEL_RATE must be positive");
    }

    // ------------------------------------------------------------------ //
    //  AC-02: DECEL_RATE constant
    // ------------------------------------------------------------------ //

    @Test
    void hasDecelRateConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("DECEL_RATE");
        assertPublicStaticFinalFloat(field, "DECEL_RATE");
        float value = (float) field.get(null);
        assertTrue(value > 0f, "DECEL_RATE must be positive");
    }

    @Test
    void decelRateFasterThanAccelRate() throws NoSuchFieldException, IllegalAccessException {
        float accel = (float) PlayerControlState.class.getField("ACCEL_RATE").get(null);
        float decel = (float) PlayerControlState.class.getField("DECEL_RATE").get(null);
        assertTrue(decel > accel,
                "DECEL_RATE must be greater than ACCEL_RATE (asymmetric — snappy stops)");
    }

    // ------------------------------------------------------------------ //
    //  AC-03: currentSpeed field
    // ------------------------------------------------------------------ //

    @Test
    void hasCurrentSpeedField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("currentSpeed");
        assertEquals(float.class, field.getType(),
                "currentSpeed must be of type float");
        assertFalse(Modifier.isStatic(field.getModifiers()),
                "currentSpeed must be an instance field (not static)");
    }

    // ------------------------------------------------------------------ //
    //  moveToward helper method
    // ------------------------------------------------------------------ //

    @Test
    void hasMoveTowardMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class);
        assertNotNull(method, "moveToward(float, float, float) must exist");
        assertTrue(Modifier.isPrivate(method.getModifiers()),
                "moveToward must be private");
        assertTrue(Modifier.isStatic(method.getModifiers()),
                "moveToward must be static");
        assertEquals(float.class, method.getReturnType(),
                "moveToward must return float");
    }

    // ------------------------------------------------------------------ //
    //  Source-level checks: acceleration/deceleration in update()
    // ------------------------------------------------------------------ //

    @Test
    void sourceUsesAccelRateInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("ACCEL_RATE"),
                "PlayerControlState must reference ACCEL_RATE in update logic");
    }

    @Test
    void sourceUsesDecelRateInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("DECEL_RATE"),
                "PlayerControlState must reference DECEL_RATE in update logic");
    }

    @Test
    void sourceUsesCurrentSpeedInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("currentSpeed"),
                "PlayerControlState must use currentSpeed for movement calculation");
    }

    @Test
    void sourceUsesMoveTowardInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("moveToward("),
                "PlayerControlState must call moveToward() for speed interpolation");
    }

    @Test
    void sourceUsesTargetSpeedWithTpf() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        // Verify tpf is used in rate calculation (frame-rate independence)
        assertTrue(content.contains("* tpf"),
                "Speed calculation must be frame-rate independent (multiply by tpf)");
    }

    // ------------------------------------------------------------------ //
    //  Timing verification: acceleration and deceleration durations
    // ------------------------------------------------------------------ //

    @Test
    void accelerationTimeIsApproximatelyHalfSecond() throws NoSuchFieldException, IllegalAccessException {
        float moveSpeed = (float) PlayerControlState.class.getField("MOVE_SPEED").get(null);
        float accelRate = (float) PlayerControlState.class.getField("ACCEL_RATE").get(null);
        float time = moveSpeed / accelRate;
        assertEquals(0.5f, time, 0.1f,
                "Time to accelerate from 0 to MOVE_SPEED should be ~0.5s");
    }

    @Test
    void decelerationTimeIsApproximatelyQuarterSecond() throws NoSuchFieldException, IllegalAccessException {
        float moveSpeed = (float) PlayerControlState.class.getField("MOVE_SPEED").get(null);
        float decelRate = (float) PlayerControlState.class.getField("DECEL_RATE").get(null);
        float time = moveSpeed / decelRate;
        assertEquals(0.25f, time, 0.1f,
                "Time to decelerate from MOVE_SPEED to 0 should be ~0.25s");
    }

    // ------------------------------------------------------------------ //
    //  Helper
    // ------------------------------------------------------------------ //

    private void assertPublicStaticFinalFloat(Field field, String name) {
        assertTrue(Modifier.isPublic(field.getModifiers()), name + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), name + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), name + " must be final");
        assertEquals(float.class, field.getType(), name + " must be of type float");
    }
}
