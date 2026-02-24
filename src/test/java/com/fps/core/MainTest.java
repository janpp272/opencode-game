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
    void bulletAppStateClassIsOnClasspath() {
        // Verifies jme3-bullet dependency is available at compile/test time.
        assertDoesNotThrow(() -> Class.forName("com.jme3.bullet.BulletAppState"),
                "BulletAppState must be on the classpath (jme3-bullet dependency)");
    }

    @Test
    void buildGradleDeclaresJme3JbulletDependency() throws IOException {
        Path buildFile = Path.of("build.gradle.kts");
        assertTrue(Files.exists(buildFile), "build.gradle.kts must exist");
        String content = Files.readString(buildFile);
        assertTrue(content.contains("jme3-jbullet:"),
                "build.gradle.kts must declare jme3-jbullet dependency");
    }

    // --- MAIN_MENU boot sequence (TICKET-015-03) ---

    @Test
    void mainRegistersGameManager() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java must exist");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("stateManager.attach(new GameManager())"),
                "Main.java must register GameManager via stateManager.attach");
    }

    @Test
    void mainRegistersMainMenuState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java must exist");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("stateManager.attach(new MainMenuState())"),
                "Main.java must register MainMenuState via stateManager.attach");
    }

    @Test
    void mainRegistersMainMenuStateAfterGameManager() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);

        int gameManagerPos = content.indexOf("stateManager.attach(new GameManager())");
        int mainMenuPos = content.indexOf("stateManager.attach(new MainMenuState())");

        assertTrue(gameManagerPos > 0, "GameManager must be registered in Main.java");
        assertTrue(mainMenuPos > 0, "MainMenuState must be registered in Main.java");
        assertTrue(mainMenuPos > gameManagerPos,
                "MainMenuState must be registered after GameManager");
    }

    @Test
    void mainDoesNotAttachGameplayStatesAtStartup() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);

        // Gameplay AppStates should NOT be attached directly in Main.java anymore.
        // GameManager.startGame() handles this dynamically.
        assertFalse(content.contains("new MapState()"),
                "Main.java must NOT attach MapState at startup (ADR-011)");
        assertFalse(content.contains("new PlayerInputState()"),
                "Main.java must NOT attach PlayerInputState at startup (ADR-011)");
        assertFalse(content.contains("new PlayerControlState()"),
                "Main.java must NOT attach PlayerControlState at startup (ADR-011)");
        assertFalse(content.contains("new HudState()"),
                "Main.java must NOT attach HudState at startup (ADR-011)");
        assertFalse(content.contains("new EnemyState()"),
                "Main.java must NOT attach EnemyState at startup (ADR-011)");
        assertFalse(content.contains("new BulletAppState()"),
                "Main.java must NOT attach BulletAppState at startup (ADR-011)");
    }

    @Test
    void mainDeletesEscMapping() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java must exist");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("inputManager.deleteMapping(SimpleApplication.INPUT_MAPPING_EXIT)"),
                "Main.java must delete the default ESC mapping");
    }

    @Test
    void mainDeletesEscMappingBeforeStateRegistration() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);

        int deletePos = content.indexOf("inputManager.deleteMapping(SimpleApplication.INPUT_MAPPING_EXIT)");
        int firstAttach = content.indexOf("stateManager.attach(");

        assertTrue(deletePos > 0, "ESC mapping deletion must exist");
        assertTrue(firstAttach > 0, "State registration must exist");
        assertTrue(deletePos < firstAttach,
                "ESC mapping must be deleted before any state registration");
    }

    @Test
    void mainImportsMainMenuState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("import com.fps.menu.MainMenuState;"),
                "Main.java must import MainMenuState");
    }
}
