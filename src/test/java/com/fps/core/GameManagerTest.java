package com.fps.core;

import com.jme3.app.state.AppState;
import com.jme3.app.state.BaseAppState;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural/reflective tests for {@link GameManager} (KL-005: headless CI compatible).
 *
 * <p>Verifies class hierarchy, method signatures, field types, gameplay state list,
 * and source-level integration with Main.java and PlayerControlState.
 */
class GameManagerTest {

    // ------------------------------------------------------------------ //
    //  Class hierarchy and structure
    // ------------------------------------------------------------------ //

    @Test
    void gameManagerExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(GameManager.class),
                "GameManager must extend BaseAppState");
    }

    @Test
    void gameManagerIsInCorrectPackage() {
        assertEquals("com.fps.core", GameManager.class.getPackageName(),
                "GameManager must be in com.fps.core package");
    }

    @Test
    void gameManagerIsPublicClass() {
        assertTrue(Modifier.isPublic(GameManager.class.getModifiers()),
                "GameManager must be a public class");
    }

    @Test
    void gameManagerCanBeInstantiated() {
        GameManager manager = new GameManager();
        assertNotNull(manager, "GameManager instance should be created successfully");
    }

    // ------------------------------------------------------------------ //
    //  Method signatures
    // ------------------------------------------------------------------ //

    @Test
    void hasRequestStateMethod() throws NoSuchMethodException {
        Method method = GameManager.class.getMethod("requestState", GameState.class);
        assertNotNull(method, "GameManager must have requestState(GameState)");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "requestState must be public");
        assertEquals(void.class, method.getReturnType(),
                "requestState must return void");
    }

    @Test
    void hasGetCurrentStateMethod() throws NoSuchMethodException {
        Method method = GameManager.class.getMethod("getCurrentState");
        assertNotNull(method, "GameManager must have getCurrentState()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getCurrentState must be public");
        assertEquals(GameState.class, method.getReturnType(),
                "getCurrentState must return GameState");
    }

    @Test
    void hasGetGameSettingsMethod() throws NoSuchMethodException {
        Method method = GameManager.class.getMethod("getGameSettings");
        assertNotNull(method, "GameManager must have getGameSettings()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getGameSettings must be public");
        assertEquals(GameSettings.class, method.getReturnType(),
                "getGameSettings must return GameSettings");
    }

    @Test
    void gameSettingsIsNotNull() {
        GameManager manager = new GameManager();
        assertNotNull(manager.getGameSettings(),
                "getGameSettings() must not return null");
    }

    @Test
    void hasStartGameMethod() throws NoSuchMethodException {
        Method method = GameManager.class.getMethod("startGame");
        assertNotNull(method, "GameManager must have startGame()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "startGame must be public");
        assertEquals(void.class, method.getReturnType(),
                "startGame must return void");
    }

    @Test
    void hasReturnToMainMenuMethod() throws NoSuchMethodException {
        Method method = GameManager.class.getMethod("returnToMainMenu");
        assertNotNull(method, "GameManager must have returnToMainMenu()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "returnToMainMenu must be public");
        assertEquals(void.class, method.getReturnType(),
                "returnToMainMenu must return void");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods exist
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = GameManager.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "GameManager must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = GameManager.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "GameManager must override cleanup(Application)");
    }

    // ------------------------------------------------------------------ //
    //  GAMEPLAY_STATES field
    // ------------------------------------------------------------------ //

    @Test
    void gameplayStatesFieldExists() throws NoSuchFieldException {
        Field field = GameManager.class.getDeclaredField("GAMEPLAY_STATES");
        assertTrue(Modifier.isPublic(field.getModifiers()),
                "GAMEPLAY_STATES must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()),
                "GAMEPLAY_STATES must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "GAMEPLAY_STATES must be final");
    }

    @Test
    void gameplayStatesContainsExpectedClasses() {
        List<Class<? extends AppState>> states = GameManager.GAMEPLAY_STATES;
        assertNotNull(states, "GAMEPLAY_STATES must not be null");
        assertEquals(9, states.size(),
                "GAMEPLAY_STATES must contain 9 gameplay AppState classes");

        // Verify by class name to avoid importing all state classes
        List<String> stateNames = states.stream()
                .map(Class::getSimpleName)
                .toList();
        assertTrue(stateNames.contains("MapState"), "Must contain MapState");
        assertTrue(stateNames.contains("PlayerInputState"), "Must contain PlayerInputState");
        assertTrue(stateNames.contains("PlayerControlState"), "Must contain PlayerControlState");
        assertTrue(stateNames.contains("InventoryState"), "Must contain InventoryState");
        assertTrue(stateNames.contains("WeaponState"), "Must contain WeaponState");
        assertTrue(stateNames.contains("EnemyState"), "Must contain EnemyState");
        assertTrue(stateNames.contains("PlayerHealthState"), "Must contain PlayerHealthState");
        assertTrue(stateNames.contains("HudState"), "Must contain HudState");
        assertTrue(stateNames.contains("DebugState"), "Must contain DebugState");
    }

    @Test
    void gameplayStatesDoesNotContainBulletAppState() {
        List<String> stateNames = GameManager.GAMEPLAY_STATES.stream()
                .map(Class::getSimpleName)
                .toList();
        assertFalse(stateNames.contains("BulletAppState"),
                "GAMEPLAY_STATES must NOT contain BulletAppState (ADR-011)");
    }

    // ------------------------------------------------------------------ //
    //  Initial state (MAIN_MENU boot)
    // ------------------------------------------------------------------ //

    @Test
    void initialStateIsMainMenu() {
        GameManager manager = new GameManager();
        assertEquals(GameState.MAIN_MENU, manager.getCurrentState(),
                "GameManager must start in MAIN_MENU state");
    }

    // ------------------------------------------------------------------ //
    //  Source-level integration tests
    // ------------------------------------------------------------------ //

    @Test
    void mainRegistersGameManager() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java must exist");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("stateManager.attach(new GameManager())"),
                "Main.java must register GameManager via stateManager.attach");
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
    void playerControlStateDoesNotCallSetCursorVisible() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        assertTrue(Files.exists(source), "PlayerControlState.java must exist");
        String content = Files.readString(source);

        // Check that no actual method calls to setCursorVisible exist in code.
        // We need to be careful about Javadoc/comments (KL-026).
        // Split content into lines and check only non-comment lines.
        String[] lines = content.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            // Skip comment lines (single-line and multi-line Javadoc)
            if (trimmed.startsWith("//") || trimmed.startsWith("*") || trimmed.startsWith("/*")) {
                continue;
            }
            assertFalse(trimmed.contains("setCursorVisible"),
                    "PlayerControlState must not call setCursorVisible in code (found in: " + trimmed + ")");
        }
    }

    @Test
    void gameManagerSourceManagesCursor() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        assertTrue(Files.exists(source), "GameManager.java must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("setCursorVisible"),
                "GameManager must call setCursorVisible for cursor management");
    }

    @Test
    void startGameAttachesGameplayStates() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        assertTrue(Files.exists(source), "GameManager.java must exist");
        String content = Files.readString(source);

        // Verify startGame() attaches all gameplay states
        assertTrue(content.contains("new MapState()"), "startGame must attach MapState");
        assertTrue(content.contains("new PlayerInputState()"), "startGame must attach PlayerInputState");
        assertTrue(content.contains("new PlayerControlState()"), "startGame must attach PlayerControlState");
        assertTrue(content.contains("new InventoryState()"), "startGame must attach InventoryState");
        assertTrue(content.contains("new WeaponState()"), "startGame must attach WeaponState");
        assertTrue(content.contains("new EnemyState()"), "startGame must attach EnemyState");
        assertTrue(content.contains("new PlayerHealthState()"), "startGame must attach PlayerHealthState");
        assertTrue(content.contains("new HudState()"), "startGame must attach HudState");
        assertTrue(content.contains("new DebugState()"), "startGame must attach DebugState");
        assertTrue(content.contains("new BulletAppState()"), "startGame must attach BulletAppState");
    }
}
