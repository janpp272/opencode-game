package com.fps.core;

import com.jme3.app.SimpleApplication;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Main} that verify class structure and contract
 * without starting the jME rendering pipeline (which requires a display).
 */
class MainTest {

    @Test
    void mainExtendsSimpApplication() {
        assertTrue(SimpleApplication.class.isAssignableFrom(Main.class),
                "Main must extend SimpleApplication");
    }

    @Test
    void mainCanBeInstantiatedWithoutStarting() {
        // Verifies that the constructor doesn't trigger rendering or throw.
        Main app = new Main();
        assertNotNull(app, "Main instance should be created successfully");
    }

    @Test
    void mainHasPublicStaticMainMethod() throws NoSuchMethodException {
        Method mainMethod = Main.class.getMethod("main", String[].class);
        assertTrue(Modifier.isStatic(mainMethod.getModifiers()),
                "main(String[]) must be static");
        assertTrue(Modifier.isPublic(mainMethod.getModifiers()),
                "main(String[]) must be public");
        assertEquals(void.class, mainMethod.getReturnType(),
                "main(String[]) must return void");
    }

    @Test
    void simpleInitAppMethodExists() throws NoSuchMethodException {
        // Verify the override is declared on Main (not just inherited).
        Method initMethod = Main.class.getDeclaredMethod("simpleInitApp");
        assertNotNull(initMethod, "simpleInitApp() must be overridden in Main");
    }

    // --- TICKET-004-01: BulletAppState structural tests ---

    @Test
    void bulletAppStateClassIsOnClasspath() {
        // Verifies jme3-bullet dependency is available at compile/test time.
        assertDoesNotThrow(() -> Class.forName("com.jme3.bullet.BulletAppState"),
                "BulletAppState must be on the classpath (jme3-bullet dependency)");
    }

    @Test
    void mainImportsBulletAppState() throws IOException {
        // Verify that Main.java source file contains the BulletAppState import.
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java source file must exist");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("import com.jme3.bullet.BulletAppState;"),
                "Main.java must import BulletAppState");
    }

    @Test
    void mainSourceRegistersBulletAppStateBeforeOtherStates() throws IOException {
        // Verify registration order in source: BulletAppState appears before
        // MapState, PlayerInputState, PlayerControlState, InventoryState, WeaponState.
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);

        int bulletPos = content.indexOf("stateManager.attach(bulletAppState)");
        int mapPos = content.indexOf("stateManager.attach(new MapState())");
        int inputPos = content.indexOf("stateManager.attach(new PlayerInputState())");
        int controlPos = content.indexOf("stateManager.attach(new PlayerControlState())");
        int inventoryPos = content.indexOf("stateManager.attach(new InventoryState())");
        int weaponPos = content.indexOf("stateManager.attach(new WeaponState())");
        int enemyPos = content.indexOf("stateManager.attach(new EnemyState())");
        int healthPos = content.indexOf("stateManager.attach(new PlayerHealthState())");
        int hudPos = content.indexOf("stateManager.attach(new HudState())");

        assertTrue(bulletPos > 0, "BulletAppState must be attached via stateManager");
        assertTrue(mapPos > 0, "MapState must be attached via stateManager");
        assertTrue(inputPos > 0, "PlayerInputState must be attached via stateManager");
        assertTrue(controlPos > 0, "PlayerControlState must be attached via stateManager");
        assertTrue(inventoryPos > 0, "InventoryState must be attached via stateManager");
        assertTrue(weaponPos > 0, "WeaponState must be attached via stateManager");
        assertTrue(enemyPos > 0, "EnemyState must be attached via stateManager");
        assertTrue(healthPos > 0, "PlayerHealthState must be attached via stateManager");
        assertTrue(hudPos > 0, "HudState must be attached via stateManager");

        assertTrue(bulletPos < mapPos,
                "BulletAppState must be registered before MapState");
        assertTrue(mapPos < inputPos,
                "MapState must be registered before PlayerInputState");
        assertTrue(inputPos < controlPos,
                "PlayerInputState must be registered before PlayerControlState");
        assertTrue(controlPos < inventoryPos,
                "PlayerControlState must be registered before InventoryState");
        assertTrue(inventoryPos < weaponPos,
                "InventoryState must be registered before WeaponState");
        assertTrue(weaponPos < enemyPos,
                "WeaponState must be registered before EnemyState");
        assertTrue(enemyPos < healthPos,
                "EnemyState must be registered before PlayerHealthState");
        assertTrue(healthPos < hudPos,
                "PlayerHealthState must be registered before HudState");
    }

    @Test
    void mainHasPhysicsDebugConstant() throws NoSuchFieldException {
        Field debugField = Main.class.getDeclaredField("PHYSICS_DEBUG");
        assertTrue(Modifier.isPublic(debugField.getModifiers()),
                "PHYSICS_DEBUG must be public");
        assertTrue(Modifier.isStatic(debugField.getModifiers()),
                "PHYSICS_DEBUG must be static");
        assertTrue(Modifier.isFinal(debugField.getModifiers()),
                "PHYSICS_DEBUG must be final");
        assertEquals(boolean.class, debugField.getType(),
                "PHYSICS_DEBUG must be of type boolean");
    }

    @Test
    void buildGradleDeclaresJme3JbulletDependency() throws IOException {
        Path buildFile = Path.of("build.gradle.kts");
        assertTrue(Files.exists(buildFile), "build.gradle.kts must exist");
        String content = Files.readString(buildFile);
        assertTrue(content.contains("jme3-jbullet:"),
                "build.gradle.kts must declare jme3-jbullet dependency");
    }

    @Test
    void mainImportsHudState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("import com.fps.hud.HudState;"),
                "Main.java must import HudState");
    }

    // --- TICKET-013-03: PlayerHealthState registration tests ---

    @Test
    void mainImportsPlayerHealthState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("import com.fps.player.PlayerHealthState;"),
                "Main.java must import PlayerHealthState");
    }

    @Test
    void mainRegistersPlayerHealthState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("stateManager.attach(new PlayerHealthState())"),
                "Main.java must register PlayerHealthState via stateManager.attach");
    }

    @Test
    void mainRegistersPlayerHealthStateAfterEnemyState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        int enemyPos = content.indexOf("stateManager.attach(new EnemyState())");
        int healthPos = content.indexOf("stateManager.attach(new PlayerHealthState())");
        assertTrue(enemyPos > 0, "EnemyState must be registered in Main.java");
        assertTrue(healthPos > 0, "PlayerHealthState must be registered in Main.java");
        assertTrue(enemyPos < healthPos,
                "PlayerHealthState must be registered AFTER EnemyState");
    }

    @Test
    void mainRegistersPlayerHealthStateBeforeHudState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        int healthPos = content.indexOf("stateManager.attach(new PlayerHealthState())");
        int hudPos = content.indexOf("stateManager.attach(new HudState())");
        assertTrue(healthPos > 0, "PlayerHealthState must be registered in Main.java");
        assertTrue(hudPos > 0, "HudState must be registered in Main.java");
        assertTrue(healthPos < hudPos,
                "PlayerHealthState must be registered BEFORE HudState");
    }
}
