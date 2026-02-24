package com.fps.player;

import com.jme3.app.state.BaseAppState;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link PlayerHealthState}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005). Tests verify class structure, method signatures,
 * named constants, and source-level patterns.
 *
 * <p>TICKET-013-03: Verifies AC-01 through AC-11 structurally.
 */
class PlayerHealthStateTest {

    // ================================================================== //
    //  AC-01: Class exists in com.fps.player and extends BaseAppState
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.player", PlayerHealthState.class.getPackageName(),
                "PlayerHealthState must be in the com.fps.player package");
    }

    @Test
    void classIsPublic() {
        assertTrue(Modifier.isPublic(PlayerHealthState.class.getModifiers()),
                "PlayerHealthState must be a public class");
    }

    @Test
    void classExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(PlayerHealthState.class),
                "PlayerHealthState must extend BaseAppState");
    }

    @Test
    void classIsNotAbstract() {
        assertFalse(Modifier.isAbstract(PlayerHealthState.class.getModifiers()),
                "PlayerHealthState must not be abstract (it is a concrete AppState)");
    }

    // ================================================================== //
    //  AC-02: MAX_HEALTH constant exists with value 100
    // ================================================================== //

    @Test
    void hasMaxHealthConstant() throws NoSuchFieldException {
        Field field = PlayerHealthState.class.getField("MAX_HEALTH");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "MAX_HEALTH must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "MAX_HEALTH must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "MAX_HEALTH must be final");
        assertEquals(int.class, field.getType(),
                "MAX_HEALTH must be of type int");
    }

    @Test
    void maxHealthValueIs100() throws NoSuchFieldException, IllegalAccessException {
        Field field = PlayerHealthState.class.getField("MAX_HEALTH");
        assertEquals(100, field.getInt(null),
                "MAX_HEALTH must be 100");
    }

    // ================================================================== //
    //  AC-04: DAMAGE_RADIUS constant exists (~1.2-1.5 units)
    // ================================================================== //

    @Test
    void hasDamageRadiusConstant() throws NoSuchFieldException {
        Field field = PlayerHealthState.class.getField("DAMAGE_RADIUS");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "DAMAGE_RADIUS must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "DAMAGE_RADIUS must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "DAMAGE_RADIUS must be final");
        assertEquals(float.class, field.getType(),
                "DAMAGE_RADIUS must be of type float");
    }

    @Test
    void damageRadiusIsInExpectedRange() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = PlayerHealthState.class.getField("DAMAGE_RADIUS");
        float radius = field.getFloat(null);
        assertTrue(radius >= 1.0f && radius <= 2.0f,
                "DAMAGE_RADIUS should be approximately 1.2-1.5 units, "
                + "actual: " + radius);
    }

    // ================================================================== //
    //  AC-05: DAMAGE_PER_SECOND constant exists
    // ================================================================== //

    @Test
    void hasDamagePerSecondConstant() throws NoSuchFieldException {
        Field field = PlayerHealthState.class.getField("DAMAGE_PER_SECOND");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "DAMAGE_PER_SECOND must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "DAMAGE_PER_SECOND must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "DAMAGE_PER_SECOND must be final");
        assertEquals(float.class, field.getType(),
                "DAMAGE_PER_SECOND must be of type float");
    }

    @Test
    void damagePerSecondIsPositive() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = PlayerHealthState.class.getField("DAMAGE_PER_SECOND");
        float dps = field.getFloat(null);
        assertTrue(dps > 0f,
                "DAMAGE_PER_SECOND must be positive, actual: " + dps);
    }

    // ================================================================== //
    //  AC-02/AC-03: getHealth(), getMaxHealth(), isAlive() methods
    // ================================================================== //

    @Test
    void hasGetHealthMethod() throws NoSuchMethodException {
        Method method = PlayerHealthState.class.getDeclaredMethod("getHealth");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getHealth must be public");
        assertEquals(int.class, method.getReturnType(),
                "getHealth must return int");
    }

    @Test
    void hasGetMaxHealthMethod() throws NoSuchMethodException {
        Method method = PlayerHealthState.class.getDeclaredMethod("getMaxHealth");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getMaxHealth must be public");
        assertEquals(int.class, method.getReturnType(),
                "getMaxHealth must return int");
    }

    @Test
    void hasIsAliveMethod() throws NoSuchMethodException {
        Method method = PlayerHealthState.class.getDeclaredMethod("isAlive");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "isAlive must be public");
        assertEquals(boolean.class, method.getReturnType(),
                "isAlive must return boolean");
    }

    // ================================================================== //
    //  BaseAppState lifecycle methods exist (KL-010)
    // ================================================================== //

    @Test
    void initializeMethodExists() throws NoSuchMethodException {
        Method method = PlayerHealthState.class.getDeclaredMethod(
                "initialize", com.jme3.app.Application.class);
        assertNotNull(method,
                "PlayerHealthState must declare initialize(Application)");
        assertTrue(Modifier.isProtected(method.getModifiers()),
                "initialize must be protected (overrides BaseAppState)");
    }

    @Test
    void cleanupMethodExists() throws NoSuchMethodException {
        Method method = PlayerHealthState.class.getDeclaredMethod(
                "cleanup", com.jme3.app.Application.class);
        assertNotNull(method,
                "PlayerHealthState must declare cleanup(Application)");
        assertTrue(Modifier.isProtected(method.getModifiers()),
                "cleanup must be protected (overrides BaseAppState)");
    }

    @Test
    void onEnableMethodExists() throws NoSuchMethodException {
        Method method = PlayerHealthState.class.getDeclaredMethod("onEnable");
        assertNotNull(method,
                "PlayerHealthState must declare onEnable()");
    }

    @Test
    void onDisableMethodExists() throws NoSuchMethodException {
        Method method = PlayerHealthState.class.getDeclaredMethod("onDisable");
        assertNotNull(method,
                "PlayerHealthState must declare onDisable()");
    }

    @Test
    void updateMethodExists() throws NoSuchMethodException {
        Method method = PlayerHealthState.class.getDeclaredMethod(
                "update", float.class);
        assertNotNull(method,
                "PlayerHealthState must declare update(float)");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "update must be public");
    }

    // ================================================================== //
    //  Source extends BaseAppState
    // ================================================================== //

    @Test
    void sourceExtendsBaseAppState() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("extends BaseAppState"),
                "PlayerHealthState source must declare 'extends BaseAppState'");
    }

    // ================================================================== //
    //  AC-10: Source does NOT import forbidden physics classes
    // ================================================================== //

    @Test
    void sourceDoesNotImportGhostControl() throws IOException {
        String content = readSourceFile();
        assertFalse(content.contains("GhostControl"),
                "PlayerHealthState must NOT import or reference GhostControl "
                + "(damage uses distance, not physics)");
    }

    @Test
    void sourceDoesNotImportPhysicsCollisionListener() throws IOException {
        String content = readSourceFile();
        assertFalse(content.contains("PhysicsCollisionListener"),
                "PlayerHealthState must NOT import or reference "
                + "PhysicsCollisionListener (damage uses distance, not physics)");
    }

    @Test
    void sourceDoesNotImportBetterCharacterControl() throws IOException {
        String content = readSourceFile();
        assertFalse(content.contains("BetterCharacterControl"),
                "PlayerHealthState must NOT import BetterCharacterControl "
                + "(walk direction zeroing goes through PlayerControlState)");
    }

    // ================================================================== //
    //  AC-07: Source references sibling AppStates for death freeze
    // ================================================================== //

    @Test
    void sourceReferencesPlayerControlState() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("PlayerControlState"),
                "PlayerHealthState must reference PlayerControlState "
                + "for death-state disabling");
    }

    @Test
    void sourceReferencesPlayerInputState() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("PlayerInputState"),
                "PlayerHealthState must reference PlayerInputState "
                + "for death-state disabling");
    }

    @Test
    void sourceReferencesEnemyState() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("EnemyState"),
                "PlayerHealthState must reference EnemyState "
                + "for enemy position and death-state disabling");
    }

    // ================================================================== //
    //  AC-05: Source contains distance check and DPS damage model
    // ================================================================== //

    @Test
    void sourceContainsDistanceCheck() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("distance"),
                "PlayerHealthState must contain a distance check "
                + "between player and enemy positions");
    }

    @Test
    void sourceContainsDamageCalculationWithTpf() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("DAMAGE_PER_SECOND") && content.contains("tpf"),
                "PlayerHealthState must use DAMAGE_PER_SECOND * tpf for "
                + "frame-rate independent damage");
    }

    // ================================================================== //
    //  AC-07: Source disables sibling AppStates on death
    // ================================================================== //

    @Test
    void sourceCallsSetEnabledFalse() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("setEnabled(false)"),
                "PlayerHealthState must call setEnabled(false) on sibling "
                + "AppStates when health reaches 0");
    }

    // ================================================================== //
    //  AC-08: Source zeros walk direction before disabling
    // ================================================================== //

    @Test
    void sourceCallsStopMovement() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("stopMovement()"),
                "PlayerHealthState must call stopMovement() on "
                + "PlayerControlState before disabling it (REQ-013-25)");
    }

    // ================================================================== //
    //  AC-11: Source queries EnemyState for enemy spatial
    // ================================================================== //

    @Test
    void sourceCallsGetEnemySpatial() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("getEnemySpatial()"),
                "PlayerHealthState must call getEnemySpatial() on EnemyState "
                + "to get enemy position for distance checks");
    }

    // ================================================================== //
    //  TICKET-014-05: Dead-enemy guard (REQ-014-13)
    // ================================================================== //

    @Test
    void sourceImportsEnemyHealthControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.enemy.EnemyHealthControl;"),
                "PlayerHealthState must import EnemyHealthControl for "
                + "dead-enemy guard (REQ-014-13)");
    }

    @Test
    void sourceChecksIsAliveForGuard() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("isAlive()"),
                "PlayerHealthState must check isAlive() on the enemy health "
                + "control to guard against dead enemies (REQ-014-13)");
    }

    @Test
    void sourceChecksParentForGuard() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("getParent()"),
                "PlayerHealthState must check getParent() to guard against "
                + "enemies removed from the scene graph (REQ-014-13)");
    }

    // ================================================================== //
    //  TICKET-015-05: triggerDeath() notifies GameManager (AC-06)
    // ================================================================== //

    @Test
    void sourceImportsGameManager() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.core.GameManager;"),
                "PlayerHealthState must import GameManager "
                + "for death notification (TICKET-015-05, AC-06)");
    }

    @Test
    void sourceImportsGameState() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.core.GameState;"),
                "PlayerHealthState must import GameState "
                + "for death notification (TICKET-015-05, AC-06)");
    }

    @Test
    void triggerDeathCallsRequestStateDead() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("requestState(GameState.DEAD)"),
                "triggerDeath() must call gameManager.requestState(GameState.DEAD) "
                + "to notify GameManager of player death (TICKET-015-05, AC-06)");
    }

    @Test
    void triggerDeathLooksUpGameManager() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("getState(GameManager.class)"),
                "triggerDeath() must look up GameManager via getState() "
                + "for death notification (TICKET-015-05, AC-06)");
    }

    // ================================================================== //
    //  Helpers
    // ================================================================== //

    private String readSourceFile() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/player/PlayerHealthState.java");
        assertTrue(Files.exists(source),
                "PlayerHealthState.java source must exist");
        return Files.readString(source);
    }
}
