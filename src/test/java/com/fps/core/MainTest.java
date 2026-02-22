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
        // WorldState, PlayerInputState, PlayerControlState, ShootingState.
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);

        int bulletPos = content.indexOf("stateManager.attach(bulletAppState)");
        int worldPos = content.indexOf("stateManager.attach(new WorldState())");
        int inputPos = content.indexOf("stateManager.attach(new PlayerInputState())");
        int controlPos = content.indexOf("stateManager.attach(new PlayerControlState())");
        int shootingPos = content.indexOf("stateManager.attach(new ShootingState())");

        assertTrue(bulletPos > 0, "BulletAppState must be attached via stateManager");
        assertTrue(worldPos > 0, "WorldState must be attached via stateManager");
        assertTrue(inputPos > 0, "PlayerInputState must be attached via stateManager");
        assertTrue(controlPos > 0, "PlayerControlState must be attached via stateManager");
        assertTrue(shootingPos > 0, "ShootingState must be attached via stateManager");

        assertTrue(bulletPos < worldPos,
                "BulletAppState must be registered before WorldState");
        assertTrue(worldPos < inputPos,
                "WorldState must be registered before PlayerInputState");
        assertTrue(inputPos < controlPos,
                "PlayerInputState must be registered before PlayerControlState");
        assertTrue(controlPos < shootingPos,
                "PlayerControlState must be registered before ShootingState");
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
}
