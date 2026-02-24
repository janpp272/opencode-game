package com.fps.enemy;

import com.fps.ai.Pathfinder;
import com.fps.player.PlayerControlState;
import com.jme3.math.Vector3f;
import com.jme3.scene.Spatial;
import com.jme3.scene.control.AbstractControl;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link EnemyBehaviorControl}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005). Tests verify class structure, method signatures,
 * named constants, source-level patterns, and absence of forbidden imports.
 *
 * <p>TICKET-013-02: Verifies AC-01 through AC-16 structurally.
 */
class EnemyBehaviorControlTest {

    // ================================================================== //
    //  AC-01: Class exists in com.fps.enemy, extends AbstractControl,
    //         has State enum with PATROL and CHASE
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.enemy", EnemyBehaviorControl.class.getPackageName(),
                "EnemyBehaviorControl must be in the com.fps.enemy package");
    }

    @Test
    void classIsPublic() {
        assertTrue(Modifier.isPublic(EnemyBehaviorControl.class.getModifiers()),
                "EnemyBehaviorControl must be a public class");
    }

    @Test
    void classExtendsAbstractControl() {
        assertTrue(AbstractControl.class.isAssignableFrom(EnemyBehaviorControl.class),
                "EnemyBehaviorControl must extend AbstractControl");
    }

    @Test
    void classIsNotAbstract() {
        assertFalse(Modifier.isAbstract(EnemyBehaviorControl.class.getModifiers()),
                "EnemyBehaviorControl must not be abstract (it is a concrete control)");
    }

    @Test
    void hasStateEnumWithPatrolAndChase() {
        Class<?>[] innerClasses = EnemyBehaviorControl.class.getDeclaredClasses();
        Class<?> stateEnum = null;
        for (Class<?> inner : innerClasses) {
            if (inner.isEnum() && inner.getSimpleName().equals("State")) {
                stateEnum = inner;
                break;
            }
        }
        assertNotNull(stateEnum,
                "EnemyBehaviorControl must have an inner enum named State");

        Object[] constants = stateEnum.getEnumConstants();
        assertNotNull(constants, "State enum must have constants");
        assertEquals(2, constants.length,
                "State enum must have exactly 2 values (PATROL, CHASE)");

        boolean hasPatrol = false;
        boolean hasChase = false;
        for (Object c : constants) {
            if ("PATROL".equals(c.toString())) hasPatrol = true;
            if ("CHASE".equals(c.toString())) hasChase = true;
        }
        assertTrue(hasPatrol, "State enum must have PATROL value");
        assertTrue(hasChase, "State enum must have CHASE value");
    }

    // ================================================================== //
    //  AC-13: ENEMY_SPEED constant = PlayerControlState.MOVE_SPEED * 0.9f
    // ================================================================== //

    @Test
    void hasEnemySpeedConstant() throws NoSuchFieldException {
        Field field = EnemyBehaviorControl.class.getField("ENEMY_SPEED");
        assertPublicStaticFinalFloat(field, "ENEMY_SPEED");
    }

    @Test
    void enemySpeedValueDerivedFromPlayerMoveSpeed() throws NoSuchFieldException,
            IllegalAccessException {
        float expected = PlayerControlState.MOVE_SPEED * 0.9f;
        Field field = EnemyBehaviorControl.class.getField("ENEMY_SPEED");
        float value = field.getFloat(null);
        assertEquals(expected, value, 0.001f,
                "ENEMY_SPEED must equal PlayerControlState.MOVE_SPEED * 0.9f");
    }

    // ================================================================== //
    //  AC-04: DETECTION_RANGE constant = 5.0f
    // ================================================================== //

    @Test
    void hasDetectionRangeConstant() throws NoSuchFieldException {
        Field field = EnemyBehaviorControl.class.getField("DETECTION_RANGE");
        assertPublicStaticFinalFloat(field, "DETECTION_RANGE");
    }

    @Test
    void detectionRangeValueIsFive() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = EnemyBehaviorControl.class.getField("DETECTION_RANGE");
        float value = field.getFloat(null);
        assertEquals(5.0f, value, 0.001f,
                "DETECTION_RANGE must be 5.0f");
    }

    // ================================================================== //
    //  TICKET-014-05: DETECTION_LOSE_RANGE removed (REQ-014-14)
    // ================================================================== //

    @Test
    void detectionLoseRangeConstantRemoved() {
        // The DETECTION_LOSE_RANGE constant has been removed per REQ-014-14.
        // Once in CHASE, the NPC chases until death — no disengage.
        assertThrows(NoSuchFieldException.class,
                () -> EnemyBehaviorControl.class.getField("DETECTION_LOSE_RANGE"),
                "DETECTION_LOSE_RANGE must be removed (REQ-014-14)");
    }

    @Test
    void sourceDoesNotContainChaseToPatrolDistanceTransition() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        // Check that there is no distance-based CHASE→PATROL transition
        // by verifying absence of the old pattern. We check non-comment
        // lines only per KL-026.
        String[] lines = content.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("//") || trimmed.startsWith("*")
                    || trimmed.startsWith("/*")) {
                continue; // skip comment lines
            }
            assertFalse(trimmed.contains("transitionToPatrol"),
                    "EnemyBehaviorControl code must not call transitionToPatrol "
                    + "(disengage removed per REQ-014-14)");
        }
    }

    // ================================================================== //
    //  AC-06: PATH_RECOMPUTE_INTERVAL constant
    // ================================================================== //

    @Test
    void hasPathRecomputeIntervalConstant() throws NoSuchFieldException {
        Field field = EnemyBehaviorControl.class.getField("PATH_RECOMPUTE_INTERVAL");
        assertPublicStaticFinalFloat(field, "PATH_RECOMPUTE_INTERVAL");
    }

    @Test
    void pathRecomputeIntervalInReasonableRange() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = EnemyBehaviorControl.class.getField("PATH_RECOMPUTE_INTERVAL");
        float value = field.getFloat(null);
        assertTrue(value >= 0.3f && value <= 1.5f,
                "PATH_RECOMPUTE_INTERVAL should be between 0.3 and 1.5 seconds, "
                + "got: " + value);
    }

    // ================================================================== //
    //  PATROL_RADIUS and ANGULAR_SPEED constants
    // ================================================================== //

    @Test
    void hasPatrolRadiusConstant() throws NoSuchFieldException {
        Field field = EnemyBehaviorControl.class.getField("PATROL_RADIUS");
        assertPublicStaticFinalFloat(field, "PATROL_RADIUS");
    }

    @Test
    void hasAngularSpeedConstant() throws NoSuchFieldException {
        Field field = EnemyBehaviorControl.class.getField("ANGULAR_SPEED");
        assertPublicStaticFinalFloat(field, "ANGULAR_SPEED");
    }

    // ================================================================== //
    //  AC-07: Constructor accepts (Spatial, Pathfinder, Vector3f)
    // ================================================================== //

    @Test
    void hasRequiredConstructor() throws NoSuchMethodException {
        Constructor<?> ctor = EnemyBehaviorControl.class.getConstructor(
                Spatial.class, Pathfinder.class, Vector3f.class);
        assertNotNull(ctor,
                "EnemyBehaviorControl must have constructor(Spatial, Pathfinder, Vector3f)");
        assertTrue(Modifier.isPublic(ctor.getModifiers()),
                "Constructor must be public");
    }

    // ================================================================== //
    //  AC-07: Source does NOT import Application, BaseAppState, AppState
    // ================================================================== //

    @Test
    void sourceDoesNotImportApplication() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertFalse(content.contains("import com.jme3.app.Application"),
                "EnemyBehaviorControl must NOT import Application");
    }

    @Test
    void sourceDoesNotImportBaseAppState() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertFalse(content.contains("import com.jme3.app.state.BaseAppState"),
                "EnemyBehaviorControl must NOT import BaseAppState");
    }

    @Test
    void sourceDoesNotImportAppState() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertFalse(content.contains("import com.jme3.app.state.AppState"),
                "EnemyBehaviorControl must NOT import AppState");
    }

    // ================================================================== //
    //  AC-12: Source does NOT import BetterCharacterControl, GhostControl,
    //         PhysicsCollisionListener
    // ================================================================== //

    @Test
    void sourceDoesNotImportBetterCharacterControl() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertFalse(content.contains("BetterCharacterControl"),
                "EnemyBehaviorControl must NOT reference "
                + "physics character controls (AC-12)");
    }

    @Test
    void sourceDoesNotImportGhostControl() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertFalse(content.contains("GhostControl"),
                "EnemyBehaviorControl must NOT reference "
                + "physics ghost controls (AC-12)");
    }

    @Test
    void sourceDoesNotImportPhysicsCollisionListener() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertFalse(content.contains("PhysicsCollisionListener"),
                "EnemyBehaviorControl must NOT reference "
                + "physics collision listeners (AC-12)");
    }

    // ================================================================== //
    //  TICKET-014-05: alertToPlayer() method exists (REQ-014-15)
    // ================================================================== //

    @Test
    void hasAlertToPlayerMethod() throws NoSuchMethodException {
        Method method = EnemyBehaviorControl.class.getMethod("alertToPlayer");
        assertNotNull(method, "EnemyBehaviorControl must have alertToPlayer() method");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "alertToPlayer() must be public");
        assertEquals(void.class, method.getReturnType(),
                "alertToPlayer() must return void");
        assertEquals(0, method.getParameterCount(),
                "alertToPlayer() must take no parameters");
    }

    @Test
    void sourceContainsAlertToPlayerMethod() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("alertToPlayer()"),
                "EnemyBehaviorControl source must contain alertToPlayer() method");
    }

    // ================================================================== //
    //  Source-level — extends AbstractControl
    // ================================================================== //

    @Test
    void sourceExtendsAbstractControl() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("extends AbstractControl"),
                "EnemyBehaviorControl source must declare 'extends AbstractControl'");
    }

    // ================================================================== //
    //  Source-level — PATROL state uses cos/sin and -angle facing
    // ================================================================== //

    @Test
    void sourceUsesCosForPatrol() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("Math.cos"),
                "EnemyBehaviorControl must use Math.cos for patrol circle positioning");
    }

    @Test
    void sourceUsesSinForPatrol() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("Math.sin"),
                "EnemyBehaviorControl must use Math.sin for patrol circle positioning");
    }

    @Test
    void sourceUsesNegatedAngleForPatrolFacing() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("-patrolAngle") || content.contains("-angle"),
                "EnemyBehaviorControl must use negated angle for patrol tangent "
                + "direction facing (KL-027)");
    }

    // ================================================================== //
    //  Source-level — CHASE state references Pathfinder
    // ================================================================== //

    @Test
    void sourceReferencesPathfinder() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("pathfinder"),
                "EnemyBehaviorControl must reference pathfinder for CHASE state");
    }

    @Test
    void sourceCallsFindPath() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("findPath"),
                "EnemyBehaviorControl must call findPath for CHASE state path computation");
    }

    // ================================================================== //
    //  Source-level — uses setLocalTranslation (no physics)
    // ================================================================== //

    @Test
    void sourceUsesSetLocalTranslation() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("setLocalTranslation"),
                "EnemyBehaviorControl must use setLocalTranslation for positioning");
    }

    // ================================================================== //
    //  Source-level — references PlayerControlState.MOVE_SPEED
    // ================================================================== //

    @Test
    void sourceReferencesPlayerControlStateMoveSpeed() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("PlayerControlState.MOVE_SPEED"),
                "EnemyBehaviorControl must reference PlayerControlState.MOVE_SPEED "
                + "for enemy speed derivation");
    }

    // ================================================================== //
    //  Source-level — WalkAnimationControl compatibility (AC-08)
    // ================================================================== //

    @Test
    void sourceReferencesWalkAnimationControl() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("WalkAnimationControl"),
                "EnemyBehaviorControl must reference WalkAnimationControl");
    }

    @Test
    void sourceCallsSetWalking() throws IOException {
        String content = readSourceFile("EnemyBehaviorControl");
        assertTrue(content.contains("setWalking"),
                "EnemyBehaviorControl must call setWalking on WalkAnimationControl");
    }

    // ================================================================== //
    //  Source-level absence: forbidden classes not named (KL-026)
    // ================================================================== //

    @Test
    void sourceDoesNotNameCirclePatrolControl() throws IOException {
        // KL-026: Source-level absence tests match Javadoc — avoid naming
        // forbidden classes in comments/documentation.
        String content = readSourceFile("EnemyBehaviorControl");
        assertFalse(content.contains("CirclePatrolControl"),
                "EnemyBehaviorControl must NOT name CirclePatrolControl "
                + "(it replaces it, KL-026)");
    }

    // ================================================================== //
    //  AC-09: CirclePatrolControl files deleted
    // ================================================================== //

    @Test
    void circlePatrolControlSourceDeleted() {
        Path source = Path.of(
                "src/main/java/com/fps/enemy/CirclePatrolControl.java");
        assertFalse(Files.exists(source),
                "CirclePatrolControl.java must be deleted (AC-09)");
    }

    @Test
    void circlePatrolControlTestDeleted() {
        Path testSource = Path.of(
                "src/test/java/com/fps/enemy/CirclePatrolControlTest.java");
        assertFalse(Files.exists(testSource),
                "CirclePatrolControlTest.java must be deleted (AC-09)");
    }

    // ================================================================== //
    //  Helpers
    // ================================================================== //

    private void assertPublicStaticFinalFloat(Field field, String name) {
        assertTrue(Modifier.isPublic(field.getModifiers()),
                name + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                name + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                name + " must be final");
        assertEquals(float.class, field.getType(),
                name + " must be of type float");
    }

    private String readSourceFile(String className) throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/enemy/" + className + ".java");
        assertTrue(Files.exists(source),
                className + ".java source must exist");
        return Files.readString(source);
    }
}
