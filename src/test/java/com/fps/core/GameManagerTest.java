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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural/reflective tests for {@link GameManager} (KL-005: headless CI compatible).
 *
 * <p>Verifies class hierarchy, method signatures, field types, gameplay state list,
 * reset mechanism, and source-level integration with Main.java and PlayerControlState.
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

    @Test
    void hasGetAttachedGameplayStatesMethod() throws NoSuchMethodException {
        Method method = GameManager.class.getMethod("getAttachedGameplayStates");
        assertNotNull(method, "GameManager must have getAttachedGameplayStates()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getAttachedGameplayStates must be public");
        assertEquals(List.class, method.getReturnType(),
                "getAttachedGameplayStates must return List");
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
    //  GAMEPLAY_STATES dependency order (AC-03)
    // ------------------------------------------------------------------ //

    @Test
    void gameplayStatesHasCorrectDependencyOrder() {
        List<Class<? extends AppState>> states = GameManager.GAMEPLAY_STATES;

        // MapState must be first (all other states depend on map geometry)
        assertEquals("MapState", states.get(0).getSimpleName(),
                "MapState must be first in GAMEPLAY_STATES");

        // DebugState must be last (depends on all other states)
        assertEquals("DebugState", states.get(states.size() - 1).getSimpleName(),
                "DebugState must be last in GAMEPLAY_STATES");

        // Verify full dependency order
        List<String> expectedOrder = List.of(
                "MapState", "PlayerInputState", "PlayerControlState",
                "InventoryState", "WeaponState", "EnemyState",
                "PlayerHealthState", "HudState", "DebugState"
        );
        List<String> actualOrder = states.stream()
                .map(Class::getSimpleName)
                .toList();
        assertEquals(expectedOrder, actualOrder,
                "GAMEPLAY_STATES must match the exact dependency order");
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
    //  attachedGameplayStates tracking (AC-08)
    // ------------------------------------------------------------------ //

    @Test
    void attachedGameplayStatesFieldExists() throws NoSuchFieldException {
        Field field = GameManager.class.getDeclaredField("attachedGameplayStates");
        assertTrue(Modifier.isFinal(field.getModifiers()),
                "attachedGameplayStates must be final (the list is reused)");
        assertTrue(Modifier.isPrivate(field.getModifiers()),
                "attachedGameplayStates must be private");
    }

    @Test
    void attachedGameplayStatesEmptyInitially() {
        GameManager manager = new GameManager();
        List<AppState> attached = manager.getAttachedGameplayStates();
        assertNotNull(attached, "getAttachedGameplayStates() must not return null");
        assertTrue(attached.isEmpty(),
                "attachedGameplayStates must be empty before startGame() is called");
    }

    @Test
    void getAttachedGameplayStatesReturnsUnmodifiableList() {
        GameManager manager = new GameManager();
        List<AppState> attached = manager.getAttachedGameplayStates();
        assertThrows(UnsupportedOperationException.class, () -> attached.add(null),
                "getAttachedGameplayStates must return an unmodifiable list");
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

    // ------------------------------------------------------------------ //
    //  Source-level reset mechanism tests (TICKET-015-05)
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasAttachGameplayStatesMethod() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);
        assertTrue(content.contains("attachGameplayStates()"),
                "GameManager must have attachGameplayStates() method");
    }

    @Test
    void sourceHasDetachGameplayStatesMethod() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);
        assertTrue(content.contains("detachGameplayStates()"),
                "GameManager must have detachGameplayStates() method");
    }

    @Test
    void startGameCallsAttachGameplayStates() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);

        // Find the startGame method and verify it calls attachGameplayStates
        int startGamePos = content.indexOf("public void startGame()");
        assertTrue(startGamePos > 0, "startGame method must exist");
        String afterStartGame = content.substring(startGamePos);
        // Find the next method boundary (any public/private/protected method)
        int nextMethodPos = afterStartGame.indexOf("\n    public ", 1);
        if (nextMethodPos < 0) {
            nextMethodPos = afterStartGame.length();
        }
        String startGameBody = afterStartGame.substring(0, nextMethodPos);
        assertTrue(startGameBody.contains("attachGameplayStates()"),
                "startGame must call attachGameplayStates()");
    }

    @Test
    void returnToMainMenuCallsDetachGameplayStates() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);

        int returnPos = content.indexOf("public void returnToMainMenu()");
        assertTrue(returnPos > 0, "returnToMainMenu method must exist");
        String afterReturn = content.substring(returnPos);
        int nextMethodPos = afterReturn.indexOf("\n    public ", 1);
        if (nextMethodPos < 0) {
            nextMethodPos = afterReturn.length();
        }
        String returnBody = afterReturn.substring(0, nextMethodPos);
        assertTrue(returnBody.contains("detachGameplayStates()"),
                "returnToMainMenu must call detachGameplayStates()");
    }

    @Test
    void bulletAppStatePersistsAcrossReset() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);

        // returnToMainMenu must NOT detach BulletAppState
        int returnPos = content.indexOf("public void returnToMainMenu()");
        assertTrue(returnPos > 0, "returnToMainMenu method must exist");
        String afterReturn = content.substring(returnPos);
        int nextMethodPos = afterReturn.indexOf("\n    public ", 1);
        if (nextMethodPos < 0) {
            nextMethodPos = afterReturn.length();
        }
        String returnBody = afterReturn.substring(0, nextMethodPos);

        // Filter to code lines only (KL-026)
        String[] lines = returnBody.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("//") || trimmed.startsWith("*")
                    || trimmed.startsWith("/*")) {
                continue;
            }
            assertFalse(trimmed.contains("BulletAppState"),
                    "returnToMainMenu code must NOT reference the physics engine "
                    + "— it persists across resets (found: " + trimmed + ")");
        }
    }

    @Test
    void startGameOnlyAttachesBulletAppStateIfNotPresent() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);

        // startGame must check if BulletAppState is already attached
        int startGamePos = content.indexOf("public void startGame()");
        String afterStartGame = content.substring(startGamePos);
        int nextMethodPos = afterStartGame.indexOf("\n    public ", 1);
        if (nextMethodPos < 0) {
            nextMethodPos = afterStartGame.length();
        }
        String startGameBody = afterStartGame.substring(0, nextMethodPos);

        assertTrue(startGameBody.contains("getState(BulletAppState.class)"),
                "startGame must check if BulletAppState is already attached");
        assertTrue(startGameBody.contains("== null"),
                "startGame must only attach BulletAppState if not already present");
    }

    @Test
    void detachGameplayStatesUsesReverseOrder() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);

        // Find detachGameplayStates method body
        int detachPos = content.indexOf("private void detachGameplayStates()");
        assertTrue(detachPos > 0, "detachGameplayStates method must exist");
        String afterDetach = content.substring(detachPos);
        int nextMethodPos = afterDetach.indexOf("\n    /**", 1);
        if (nextMethodPos < 0) {
            nextMethodPos = afterDetach.length();
        }
        String detachBody = afterDetach.substring(0, nextMethodPos);

        // Must iterate in reverse (size() - 1 down to 0)
        assertTrue(detachBody.contains("size() - 1") || detachBody.contains("size()-1"),
                "detachGameplayStates must iterate in reverse order "
                + "(start from size() - 1)");
        assertTrue(detachBody.contains("i >= 0") || detachBody.contains("i>=0"),
                "detachGameplayStates must iterate down to index 0");
        assertTrue(detachBody.contains("i--"),
                "detachGameplayStates must decrement the loop counter");
    }

    @Test
    void attachGameplayStatesCreatesAllNineStates() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);

        // Find attachGameplayStates method body
        int attachPos = content.indexOf("private void attachGameplayStates()");
        assertTrue(attachPos > 0, "attachGameplayStates method must exist");
        String afterAttach = content.substring(attachPos);
        int nextMethodPos = afterAttach.indexOf("\n    /**", 1);
        if (nextMethodPos < 0) {
            nextMethodPos = afterAttach.length();
        }
        String attachBody = afterAttach.substring(0, nextMethodPos);

        // All 9 gameplay states must appear in the attach method
        assertTrue(attachBody.contains("new MapState()"),
                "attachGameplayStates must create fresh MapState");
        assertTrue(attachBody.contains("new PlayerInputState()"),
                "attachGameplayStates must create fresh PlayerInputState");
        assertTrue(attachBody.contains("new PlayerControlState()"),
                "attachGameplayStates must create fresh PlayerControlState");
        assertTrue(attachBody.contains("new InventoryState()"),
                "attachGameplayStates must create fresh InventoryState");
        assertTrue(attachBody.contains("new WeaponState()"),
                "attachGameplayStates must create fresh WeaponState");
        assertTrue(attachBody.contains("new EnemyState()"),
                "attachGameplayStates must create fresh EnemyState");
        assertTrue(attachBody.contains("new PlayerHealthState()"),
                "attachGameplayStates must create fresh PlayerHealthState");
        assertTrue(attachBody.contains("new HudState()"),
                "attachGameplayStates must create fresh HudState");
        assertTrue(attachBody.contains("new DebugState()"),
                "attachGameplayStates must create fresh DebugState");
    }

    @Test
    void attachGameplayStatesUsesCorrectDependencyOrder() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);

        // Find attachGameplayStates method body
        int attachPos = content.indexOf("private void attachGameplayStates()");
        String afterAttach = content.substring(attachPos);
        int nextMethodPos = afterAttach.indexOf("\n    /**", 1);
        if (nextMethodPos < 0) {
            nextMethodPos = afterAttach.length();
        }
        String attachBody = afterAttach.substring(0, nextMethodPos);

        // Verify ordering: MapState must come first, then PlayerInputState, etc.
        int mapPos = attachBody.indexOf("new MapState()");
        int inputPos = attachBody.indexOf("new PlayerInputState()");
        int controlPos = attachBody.indexOf("new PlayerControlState()");
        int inventoryPos = attachBody.indexOf("new InventoryState()");
        int weaponPos = attachBody.indexOf("new WeaponState()");
        int enemyPos = attachBody.indexOf("new EnemyState()");
        int healthPos = attachBody.indexOf("new PlayerHealthState()");
        int hudPos = attachBody.indexOf("new HudState()");
        int debugPos = attachBody.indexOf("new DebugState()");

        assertTrue(mapPos > 0, "MapState must appear in attachGameplayStates");
        assertTrue(mapPos < inputPos, "MapState must come before PlayerInputState");
        assertTrue(inputPos < controlPos, "PlayerInputState must come before PlayerControlState");
        assertTrue(controlPos < inventoryPos, "PlayerControlState must come before InventoryState");
        assertTrue(inventoryPos < weaponPos, "InventoryState must come before WeaponState");
        assertTrue(weaponPos < enemyPos, "WeaponState must come before EnemyState");
        assertTrue(enemyPos < healthPos, "EnemyState must come before PlayerHealthState");
        assertTrue(healthPos < hudPos, "PlayerHealthState must come before HudState");
        assertTrue(hudPos < debugPos, "HudState must come before DebugState");
    }

    @Test
    void applyGameplayStatesUsesTrackedInstances() throws IOException {
        Path source = Path.of("src/main/java/com/fps/core/GameManager.java");
        String content = Files.readString(source);

        // Find applyGameplayStates method body
        int applyPos = content.indexOf("private void applyGameplayStates(");
        assertTrue(applyPos > 0, "applyGameplayStates method must exist");
        String afterApply = content.substring(applyPos);
        int nextMethodPos = afterApply.indexOf("\n}", 1);
        if (nextMethodPos < 0) {
            nextMethodPos = afterApply.length();
        }
        String applyBody = afterApply.substring(0, nextMethodPos);

        // Must use attachedGameplayStates, not GAMEPLAY_STATES class lookup
        assertTrue(applyBody.contains("attachedGameplayStates"),
                "applyGameplayStates must iterate over attachedGameplayStates "
                + "(tracked instances), not GAMEPLAY_STATES (class list)");
    }
}
