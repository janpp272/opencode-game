package com.fps.weapon;

import com.jme3.app.state.BaseAppState;
import com.jme3.audio.AudioNode;
import com.jme3.input.controls.ActionListener;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link WeaponState} — verifies class hierarchy,
 * interface implementation, public API, constant declarations, audio resource,
 * ShootingState deletion, and hitscan hit detection infrastructure without
 * starting the jME rendering pipeline (KL-005).
 */
class WeaponStateTest {

    // ------------------------------------------------------------------ //
    //  Class hierarchy and modifiers
    // ------------------------------------------------------------------ //

    @Test
    void extendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(WeaponState.class),
                "WeaponState must extend BaseAppState");
    }

    @Test
    void implementsActionListener() {
        assertTrue(ActionListener.class.isAssignableFrom(WeaponState.class),
                "WeaponState must implement ActionListener");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(WeaponState.class.getModifiers()),
                "WeaponState must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(WeaponState.class.getModifiers()),
                "WeaponState must not be abstract");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.weapon", WeaponState.class.getPackageName(),
                "WeaponState must be in the com.fps.weapon package");
    }

    // ------------------------------------------------------------------ //
    //  Constants
    // ------------------------------------------------------------------ //

    @Test
    void hasMappingShootConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = WeaponState.class.getField("MAPPING_SHOOT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_SHOOT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_SHOOT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_SHOOT must be final");
        assertEquals(String.class, field.getType(), "MAPPING_SHOOT must be of type String");

        String value = (String) field.get(null);
        assertNotNull(value, "MAPPING_SHOOT must not be null");
        assertEquals("Shoot", value, "MAPPING_SHOOT must equal \"Shoot\"");
    }

    @Test
    void hasMappingReloadConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = WeaponState.class.getField("MAPPING_RELOAD");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_RELOAD must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_RELOAD must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_RELOAD must be final");
        assertEquals(String.class, field.getType(), "MAPPING_RELOAD must be of type String");

        String value = (String) field.get(null);
        assertNotNull(value, "MAPPING_RELOAD must not be null");
        assertEquals("Reload", value, "MAPPING_RELOAD must equal \"Reload\"");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "WeaponState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "WeaponState must override cleanup(Application)");
    }

    @Test
    void declaresUpdateMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getDeclaredMethod("update", float.class);
        assertNotNull(method, "WeaponState must override update(float)");
    }

    // ------------------------------------------------------------------ //
    //  ActionListener interface
    // ------------------------------------------------------------------ //

    @Test
    void declaresOnActionMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getMethod("onAction",
                String.class, boolean.class, float.class);
        assertNotNull(method, "WeaponState must implement onAction(String, boolean, float)");
    }

    // ------------------------------------------------------------------ //
    //  Audio resource
    // ------------------------------------------------------------------ //

    @Test
    void shotSoundResourceExistsOnClasspath() {
        InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("Sounds/shot.wav");
        assertNotNull(stream, "Sounds/shot.wav must exist on the classpath");
    }

    // ------------------------------------------------------------------ //
    //  ShootingState deletion verification
    // ------------------------------------------------------------------ //

    @Test
    void shootingStateClassDoesNotExist() {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.fps.shooting.ShootingState"),
                "ShootingState must not exist — it has been replaced by WeaponState");
    }

    @Test
    void mainSourceDoesNotContainShootingState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java source file must exist");
        String content = Files.readString(mainSource);
        assertFalse(content.contains("ShootingState"),
                "Main.java must not reference ShootingState — it has been replaced by WeaponState");
    }

    // ------------------------------------------------------------------ //
    //  Hit detection — MAX_RANGE constant (AC-05)
    // ------------------------------------------------------------------ //

    @Test
    void hasMaxRangeConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = WeaponState.class.getField("MAX_RANGE");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAX_RANGE must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAX_RANGE must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAX_RANGE must be final");
        assertEquals(float.class, field.getType(), "MAX_RANGE must be of type float");

        float value = (float) field.get(null);
        assertTrue(value > 0, "MAX_RANGE must be a positive value");
    }

    // ------------------------------------------------------------------ //
    //  Hit detection — extracted method exists (AC-06)
    // ------------------------------------------------------------------ //

    @Test
    void declaresPerformHitDetectionMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getDeclaredMethod("performHitDetection");
        assertNotNull(method, "WeaponState must declare performHitDetection()");
        assertTrue(Modifier.isPrivate(method.getModifiers()),
                "performHitDetection() must be private");
    }

    // ------------------------------------------------------------------ //
    //  Hit detection — getter methods for hit result (AC-04, AC-05)
    // ------------------------------------------------------------------ //

    @Test
    void declaresGetLastHitPointMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getMethod("getLastHitPoint");
        assertNotNull(method, "WeaponState must declare getLastHitPoint()");
        assertEquals(Vector3f.class, method.getReturnType(),
                "getLastHitPoint() must return Vector3f");
    }

    @Test
    void declaresGetLastHitEnemyMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getMethod("getLastHitEnemy");
        assertNotNull(method, "WeaponState must declare getLastHitEnemy()");
        assertEquals(Node.class, method.getReturnType(),
                "getLastHitEnemy() must return Node");
    }

    // ------------------------------------------------------------------ //
    //  Hit detection — source-level Ray and CollisionResults usage (AC-01, AC-02)
    // ------------------------------------------------------------------ //

    @Test
    void sourceImportsRay() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        assertTrue(Files.exists(source), "WeaponState.java source file must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.math.Ray;"),
                "WeaponState must import com.jme3.math.Ray");
    }

    @Test
    void sourceImportsCollisionResults() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.collision.CollisionResults;"),
                "WeaponState must import com.jme3.collision.CollisionResults");
    }

    @Test
    void sourceImportsCollisionResult() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.collision.CollisionResult;"),
                "WeaponState must import com.jme3.collision.CollisionResult");
    }

    @Test
    void sourceUsesCollideWith() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("collideWith("),
                "WeaponState must call collideWith() for scene-graph raycast");
    }

    @Test
    void sourceUsesGetClosestCollision() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("getClosestCollision()"),
                "WeaponState must call getClosestCollision() to find nearest hit");
    }

    // ------------------------------------------------------------------ //
    //  Hit detection — parent-chain traversal to CHARACTER_NODE (AC-03)
    // ------------------------------------------------------------------ //

    @Test
    void sourceUsesGetParentForTraversal() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains(".getParent()"),
                "WeaponState must use getParent() for parent-chain traversal");
    }

    @Test
    void sourceReferencesCharacterNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("BlockCharacterFactory.CHARACTER_NODE"),
                "WeaponState must reference BlockCharacterFactory.CHARACTER_NODE for enemy identification");
    }

    @Test
    void sourceImportsBlockCharacterFactory() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.fps.character.BlockCharacterFactory;"),
                "WeaponState must import BlockCharacterFactory");
    }

    // ------------------------------------------------------------------ //
    //  Hit detection — absence of physics-based raycast (AC-02)
    //  (KL-026: do not name the forbidden method in Javadoc)
    // ------------------------------------------------------------------ //

    @Test
    void sourceDoesNotUsePhysicsRay() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        // Check only non-comment lines for the forbidden physics ray call
        String[] lines = content.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("//") || trimmed.startsWith("*")
                    || trimmed.startsWith("/*")) {
                continue; // skip comment lines
            }
            assertFalse(trimmed.contains("rayTest("),
                    "WeaponState code must not call rayTest() — scene-graph ray is required");
        }
    }

    @Test
    void sourceDoesNotImportPhysicsRayTestResult() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertFalse(content.contains("import com.jme3.bullet"),
                "WeaponState must not import from com.jme3.bullet — uses scene-graph ray, not physics ray");
    }

    // ------------------------------------------------------------------ //
    //  TICKET-014-02 — Damage wiring: EnemyHealthControl integration
    // ------------------------------------------------------------------ //

    @Test
    void sourceImportsEnemyHealthControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.fps.enemy.EnemyHealthControl;"),
                "WeaponState must import EnemyHealthControl for damage delivery");
    }

    @Test
    void sourceGetsEnemyHealthControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("getControl(EnemyHealthControl.class)"),
                "WeaponState must retrieve EnemyHealthControl via getControl()");
    }

    @Test
    void sourceCallsTakeDamage() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("takeDamage("),
                "WeaponState must call takeDamage() on the EnemyHealthControl");
    }

    @Test
    void sourceUsesDamagePerShotConstant() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("EnemyHealthControl.DAMAGE_PER_SHOT"),
                "WeaponState must use EnemyHealthControl.DAMAGE_PER_SHOT constant for damage amount");
    }

    // ------------------------------------------------------------------ //
    //  TICKET-014-03 — Tracer spawning integration
    // ------------------------------------------------------------------ //

    @Test
    void sourceCreatesTracerViaFactory() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("TracerFactory.createTracer("),
                "WeaponState must create tracers via TracerFactory.createTracer()");
    }

    @Test
    void sourceAttachesTracerToRootNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("rootNode.attachChild(tracer"),
                "WeaponState must attach the tracer to rootNode");
    }

    @Test
    void sourceCallsSpawnTracerAfterHitDetection() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        // Verify spawnTracer is called (either directly or as a method)
        assertTrue(content.contains("spawnTracer()"),
                "WeaponState must call spawnTracer() to spawn a tracer on fire");
    }

    @Test
    void declaresSpawnTracerMethod() throws NoSuchMethodException {
        Method method = WeaponState.class.getDeclaredMethod("spawnTracer");
        assertNotNull(method, "WeaponState must declare spawnTracer()");
        assertTrue(Modifier.isPrivate(method.getModifiers()),
                "spawnTracer() must be private");
    }

    // ------------------------------------------------------------------ //
    //  TICKET-014-05 — Aggro-on-hit: alertToPlayer() call
    // ------------------------------------------------------------------ //

    @Test
    void sourceImportsEnemyBehaviorControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.fps.enemy.EnemyBehaviorControl;"),
                "WeaponState must import EnemyBehaviorControl for aggro-on-hit");
    }

    @Test
    void sourceCallsAlertToPlayer() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("alertToPlayer()"),
                "WeaponState must call alertToPlayer() on hit to trigger aggro");
    }

    @Test
    void sourceGetsEnemyBehaviorControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/weapon/WeaponState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("getControl(EnemyBehaviorControl.class)"),
                "WeaponState must retrieve EnemyBehaviorControl via getControl()");
    }
}
