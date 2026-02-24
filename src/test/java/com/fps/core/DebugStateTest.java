package com.fps.core;

import com.jme3.app.state.BaseAppState;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for DebugState (KL-005: headless CI compatible).
 *
 * <p>Verifies class hierarchy, package membership, constants, field defaults,
 * and source-level integration with Main.java.
 */
class DebugStateTest {

    // --- Structural/reflective tests ---

    @Test
    void debugStateExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(DebugState.class),
                "DebugState must extend BaseAppState");
    }

    @Test
    void debugStateIsInCorrectPackage() {
        assertEquals("com.fps.core", DebugState.class.getPackageName(),
                "DebugState must be in com.fps.core package");
    }

    @Test
    void mappingToggleDebugConstantExists() throws NoSuchFieldException {
        Field field = DebugState.class.getDeclaredField("MAPPING_TOGGLE_DEBUG");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "MAPPING_TOGGLE_DEBUG must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "MAPPING_TOGGLE_DEBUG must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "MAPPING_TOGGLE_DEBUG must be final");
        assertEquals(String.class, field.getType(),
                "MAPPING_TOGGLE_DEBUG must be of type String");
    }

    @Test
    void mappingToggleDebugValue() {
        assertEquals("ToggleDebug", DebugState.MAPPING_TOGGLE_DEBUG,
                "MAPPING_TOGGLE_DEBUG must be 'ToggleDebug'");
    }

    @Test
    void debugVisibleFieldExists() throws NoSuchFieldException {
        Field field = DebugState.class.getDeclaredField("debugVisible");
        assertTrue(Modifier.isPrivate(field.getModifiers()),
                "debugVisible must be private");
        assertFalse(Modifier.isStatic(field.getModifiers()),
                "debugVisible must not be static");
        assertEquals(boolean.class, field.getType(),
                "debugVisible must be of type boolean");
    }

    @Test
    void debugVisibleDefaultsToFalse() throws Exception {
        Field field = DebugState.class.getDeclaredField("debugVisible");
        field.setAccessible(true);
        DebugState state = new DebugState();
        assertFalse((boolean) field.get(state),
                "debugVisible must default to false");
    }

    // --- Source-level tests ---

    @Test
    void gameManagerReferencesDebugState() throws IOException {
        // Since TICKET-015-03, gameplay AppStates are attached by GameManager.startGame()
        Path gmSource = Path.of("src/main/java/com/fps/core/GameManager.java");
        assertTrue(Files.exists(gmSource), "GameManager.java must exist");
        String content = Files.readString(gmSource);
        assertTrue(content.contains("new DebugState()"),
                "GameManager must instantiate DebugState in startGame()");
    }

    @Test
    void mainContainsSetDisplayStatViewFalse() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("setDisplayStatView(false)"),
                "Main.java must contain setDisplayStatView(false)");
    }

    @Test
    void mainContainsSetDisplayFpsFalse() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("setDisplayFps(false)"),
                "Main.java must contain setDisplayFps(false)");
    }

    @Test
    void mainPhysicsDebugIsFalse() {
        assertFalse(Main.PHYSICS_DEBUG,
                "PHYSICS_DEBUG must be false (debug off by default)");
    }

    @Test
    void debugStateRegisteredAfterHudState() throws IOException {
        // Since TICKET-015-03, gameplay AppStates are attached by GameManager.startGame()
        Path gmSource = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(gmSource);
        int hudPos = content.indexOf("new HudState()");
        int debugPos = content.indexOf("new DebugState()");
        assertTrue(hudPos > 0, "HudState must be attached in GameManager");
        assertTrue(debugPos > 0, "DebugState must be attached in GameManager");
        assertTrue(debugPos > hudPos,
                "DebugState must be registered after HudState");
    }

    @Test
    void debugStateSourceUsesF5KeyInput() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/DebugState.java");
        assertTrue(Files.exists(source), "DebugState.java must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("KeyInput.KEY_F5"),
                "DebugState must use KeyInput.KEY_F5 for the toggle mapping");
    }

    @Test
    void debugStateSourceUsesActionListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/DebugState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("ActionListener"),
                "DebugState must use ActionListener for input handling");
    }

    @Test
    void debugStateSourceCallsSetDebugEnabled() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/DebugState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("setDebugEnabled"),
                "DebugState must call setDebugEnabled on BulletAppState");
    }

    @Test
    void debugStateSourceCleansUpMapping() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/DebugState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("deleteMapping"),
                "DebugState cleanup must call deleteMapping");
        assertTrue(content.contains("removeListener"),
                "DebugState cleanup must call removeListener");
    }
}
