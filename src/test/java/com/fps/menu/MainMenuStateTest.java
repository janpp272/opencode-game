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
 * Structural/reflective tests for {@link MainMenuState} (KL-005: headless CI compatible).
 *
 * <p>Verifies class existence, hierarchy, method signatures, constants,
 * button accessor methods, and source-level integration patterns.
 */
class MainMenuStateTest {

    // ------------------------------------------------------------------ //
    //  AC-01: Class exists in com.fps.menu, extends BaseAppState
    // ------------------------------------------------------------------ //

    @Test
    void mainMenuStateExistsInCorrectPackage() {
        assertEquals("com.fps.menu", MainMenuState.class.getPackageName(),
                "MainMenuState must be in com.fps.menu package");
    }

    @Test
    void mainMenuStateExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(MainMenuState.class),
                "MainMenuState must extend BaseAppState");
    }

    @Test
    void mainMenuStateIsPublicClass() {
        assertTrue(Modifier.isPublic(MainMenuState.class.getModifiers()),
                "MainMenuState must be a public class");
    }

    @Test
    void mainMenuStateIsNotAbstract() {
        assertFalse(Modifier.isAbstract(MainMenuState.class.getModifiers()),
                "MainMenuState must not be abstract");
    }

    @Test
    void mainMenuStateCanBeInstantiated() {
        MainMenuState state = new MainMenuState();
        assertNotNull(state, "MainMenuState instance should be created successfully");
    }

    // ------------------------------------------------------------------ //
    //  AC-02: Three MenuButton accessors (Start, Settings, Quit)
    // ------------------------------------------------------------------ //

    @Test
    void hasGetStartButtonMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getMethod("getStartButton");
        assertNotNull(method, "MainMenuState must have getStartButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getStartButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getStartButton must return MenuButton");
    }

    @Test
    void hasGetSettingsButtonMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getMethod("getSettingsButton");
        assertNotNull(method, "MainMenuState must have getSettingsButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getSettingsButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getSettingsButton must return MenuButton");
    }

    @Test
    void hasGetQuitButtonMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getMethod("getQuitButton");
        assertNotNull(method, "MainMenuState must have getQuitButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getQuitButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getQuitButton must return MenuButton");
    }

    // ------------------------------------------------------------------ //
    //  AC-03: Title BitmapText accessor
    // ------------------------------------------------------------------ //

    @Test
    void hasGetTitleTextMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getMethod("getTitleText");
        assertNotNull(method, "MainMenuState must have getTitleText()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getTitleText must be public");
        assertEquals(BitmapText.class, method.getReturnType(),
                "getTitleText must return BitmapText");
    }

    // ------------------------------------------------------------------ //
    //  Constants
    // ------------------------------------------------------------------ //

    @Test
    void hasTitleTextConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = MainMenuState.class.getDeclaredField("TITLE_TEXT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "TITLE_TEXT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "TITLE_TEXT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "TITLE_TEXT must be final");
        assertEquals("FPS Game", field.get(null), "TITLE_TEXT must be 'FPS Game'");
    }

    @Test
    void hasButtonStartConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = MainMenuState.class.getDeclaredField("BUTTON_START");
        assertTrue(Modifier.isPublic(field.getModifiers()), "BUTTON_START must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "BUTTON_START must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "BUTTON_START must be final");
        assertEquals("Start", field.get(null), "BUTTON_START must be 'Start'");
    }

    @Test
    void hasButtonSettingsConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = MainMenuState.class.getDeclaredField("BUTTON_SETTINGS");
        assertTrue(Modifier.isPublic(field.getModifiers()), "BUTTON_SETTINGS must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "BUTTON_SETTINGS must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "BUTTON_SETTINGS must be final");
        assertEquals("Settings", field.get(null), "BUTTON_SETTINGS must be 'Settings'");
    }

    @Test
    void hasButtonQuitConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = MainMenuState.class.getDeclaredField("BUTTON_QUIT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "BUTTON_QUIT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "BUTTON_QUIT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "BUTTON_QUIT must be final");
        assertEquals("Quit", field.get(null), "BUTTON_QUIT must be 'Quit'");
    }

    @Test
    void hasButtonDimensionConstants() throws NoSuchFieldException {
        Field width = MainMenuState.class.getDeclaredField("BUTTON_WIDTH");
        assertTrue(Modifier.isPublic(width.getModifiers()), "BUTTON_WIDTH must be public");
        assertTrue(Modifier.isStatic(width.getModifiers()), "BUTTON_WIDTH must be static");
        assertTrue(Modifier.isFinal(width.getModifiers()), "BUTTON_WIDTH must be final");
        assertEquals(float.class, width.getType(), "BUTTON_WIDTH must be float");

        Field height = MainMenuState.class.getDeclaredField("BUTTON_HEIGHT");
        assertTrue(Modifier.isPublic(height.getModifiers()), "BUTTON_HEIGHT must be public");
        assertTrue(Modifier.isStatic(height.getModifiers()), "BUTTON_HEIGHT must be static");
        assertTrue(Modifier.isFinal(height.getModifiers()), "BUTTON_HEIGHT must be final");
        assertEquals(float.class, height.getType(), "BUTTON_HEIGHT must be float");
    }

    @Test
    void hasMappingMenuClickConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = MainMenuState.class.getDeclaredField("MAPPING_MENU_CLICK");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_MENU_CLICK must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_MENU_CLICK must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_MENU_CLICK must be final");
        assertEquals(String.class, field.getType(), "MAPPING_MENU_CLICK must be String");
        assertNotNull(field.get(null), "MAPPING_MENU_CLICK must not be null");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods exist
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "MainMenuState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "MainMenuState must override cleanup(Application)");
    }

    @Test
    void declaresOnEnableMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getDeclaredMethod("onEnable");
        assertNotNull(method, "MainMenuState must override onEnable()");
    }

    @Test
    void declaresOnDisableMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getDeclaredMethod("onDisable");
        assertNotNull(method, "MainMenuState must override onDisable()");
    }

    @Test
    void declaresUpdateMethod() throws NoSuchMethodException {
        Method method = MainMenuState.class.getDeclaredMethod("update", float.class);
        assertNotNull(method, "MainMenuState must override update(float)");
    }

    // ------------------------------------------------------------------ //
    //  Source-level integration tests
    // ------------------------------------------------------------------ //

    @Test
    void mainMenuStateUsesMenuButton() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        assertTrue(Files.exists(source), "MainMenuState.java must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("new MenuButton("),
                "MainMenuState must create MenuButton instances");
    }

    @Test
    void mainMenuStateCreatesThreeButtons() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);

        // Count MenuButton constructor invocations
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf("new MenuButton(", idx)) >= 0) {
            count++;
            idx++;
        }
        assertEquals(3, count, "MainMenuState must create exactly 3 MenuButton instances");
    }

    @Test
    void mainMenuStateCallsStartGame() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("startGame()"),
                "MainMenuState must call GameManager.startGame() on Start click");
    }

    @Test
    void mainMenuStateCallsAppStop() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("app.stop()"),
                "MainMenuState must call app.stop() on Quit click");
    }

    @Test
    void mainMenuStateRegistersMouseListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("MouseButtonTrigger"),
                "MainMenuState must use MouseButtonTrigger for click detection");
        assertTrue(content.contains("addListener"),
                "MainMenuState must register a listener for mouse clicks");
    }

    @Test
    void mainMenuStateRemovesListenerInCleanup() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("removeListener"),
                "MainMenuState must remove listener in cleanup");
    }

    @Test
    void mainMenuStateUpdatesHover() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("updateHover"),
                "MainMenuState must call updateHover on buttons in update()");
    }

    @Test
    void mainMenuStateUsesGuiNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("guiNode"),
                "MainMenuState must use guiNode for UI attachment");
    }

    @Test
    void mainMenuStateCreatesBitmapTextForTitle() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new BitmapText("),
                "MainMenuState must create a BitmapText for the title");
    }

    // ------------------------------------------------------------------ //
    //  AC-07: MainMenuState is registered in Main.java after GameManager
    // ------------------------------------------------------------------ //

    @Test
    void mainRegistersMainMenuStateAfterGameManager() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java must exist");
        String content = Files.readString(mainSource);

        int gameManagerPos = content.indexOf("stateManager.attach(new GameManager())");
        int mainMenuPos = content.indexOf("stateManager.attach(new MainMenuState())");

        assertTrue(gameManagerPos > 0, "GameManager must be registered in Main.java");
        assertTrue(mainMenuPos > 0, "MainMenuState must be registered in Main.java");
        assertTrue(mainMenuPos > gameManagerPos,
                "MainMenuState must be registered after GameManager");
    }

    // ------------------------------------------------------------------ //
    //  AC-08: Game boots into MAIN_MENU — no gameplay at startup
    // ------------------------------------------------------------------ //

    @Test
    void mainDoesNotAttachGameplayStatesAtStartup() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);

        assertFalse(content.contains("new MapState()"),
                "Main.java must NOT attach MapState at startup");
        assertFalse(content.contains("new PlayerInputState()"),
                "Main.java must NOT attach PlayerInputState at startup");
        assertFalse(content.contains("new PlayerControlState()"),
                "Main.java must NOT attach PlayerControlState at startup");
        assertFalse(content.contains("new HudState()"),
                "Main.java must NOT attach HudState at startup");
        assertFalse(content.contains("new BulletAppState()"),
                "Main.java must NOT attach BulletAppState at startup");
    }

    // ------------------------------------------------------------------ //
    //  KL-026: No forbidden class names in source (absence tests)
    // ------------------------------------------------------------------ //

    @Test
    void mainMenuStateDoesNotReferenceRawInputListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        String content = Files.readString(source);
        assertFalse(content.contains("RawInputListener"),
                "MainMenuState must not reference RawInputListener (KL-026)");
    }
}
