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
 * <p>Verifies constant declarations, field existence, helper method existence,
 * and acceleration/deceleration logic in source — all without starting the jME
 * rendering pipeline (per KL-005).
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
        assertEquals(4.0f, value, "ACCEL_RATE must equal 4.0f (0→2.0 in ~0.5s)");
    }

    // ------------------------------------------------------------------ //
    //  AC-02: DECEL_RATE constant
    // ------------------------------------------------------------------ //

    @Test
    void hasDecelRateConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getField("DECEL_RATE");
        assertPublicStaticFinalFloat(field, "DECEL_RATE");
        float value = (float) field.get(null);
        assertEquals(8.0f, value, "DECEL_RATE must equal 8.0f (2.0→0 in ~0.25s)");
    }

    @Test
    void decelRateFasterThanAccelRate() throws NoSuchFieldException, IllegalAccessException {
        float accel = (float) PlayerControlState.class.getField("ACCEL_RATE").get(null);
        float decel = (float) PlayerControlState.class.getField("DECEL_RATE").get(null);
        assertTrue(decel > accel,
                "DECEL_RATE must be faster than ACCEL_RATE (asymmetric rates per ADR-007)");
    }

    // ------------------------------------------------------------------ //
    //  AC-03: currentSpeed field exists
    // ------------------------------------------------------------------ //

    @Test
    void hasCurrentSpeedField() throws NoSuchFieldException {
        Field field = PlayerControlState.class.getDeclaredField("currentSpeed");
        assertEquals(float.class, field.getType(),
                "currentSpeed field must be of type float");
        assertTrue(Modifier.isPrivate(field.getModifiers()),
                "currentSpeed must be private");
    }

    @Test
    void currentSpeedInitializedToZero() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerControlState.class.getDeclaredField("currentSpeed");
        field.setAccessible(true);
        PlayerControlState state = new PlayerControlState();
        float value = (float) field.get(state);
        assertEquals(0f, value, "currentSpeed must be initialized to 0");
    }

    // ------------------------------------------------------------------ //
    //  moveToward helper method exists
    // ------------------------------------------------------------------ //

    @Test
    void hasMoveTowardMethod() throws NoSuchMethodException {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class, float.class);
        assertNotNull(method, "moveToward method must exist");
        assertTrue(Modifier.isPrivate(method.getModifiers()),
                "moveToward must be private");
        assertEquals(float.class, method.getReturnType(),
                "moveToward must return float");
    }

    @Test
    void moveTowardAcceleratesTowardTarget() throws Exception {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class, float.class);
        method.setAccessible(true);
        PlayerControlState state = new PlayerControlState();

        // current=0, target=2.0, rate=4.0, tpf=0.1 → result = 0 + 4.0*0.1 = 0.4
        float result = (float) method.invoke(state, 0f, 2.0f, 4.0f, 0.1f);
        assertEquals(0.4f, result, 0.001f,
                "moveToward should accelerate: 0 + 4.0 * 0.1 = 0.4");
    }

    @Test
    void moveTowardDeceleratesTowardZero() throws Exception {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class, float.class);
        method.setAccessible(true);
        PlayerControlState state = new PlayerControlState();

        // current=2.0, target=0, rate=8.0, tpf=0.1 → result = 2.0 - 8.0*0.1 = 1.2
        float result = (float) method.invoke(state, 2.0f, 0f, 8.0f, 0.1f);
        assertEquals(1.2f, result, 0.001f,
                "moveToward should decelerate: 2.0 - 8.0 * 0.1 = 1.2");
    }

    @Test
    void moveTowardClampsToTarget() throws Exception {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class, float.class);
        method.setAccessible(true);
        PlayerControlState state = new PlayerControlState();

        // current=1.9, target=2.0, rate=4.0, tpf=1.0 → clamped to 2.0 (not 5.9)
        float result = (float) method.invoke(state, 1.9f, 2.0f, 4.0f, 1.0f);
        assertEquals(2.0f, result, 0.001f,
                "moveToward must clamp to target, not overshoot");
    }

    @Test
    void moveTowardClampsToZero() throws Exception {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class, float.class);
        method.setAccessible(true);
        PlayerControlState state = new PlayerControlState();

        // current=0.5, target=0, rate=8.0, tpf=1.0 → clamped to 0.0 (not -7.5)
        float result = (float) method.invoke(state, 0.5f, 0f, 8.0f, 1.0f);
        assertEquals(0f, result, 0.001f,
                "moveToward must clamp to zero, not go negative");
    }

    @Test
    void moveTowardReturnsCurrentWhenAtTarget() throws Exception {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class, float.class);
        method.setAccessible(true);
        PlayerControlState state = new PlayerControlState();

        // current == target → no change
        float result = (float) method.invoke(state, 2.0f, 2.0f, 4.0f, 0.1f);
        assertEquals(2.0f, result, 0.001f,
                "moveToward should return current when already at target");
    }

    // ------------------------------------------------------------------ //
    //  Timing verification: acceleration and deceleration durations
    // ------------------------------------------------------------------ //

    @Test
    void accelerationTakesHalfSecondAtSixtyFps() throws Exception {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class, float.class);
        method.setAccessible(true);
        PlayerControlState state = new PlayerControlState();

        float accelRate = PlayerControlState.ACCEL_RATE;
        float target = PlayerControlState.MOVE_SPEED;
        float tpf = 1f / 60f;
        float speed = 0f;
        int frames = 0;

        while (speed < target && frames < 1000) {
            speed = (float) method.invoke(state, speed, target, accelRate, tpf);
            frames++;
        }

        // At 60fps, 0.5s = 30 frames
        assertEquals(30, frames,
                "Acceleration from 0 to MOVE_SPEED should take ~30 frames at 60fps (~0.5s)");
    }

    @Test
    void decelerationTakesQuarterSecondAtSixtyFps() throws Exception {
        Method method = PlayerControlState.class.getDeclaredMethod(
                "moveToward", float.class, float.class, float.class, float.class);
        method.setAccessible(true);
        PlayerControlState state = new PlayerControlState();

        float decelRate = PlayerControlState.DECEL_RATE;
        float target = 0f;
        float tpf = 1f / 60f;
        float speed = PlayerControlState.MOVE_SPEED;
        int frames = 0;

        while (speed > target && frames < 1000) {
            speed = (float) method.invoke(state, speed, target, decelRate, tpf);
            frames++;
        }

        // At 60fps, 0.25s ≈ 15 frames; float precision may add +1 frame
        assertTrue(frames >= 15 && frames <= 16,
                "Deceleration from MOVE_SPEED to 0 should take 15–16 frames at 60fps (~0.25s), got " + frames);
    }

    // ------------------------------------------------------------------ //
    //  Source-level: update() uses acceleration/deceleration
    // ------------------------------------------------------------------ //

    @Test
    void sourceUsesAccelRateInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        assertTrue(Files.exists(source), "PlayerControlState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("ACCEL_RATE"),
                "update() must reference ACCEL_RATE for acceleration");
    }

    @Test
    void sourceUsesDecelRateInUpdate() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("DECEL_RATE"),
                "update() must reference DECEL_RATE for deceleration");
    }

    @Test
    void sourceUsesCurrentSpeed() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("currentSpeed"),
                "update() must use currentSpeed field for ramped speed");
    }

    @Test
    void sourceUsesMoveToward() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("moveToward("),
                "update() must call moveToward for linear interpolation");
    }

    @Test
    void sourceUsesCurrentSpeedWithoutTpf() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains(".mult(currentSpeed)"),
                "Walk direction must be scaled by currentSpeed without tpf "
                        + "(BetterCharacterControl.setWalkDirection() is already framerate-independent)");
        assertFalse(content.contains("currentSpeed * tpf"),
                "Walk direction must NOT include tpf scaling — "
                        + "setWalkDirection() handles framerate independence internally");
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
