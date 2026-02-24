package com.fps.enemy;

import com.jme3.app.state.BaseAppState;
import com.jme3.math.Vector3f;
import com.jme3.scene.Spatial;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link EnemyState}.
 *
 * <p>All tests are reflective / structural only — no jME rendering pipeline
 * is started (KL-005). Tests verify class structure, method signatures,
 * named constants, and source-level patterns.
 *
 * <p>TICKET-012-02: Verifies AC-01 through AC-10 structurally.
 * <p>TICKET-013-02: Updated for EnemyBehaviorControl replacement,
 * Grid2D/AStarPathfinder integration, onDisable, getEnemySpatial.
 */
class EnemyStateTest {

    // ================================================================== //
    //  AC-01: Class exists in com.fps.enemy and extends BaseAppState
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.enemy", EnemyState.class.getPackageName(),
                "EnemyState must be in the com.fps.enemy package");
    }

    @Test
    void classIsPublic() {
        assertTrue(Modifier.isPublic(EnemyState.class.getModifiers()),
                "EnemyState must be a public class");
    }

    @Test
    void classExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(EnemyState.class),
                "EnemyState must extend BaseAppState");
    }

    @Test
    void classIsNotAbstract() {
        assertFalse(Modifier.isAbstract(EnemyState.class.getModifiers()),
                "EnemyState must not be abstract (it is a concrete AppState)");
    }

    // ================================================================== //
    //  AC-02: initialize and cleanup methods exist
    // ================================================================== //

    @Test
    void initializeMethodExists() throws NoSuchMethodException {
        Method method = EnemyState.class.getDeclaredMethod(
                "initialize", com.jme3.app.Application.class);
        assertNotNull(method,
                "EnemyState must declare initialize(Application)");
    }

    @Test
    void initializeIsProtected() throws NoSuchMethodException {
        Method method = EnemyState.class.getDeclaredMethod(
                "initialize", com.jme3.app.Application.class);
        assertTrue(Modifier.isProtected(method.getModifiers()),
                "initialize must be protected (overrides BaseAppState)");
    }

    @Test
    void cleanupMethodExists() throws NoSuchMethodException {
        Method method = EnemyState.class.getDeclaredMethod(
                "cleanup", com.jme3.app.Application.class);
        assertNotNull(method,
                "EnemyState must declare cleanup(Application)");
    }

    @Test
    void cleanupIsProtected() throws NoSuchMethodException {
        Method method = EnemyState.class.getDeclaredMethod(
                "cleanup", com.jme3.app.Application.class);
        assertTrue(Modifier.isProtected(method.getModifiers()),
                "cleanup must be protected (overrides BaseAppState)");
    }

    @Test
    void onEnableMethodExists() throws NoSuchMethodException {
        Method method = EnemyState.class.getDeclaredMethod("onEnable");
        assertNotNull(method,
                "EnemyState must declare onEnable()");
    }

    @Test
    void onDisableMethodExists() throws NoSuchMethodException {
        Method method = EnemyState.class.getDeclaredMethod("onDisable");
        assertNotNull(method,
                "EnemyState must declare onDisable()");
    }

    // ================================================================== //
    //  AC-03: Spawn position constant exists
    // ================================================================== //

    @Test
    void hasSpawnPositionConstant() throws NoSuchFieldException {
        Field field = EnemyState.class.getField("SPAWN_POSITION");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "SPAWN_POSITION must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "SPAWN_POSITION must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "SPAWN_POSITION must be final");
        assertEquals(Vector3f.class, field.getType(),
                "SPAWN_POSITION must be of type Vector3f");
    }

    @Test
    void spawnPositionIsWithinMapBounds() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = EnemyState.class.getField("SPAWN_POSITION");
        Vector3f pos = (Vector3f) field.get(null);
        assertNotNull(pos, "SPAWN_POSITION must not be null");
        // Map is ±30 on each axis; spawn must be well within bounds
        assertTrue(Math.abs(pos.x) < 30f,
                "SPAWN_POSITION X must be within map bounds (±30)");
        assertTrue(Math.abs(pos.z) < 30f,
                "SPAWN_POSITION Z must be within map bounds (±30)");
    }

    @Test
    void spawnPositionApproximately10To15UnitsFromCenter() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = EnemyState.class.getField("SPAWN_POSITION");
        Vector3f pos = (Vector3f) field.get(null);
        float distFromCenter = (float) Math.sqrt(pos.x * pos.x + pos.z * pos.z);
        assertTrue(distFromCenter >= 9f && distFromCenter <= 20f,
                "SPAWN_POSITION should be approximately 10-15 units from center, "
                + "actual: " + distFromCenter);
    }

    @Test
    void spawnPositionClearsPatrolRadiusFromWalls() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = EnemyState.class.getField("SPAWN_POSITION");
        Vector3f pos = (Vector3f) field.get(null);
        float patrolRadius = EnemyBehaviorControl.PATROL_RADIUS;
        float minClearance = patrolRadius + 1f;
        // Distance to nearest wall on each axis (map extends to ±30)
        float distToWallX = 30f - Math.abs(pos.x);
        float distToWallZ = 30f - Math.abs(pos.z);
        assertTrue(distToWallX >= minClearance,
                "SPAWN_POSITION X must be at least PATROL_RADIUS + 1 from walls, "
                + "actual clearance: " + distToWallX);
        assertTrue(distToWallZ >= minClearance,
                "SPAWN_POSITION Z must be at least PATROL_RADIUS + 1 from walls, "
                + "actual clearance: " + distToWallZ);
    }

    @Test
    void spawnPositionYIsAtGroundLevel() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = EnemyState.class.getField("SPAWN_POSITION");
        Vector3f pos = (Vector3f) field.get(null);
        assertEquals(0f, pos.y, 0.01f,
                "SPAWN_POSITION Y must be at ground level (0)");
    }

    // ================================================================== //
    //  Source-level: imports BlockCharacterFactory and WalkAnimationControl
    // ================================================================== //

    @Test
    void sourceImportsBlockCharacterFactory() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.character.BlockCharacterFactory"),
                "EnemyState must import BlockCharacterFactory");
    }

    @Test
    void sourceImportsWalkAnimationControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.character.WalkAnimationControl"),
                "EnemyState must import WalkAnimationControl");
    }

    // ================================================================== //
    //  AC-10: Source references EnemyBehaviorControl (not CirclePatrolControl)
    // ================================================================== //

    @Test
    void sourceReferencesEnemyBehaviorControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("EnemyBehaviorControl"),
                "EnemyState must reference EnemyBehaviorControl");
    }

    @Test
    void sourceDoesNotReferenceCirclePatrolControl() throws IOException {
        String content = readSourceFile();
        assertFalse(content.contains("CirclePatrolControl"),
                "EnemyState must NOT reference CirclePatrolControl (replaced by "
                + "EnemyBehaviorControl in TICKET-013-02)");
    }

    @Test
    void sourceCreatesEnemyBehaviorControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("new EnemyBehaviorControl("),
                "EnemyState must construct EnemyBehaviorControl");
    }

    // ================================================================== //
    //  AC-02: Source uses BlockCharacterFactory.createBlockCharacter
    // ================================================================== //

    @Test
    void sourceUsesCreateBlockCharacter() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("BlockCharacterFactory.createBlockCharacter"),
                "EnemyState must call BlockCharacterFactory.createBlockCharacter()");
    }

    // ================================================================== //
    //  AC-05: Source attaches WalkAnimationControl with setWalking(true)
    // ================================================================== //

    @Test
    void sourceAttachesWalkAnimationControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("WalkAnimationControl"),
                "EnemyState must use WalkAnimationControl");
    }

    @Test
    void sourceCallsSetWalkingTrue() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("setWalking(true)"),
                "EnemyState must call setWalking(true) to enable walking animation");
    }

    // ================================================================== //
    //  AC-11: Source constructs Grid2D and AStarPathfinder
    // ================================================================== //

    @Test
    void sourceImportsGrid2D() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.ai.Grid2D"),
                "EnemyState must import Grid2D for navigation grid construction");
    }

    @Test
    void sourceImportsAStarPathfinder() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.ai.AStarPathfinder"),
                "EnemyState must import AStarPathfinder for pathfinding construction");
    }

    @Test
    void sourceConstructsGrid2D() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("new Grid2D("),
                "EnemyState must construct Grid2D from scene graph");
    }

    @Test
    void sourceConstructsAStarPathfinder() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("new AStarPathfinder("),
                "EnemyState must construct AStarPathfinder with the navigation grid");
    }

    // ================================================================== //
    //  AC-10: Source gets player spatial from PlayerControlState
    // ================================================================== //

    @Test
    void sourceImportsPlayerControlState() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("import com.fps.player.PlayerControlState"),
                "EnemyState must import PlayerControlState to get player spatial");
    }

    @Test
    void sourceCallsGetPlayerNode() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("getPlayerNode()"),
                "EnemyState must call getPlayerNode() on PlayerControlState");
    }

    // ================================================================== //
    //  AC-09: No physics controls in source
    // ================================================================== //

    @Test
    void sourceDoesNotUseBetterCharacterControl() throws IOException {
        String content = readSourceFile();
        assertFalse(content.contains("BetterCharacterControl"),
                "EnemyState must NOT use BetterCharacterControl (AC-09, REQ-012-10)");
    }

    @Test
    void sourceDoesNotUseRigidBodyControl() throws IOException {
        String content = readSourceFile();
        assertFalse(content.contains("RigidBodyControl"),
                "EnemyState must NOT use RigidBodyControl (AC-09, REQ-012-10)");
    }

    // ================================================================== //
    //  AC-07: Main.java references EnemyState
    // ================================================================== //

    @Test
    void mainJavaImportsEnemyState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java must exist");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("import com.fps.enemy.EnemyState"),
                "Main.java must import EnemyState");
    }

    @Test
    void mainJavaRegistersEnemyState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("stateManager.attach(new EnemyState())"),
                "Main.java must register EnemyState via stateManager.attach");
    }

    @Test
    void mainJavaRegistersEnemyStateAfterWeaponState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        int weaponPos = content.indexOf("stateManager.attach(new WeaponState())");
        int enemyPos = content.indexOf("stateManager.attach(new EnemyState())");
        assertTrue(weaponPos > 0, "WeaponState must be registered in Main.java");
        assertTrue(enemyPos > 0, "EnemyState must be registered in Main.java");
        assertTrue(weaponPos < enemyPos,
                "EnemyState must be registered AFTER WeaponState");
    }

    @Test
    void mainJavaRegistersEnemyStateBeforeHudState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        int enemyPos = content.indexOf("stateManager.attach(new EnemyState())");
        int hudPos = content.indexOf("stateManager.attach(new HudState())");
        assertTrue(enemyPos > 0, "EnemyState must be registered in Main.java");
        assertTrue(hudPos > 0, "HudState must be registered in Main.java");
        assertTrue(enemyPos < hudPos,
                "EnemyState must be registered BEFORE HudState");
    }

    // ================================================================== //
    //  AC-08: Cleanup removes controls and detaches from rootNode
    // ================================================================== //

    @Test
    void sourceRemovesControlsInCleanup() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("removeControl"),
                "EnemyState cleanup must remove controls from enemy Node");
    }

    @Test
    void sourceDetachesFromParentInCleanup() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("removeFromParent"),
                "EnemyState cleanup must detach enemy Node from scene graph");
    }

    // ================================================================== //
    //  Source extends BaseAppState
    // ================================================================== //

    @Test
    void sourceExtendsBaseAppState() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("extends BaseAppState"),
                "EnemyState source must declare 'extends BaseAppState'");
    }

    // ================================================================== //
    //  AC-15: onDisable disables controls (REQ-013-24)
    // ================================================================== //

    @Test
    void sourceOnDisableCallsSetEnabledFalse() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("setEnabled(false)"),
                "EnemyState onDisable() must call setEnabled(false) on controls");
    }

    @Test
    void sourceOnDisableIteratesControls() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("getNumControls"),
                "EnemyState onDisable() must iterate controls via getNumControls");
    }

    // ================================================================== //
    //  getEnemySpatial() public method
    // ================================================================== //

    @Test
    void hasGetEnemySpatialMethod() throws NoSuchMethodException {
        Method method = EnemyState.class.getDeclaredMethod("getEnemySpatial");
        assertNotNull(method,
                "EnemyState must declare getEnemySpatial()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getEnemySpatial must be public");
        assertEquals(Spatial.class, method.getReturnType(),
                "getEnemySpatial must return Spatial");
    }

    // ================================================================== //
    //  TICKET-014-02 AC-04: Source attaches EnemyHealthControl
    // ================================================================== //

    @Test
    void sourceImportsEnemyHealthControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("EnemyHealthControl"),
                "EnemyState must reference EnemyHealthControl");
    }

    @Test
    void sourceCreatesEnemyHealthControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("new EnemyHealthControl()"),
                "EnemyState must construct EnemyHealthControl");
    }

    @Test
    void sourceAttachesEnemyHealthControl() throws IOException {
        String content = readSourceFile();
        assertTrue(content.contains("addControl(healthControl)"),
                "EnemyState must attach EnemyHealthControl to the enemy Node");
    }

    // ================================================================== //
    //  Helpers
    // ================================================================== //

    private String readSourceFile() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/enemy/EnemyState.java");
        assertTrue(Files.exists(source),
                "EnemyState.java source must exist");
        return Files.readString(source);
    }
}
