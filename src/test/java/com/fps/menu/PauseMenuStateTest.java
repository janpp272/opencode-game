package com.fps.menu;

import com.jme3.app.state.BaseAppState;
import com.jme3.font.BitmapText;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural/reflective tests for {@link PauseMenuState} (KL-005: headless CI compatible).
 *
 * <p>Verifies class existence, hierarchy, method signatures, constants,
 * button accessor methods, ESC key mapping registration, and source-level
 * integration patterns.
 */
class PauseMenuStateTest {

    // ------------------------------------------------------------------ //
    //  AC-01: Class exists in com.fps.menu, extends BaseAppState
    // ------------------------------------------------------------------ //

    @Test
    void pauseMenuStateExistsInCorrectPackage() {
        assertEquals("com.fps.menu", PauseMenuState.class.getPackageName(),
                "PauseMenuState must be in com.fps.menu package");
    }

    @Test
    void pauseMenuStateExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(PauseMenuState.class),
                "PauseMenuState must extend BaseAppState");
    }

    @Test
    void pauseMenuStateIsPublicClass() {
        assertTrue(Modifier.isPublic(PauseMenuState.class.getModifiers()),
                "PauseMenuState must be a public class");
    }

    @Test
    void pauseMenuStateIsNotAbstract() {
        assertFalse(Modifier.isAbstract(PauseMenuState.class.getModifiers()),
                "PauseMenuState must not be abstract");
    }

    @Test
    void pauseMenuStateCanBeInstantiated() {
        PauseMenuState state = new PauseMenuState();
        assertNotNull(state, "PauseMenuState instance should be created successfully");
    }

    // ------------------------------------------------------------------ //
    //  AC-02: ESC key mapping constant
    // ------------------------------------------------------------------ //

    @Test
    void hasMappingPauseEscConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PauseMenuState.class.getDeclaredField("MAPPING_PAUSE_ESC");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_PAUSE_ESC must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_PAUSE_ESC must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_PAUSE_ESC must be final");
        assertEquals(String.class, field.getType(), "MAPPING_PAUSE_ESC must be String");
        assertNotNull(field.get(null), "MAPPING_PAUSE_ESC must not be null");
    }

    @Test
    void hasMappingPauseClickConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PauseMenuState.class.getDeclaredField("MAPPING_PAUSE_CLICK");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_PAUSE_CLICK must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_PAUSE_CLICK must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_PAUSE_CLICK must be final");
        assertEquals(String.class, field.getType(), "MAPPING_PAUSE_CLICK must be String");
        assertNotNull(field.get(null), "MAPPING_PAUSE_CLICK must not be null");
    }

    // ------------------------------------------------------------------ //
    //  AC-05: Three MenuButton accessors (Resume, Quit to Menu, Quit to Desktop)
    // ------------------------------------------------------------------ //

    @Test
    void hasGetResumeButtonMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getMethod("getResumeButton");
        assertNotNull(method, "PauseMenuState must have getResumeButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getResumeButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getResumeButton must return MenuButton");
    }

    @Test
    void hasGetQuitMenuButtonMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getMethod("getQuitMenuButton");
        assertNotNull(method, "PauseMenuState must have getQuitMenuButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getQuitMenuButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getQuitMenuButton must return MenuButton");
    }

    @Test
    void hasGetQuitDesktopButtonMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getMethod("getQuitDesktopButton");
        assertNotNull(method, "PauseMenuState must have getQuitDesktopButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getQuitDesktopButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getQuitDesktopButton must return MenuButton");
    }

    // ------------------------------------------------------------------ //
    //  Title BitmapText accessor
    // ------------------------------------------------------------------ //

    @Test
    void hasGetTitleTextMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getMethod("getTitleText");
        assertNotNull(method, "PauseMenuState must have getTitleText()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getTitleText must be public");
        assertEquals(BitmapText.class, method.getReturnType(),
                "getTitleText must return BitmapText");
    }

    // ------------------------------------------------------------------ //
    //  UI visibility accessor
    // ------------------------------------------------------------------ //

    @Test
    void hasIsUiAttachedMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getMethod("isUiAttached");
        assertNotNull(method, "PauseMenuState must have isUiAttached()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "isUiAttached must be public");
        assertEquals(boolean.class, method.getReturnType(),
                "isUiAttached must return boolean");
    }

    // ------------------------------------------------------------------ //
    //  Constants
    // ------------------------------------------------------------------ //

    @Test
    void hasTitleTextConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PauseMenuState.class.getDeclaredField("TITLE_TEXT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "TITLE_TEXT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "TITLE_TEXT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "TITLE_TEXT must be final");
        assertEquals("Paused", field.get(null), "TITLE_TEXT must be 'Paused'");
    }

    @Test
    void hasButtonResumeConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PauseMenuState.class.getDeclaredField("BUTTON_RESUME");
        assertTrue(Modifier.isPublic(field.getModifiers()), "BUTTON_RESUME must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "BUTTON_RESUME must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "BUTTON_RESUME must be final");
        assertEquals("Resume", field.get(null), "BUTTON_RESUME must be 'Resume'");
    }

    @Test
    void hasButtonQuitMenuConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PauseMenuState.class.getDeclaredField("BUTTON_QUIT_MENU");
        assertTrue(Modifier.isPublic(field.getModifiers()), "BUTTON_QUIT_MENU must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "BUTTON_QUIT_MENU must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "BUTTON_QUIT_MENU must be final");
        assertEquals("Quit to Main Menu", field.get(null),
                "BUTTON_QUIT_MENU must be 'Quit to Main Menu'");
    }

    @Test
    void hasButtonQuitDesktopConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = PauseMenuState.class.getDeclaredField("BUTTON_QUIT_DESKTOP");
        assertTrue(Modifier.isPublic(field.getModifiers()), "BUTTON_QUIT_DESKTOP must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "BUTTON_QUIT_DESKTOP must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "BUTTON_QUIT_DESKTOP must be final");
        assertEquals("Quit to Desktop", field.get(null),
                "BUTTON_QUIT_DESKTOP must be 'Quit to Desktop'");
    }

    @Test
    void hasButtonDimensionConstants() throws NoSuchFieldException {
        Field width = PauseMenuState.class.getDeclaredField("BUTTON_WIDTH");
        assertTrue(Modifier.isPublic(width.getModifiers()), "BUTTON_WIDTH must be public");
        assertTrue(Modifier.isStatic(width.getModifiers()), "BUTTON_WIDTH must be static");
        assertTrue(Modifier.isFinal(width.getModifiers()), "BUTTON_WIDTH must be final");
        assertEquals(float.class, width.getType(), "BUTTON_WIDTH must be float");

        Field height = PauseMenuState.class.getDeclaredField("BUTTON_HEIGHT");
        assertTrue(Modifier.isPublic(height.getModifiers()), "BUTTON_HEIGHT must be public");
        assertTrue(Modifier.isStatic(height.getModifiers()), "BUTTON_HEIGHT must be static");
        assertTrue(Modifier.isFinal(height.getModifiers()), "BUTTON_HEIGHT must be final");
        assertEquals(float.class, height.getType(), "BUTTON_HEIGHT must be float");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods exist
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "PauseMenuState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "PauseMenuState must override cleanup(Application)");
    }

    @Test
    void declaresOnEnableMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getDeclaredMethod("onEnable");
        assertNotNull(method, "PauseMenuState must override onEnable()");
    }

    @Test
    void declaresOnDisableMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getDeclaredMethod("onDisable");
        assertNotNull(method, "PauseMenuState must override onDisable()");
    }

    @Test
    void declaresUpdateMethod() throws NoSuchMethodException {
        Method method = PauseMenuState.class.getDeclaredMethod("update", float.class);
        assertNotNull(method, "PauseMenuState must override update(float)");
    }

    // ------------------------------------------------------------------ //
    //  Source-level integration tests — ESC key mapping
    // ------------------------------------------------------------------ //

    @Test
    void pauseMenuStateRegistersEscKeyMapping() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        assertTrue(Files.exists(source), "PauseMenuState.java must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("KeyTrigger"),
                "PauseMenuState must use KeyTrigger for ESC key mapping");
        assertTrue(content.contains("KEY_ESCAPE"),
                "PauseMenuState must map KEY_ESCAPE");
    }

    @Test
    void pauseMenuStateRegistersEscListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("addMapping"),
                "PauseMenuState must register input mapping");
        assertTrue(content.contains("addListener"),
                "PauseMenuState must register listener for ESC key");
    }

    // ------------------------------------------------------------------ //
    //  Source-level integration tests — buttons and actions
    // ------------------------------------------------------------------ //

    @Test
    void pauseMenuStateUsesMenuButton() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new MenuButton("),
                "PauseMenuState must create MenuButton instances");
    }

    @Test
    void pauseMenuStateCreatesThreeButtons() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);

        // Count MenuButton constructor invocations
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf("new MenuButton(", idx)) >= 0) {
            count++;
            idx++;
        }
        assertEquals(3, count, "PauseMenuState must create exactly 3 MenuButton instances");
    }

    @Test
    void pauseMenuStateCallsRequestStatePaused() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("requestState(GameState.PAUSED)"),
                "PauseMenuState must call requestState(PAUSED) for ESC during PLAYING");
    }

    @Test
    void pauseMenuStateCallsRequestStatePlaying() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("requestState(GameState.PLAYING)"),
                "PauseMenuState must call requestState(PLAYING) for resume");
    }

    @Test
    void pauseMenuStateCallsReturnToMainMenu() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("returnToMainMenu()"),
                "PauseMenuState must call returnToMainMenu() for Quit to Menu");
    }

    @Test
    void pauseMenuStateCallsAppStop() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("app.stop()"),
                "PauseMenuState must call app.stop() for Quit to Desktop");
    }

    @Test
    void pauseMenuStateRegistersMouseListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("MouseButtonTrigger"),
                "PauseMenuState must use MouseButtonTrigger for click detection");
    }

    @Test
    void pauseMenuStateRemovesListenersInCleanup() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("removeListener"),
                "PauseMenuState must remove listeners in cleanup");
        assertTrue(content.contains("deleteMapping"),
                "PauseMenuState must delete mappings in cleanup");
    }

    @Test
    void pauseMenuStateUpdatesHover() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("updateHover"),
                "PauseMenuState must call updateHover on buttons in update()");
    }

    @Test
    void pauseMenuStateUsesGuiNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("guiNode"),
                "PauseMenuState must use guiNode for UI attachment");
    }

    @Test
    void pauseMenuStateCreatesBitmapTextForTitle() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new BitmapText("),
                "PauseMenuState must create a BitmapText for the title");
    }

    // ------------------------------------------------------------------ //
    //  AC-09: PauseMenuState is registered in Main.java after GameManager
    // ------------------------------------------------------------------ //

    @Test
    void mainRegistersPauseMenuStateAfterGameManager() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java must exist");
        String content = Files.readString(mainSource);

        int gameManagerPos = content.indexOf("stateManager.attach(new GameManager())");
        int pauseMenuPos = content.indexOf("stateManager.attach(new PauseMenuState())");

        assertTrue(gameManagerPos > 0, "GameManager must be registered in Main.java");
        assertTrue(pauseMenuPos > 0, "PauseMenuState must be registered in Main.java");
        assertTrue(pauseMenuPos > gameManagerPos,
                "PauseMenuState must be registered after GameManager");
    }

    // ------------------------------------------------------------------ //
    //  ESC state checking — source verifies PLAYING and PAUSED conditions
    // ------------------------------------------------------------------ //

    @Test
    void pauseMenuStateChecksGameStateBeforeTransition() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("GameState.PLAYING"),
                "PauseMenuState must check for PLAYING state");
        assertTrue(content.contains("GameState.PAUSED"),
                "PauseMenuState must check for PAUSED state");
        assertTrue(content.contains("getCurrentState()"),
                "PauseMenuState must get current state from GameManager");
    }

    // ------------------------------------------------------------------ //
    //  KL-026: No forbidden class names in source (absence tests)
    // ------------------------------------------------------------------ //

    @Test
    void pauseMenuStateDoesNotReferenceRawInputListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/PauseMenuState.java");
        String content = Files.readString(source);
        assertFalse(content.contains("RawInputListener"),
                "PauseMenuState must not reference RawInputListener (KL-026)");
    }
}
