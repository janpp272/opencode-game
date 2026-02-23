package com.fps.enemy;

import com.fps.player.PlayerControlState;
import com.jme3.math.Vector3f;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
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
 * Structural tests for {@link CirclePatrolControl}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005). Tests verify class structure, method signatures,
 * named constants, and source-level patterns.
 *
 * <p>TICKET-012-01: Verifies AC-01 through AC-09 structurally.
 */
class CirclePatrolControlTest {

    // ================================================================== //
    //  AC-01: Class exists in com.fps.enemy and extends AbstractControl
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.enemy", CirclePatrolControl.class.getPackageName(),
                "CirclePatrolControl must be in the com.fps.enemy package");
    }

    @Test
    void classIsPublic() {
        assertTrue(Modifier.isPublic(CirclePatrolControl.class.getModifiers()),
                "CirclePatrolControl must be a public class");
    }

    @Test
    void classExtendsAbstractControl() {
        assertTrue(AbstractControl.class.isAssignableFrom(CirclePatrolControl.class),
                "CirclePatrolControl must extend AbstractControl");
    }

    @Test
    void classIsNotAbstract() {
        assertFalse(Modifier.isAbstract(CirclePatrolControl.class.getModifiers()),
                "CirclePatrolControl must not be abstract (it is a concrete control)");
    }

    // ================================================================== //
    //  AC-02: controlUpdate method exists
    // ================================================================== //

    @Test
    void controlUpdateMethodExists() throws NoSuchMethodException {
        Method method = CirclePatrolControl.class.getDeclaredMethod(
                "controlUpdate", float.class);
        assertNotNull(method,
                "CirclePatrolControl must declare controlUpdate(float)");
    }

    @Test
    void controlUpdateIsProtected() throws NoSuchMethodException {
        Method method = CirclePatrolControl.class.getDeclaredMethod(
                "controlUpdate", float.class);
        assertTrue(Modifier.isProtected(method.getModifiers()),
                "controlUpdate must be protected (overrides AbstractControl)");
    }

    @Test
    void controlUpdateReturnsVoid() throws NoSuchMethodException {
        Method method = CirclePatrolControl.class.getDeclaredMethod(
                "controlUpdate", float.class);
        assertEquals(void.class, method.getReturnType(),
                "controlUpdate must return void");
    }

    // ================================================================== //
    //  AC-08: controlRender method exists (required by AbstractControl)
    // ================================================================== //

    @Test
    void controlRenderMethodExists() throws NoSuchMethodException {
        Method method = CirclePatrolControl.class.getDeclaredMethod(
                "controlRender", RenderManager.class, ViewPort.class);
        assertNotNull(method,
                "CirclePatrolControl must declare controlRender(RenderManager, ViewPort)");
    }

    @Test
    void controlRenderIsProtected() throws NoSuchMethodException {
        Method method = CirclePatrolControl.class.getDeclaredMethod(
                "controlRender", RenderManager.class, ViewPort.class);
        assertTrue(Modifier.isProtected(method.getModifiers()),
                "controlRender must be protected (overrides AbstractControl)");
    }

    // ================================================================== //
    //  AC-04: ENEMY_SPEED constant = PlayerControlState.MOVE_SPEED * 0.9f
    // ================================================================== //

    @Test
    void hasEnemySpeedConstant() throws NoSuchFieldException {
        Field field = CirclePatrolControl.class.getField("ENEMY_SPEED");
        assertPublicStaticFinalFloat(field, "ENEMY_SPEED");
    }

    @Test
    void enemySpeedValueDerivedFromPlayerMoveSpeed() throws NoSuchFieldException,
            IllegalAccessException {
        float expected = PlayerControlState.MOVE_SPEED * 0.9f;
        Field field = CirclePatrolControl.class.getField("ENEMY_SPEED");
        float value = field.getFloat(null);
        assertEquals(expected, value, 0.001f,
                "ENEMY_SPEED must equal PlayerControlState.MOVE_SPEED * 0.9f");
    }

    @Test
    void enemySpeedIsApproximately1Point8() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = CirclePatrolControl.class.getField("ENEMY_SPEED");
        float value = field.getFloat(null);
        assertEquals(1.8f, value, 0.01f,
                "ENEMY_SPEED should be approximately 1.8 units/sec");
    }

    // ================================================================== //
    //  AC-06: PATROL_RADIUS constant ~5 units
    // ================================================================== //

    @Test
    void hasPatrolRadiusConstant() throws NoSuchFieldException {
        Field field = CirclePatrolControl.class.getField("PATROL_RADIUS");
        assertPublicStaticFinalFloat(field, "PATROL_RADIUS");
    }

    @Test
    void patrolRadiusValueIsApproximatelyFive() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = CirclePatrolControl.class.getField("PATROL_RADIUS");
        float value = field.getFloat(null);
        assertEquals(5.0f, value, 0.5f,
                "PATROL_RADIUS should be approximately 5 units");
    }

    // ================================================================== //
    //  AC-03: Constructor accepts center, radius, speed
    // ================================================================== //

    @Test
    void hasFullConstructor() throws NoSuchMethodException {
        Constructor<?> ctor = CirclePatrolControl.class.getConstructor(
                Vector3f.class, float.class, float.class);
        assertNotNull(ctor,
                "CirclePatrolControl must have a constructor(Vector3f, float, float)");
        assertTrue(Modifier.isPublic(ctor.getModifiers()),
                "Full constructor must be public");
    }

    @Test
    void hasCenterOnlyConstructor() throws NoSuchMethodException {
        Constructor<?> ctor = CirclePatrolControl.class.getConstructor(Vector3f.class);
        assertNotNull(ctor,
                "CirclePatrolControl must have a constructor(Vector3f)");
        assertTrue(Modifier.isPublic(ctor.getModifiers()),
                "Center-only constructor must be public");
    }

    @Test
    void hasDefaultConstructor() throws NoSuchMethodException {
        Constructor<?> ctor = CirclePatrolControl.class.getConstructor();
        assertNotNull(ctor,
                "CirclePatrolControl must have a no-arg constructor");
        assertTrue(Modifier.isPublic(ctor.getModifiers()),
                "Default constructor must be public");
    }

    // ================================================================== //
    //  AC-09: Source-level — speed references PlayerControlState.MOVE_SPEED
    // ================================================================== //

    @Test
    void sourceReferencesPlayerControlStateMoveSpeed() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("PlayerControlState.MOVE_SPEED"),
                "CirclePatrolControl must reference PlayerControlState.MOVE_SPEED "
                + "for enemy speed derivation");
    }

    @Test
    void sourceDoesNotHardcodeEnemySpeed() throws IOException {
        String content = readSourceFile();
        // The ENEMY_SPEED constant should NOT be set to a hardcoded value
        // like 1.8f — it must be derived from PlayerControlState.MOVE_SPEED
        assertFalse(content.contains("ENEMY_SPEED = 1.8f"),
                "ENEMY_SPEED must not be hardcoded to 1.8f — must derive from "
                + "PlayerControlState.MOVE_SPEED");
    }

    @Test
    void sourceImportsPlayerControlState() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.player.PlayerControlState"),
                "CirclePatrolControl must import PlayerControlState");
    }

    // ================================================================== //
    //  Source-level — extends AbstractControl
    // ================================================================== //

    @Test
    void sourceExtendsAbstractControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("extends AbstractControl"),
                "CirclePatrolControl source must declare 'extends AbstractControl'");
    }

    // ================================================================== //
    //  Source-level — uses setLocalTranslation (no physics)
    // ================================================================== //

    @Test
    void sourceUsesSetLocalTranslation() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("setLocalTranslation"),
                "CirclePatrolControl must use setLocalTranslation for positioning");
    }

    @Test
    void sourceDoesNotUseBetterCharacterControl() throws IOException {
        String content = readSourceFile();
        assertFalse(content.contains("BetterCharacterControl"),
                "CirclePatrolControl must NOT use BetterCharacterControl (AC-07, REQ-012-10)");
    }

    @Test
    void sourceDoesNotUseRigidBodyControl() throws IOException {
        String content = readSourceFile();
        assertFalse(content.contains("RigidBodyControl"),
                "CirclePatrolControl must NOT use RigidBodyControl (AC-07, REQ-012-10)");
    }

    // ================================================================== //
    //  Source-level — circular patrol math
    // ================================================================== //

    @Test
    void sourceUsesCosForXPosition() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("Math.cos"),
                "CirclePatrolControl must use Math.cos for X position on circle");
    }

    @Test
    void sourceUsesSinForZPosition() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("Math.sin"),
                "CirclePatrolControl must use Math.sin for Z position on circle");
    }

    // ================================================================== //
    //  Source-level — facing direction uses Quaternion rotation around Y
    // ================================================================== //

    @Test
    void sourceUsesQuaternionFromAngleAxis() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("fromAngleAxis"),
                "CirclePatrolControl must use Quaternion.fromAngleAxis for facing direction");
    }

    @Test
    void sourceUsesUnitYForRotation() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("Vector3f.UNIT_Y"),
                "CirclePatrolControl must rotate around Vector3f.UNIT_Y for facing direction");
    }

    @Test
    void sourceUsesSetLocalRotation() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("setLocalRotation"),
                "CirclePatrolControl must use setLocalRotation for facing direction");
    }

    // ================================================================== //
    //  Source-level — tangent direction (angle + PI/2)
    // ================================================================== //

    @Test
    void sourceUsesNegatedAngleForTangentDirection() throws IOException {
        String content = readSourceFile();
        // The tangent direction at angle theta is (-sin(theta), 0, cos(theta)).
        // jME's default forward is +Z. Rotating +Z by -theta around Y gives
        // (-sin(theta), 0, cos(theta)), which is exactly the tangent direction.
        // So the facing angle is -angle (negation of the patrol angle).
        assertTrue(content.contains("-angle"),
                "CirclePatrolControl must use -angle for tangent direction facing");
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

    private String readSourceFile() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/enemy/CirclePatrolControl.java");
        assertTrue(Files.exists(source),
                "CirclePatrolControl.java source must exist");
        return Files.readString(source);
    }
}
