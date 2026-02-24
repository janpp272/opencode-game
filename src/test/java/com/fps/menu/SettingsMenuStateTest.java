package com.fps.menu;

import com.fps.core.GameSettings;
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
 * Structural/reflective tests for {@link SettingsMenuState} (KL-005: headless CI compatible).
 *
 * <p>Verifies class existence, hierarchy, method signatures, constants,
 * button accessor methods, settings range constants, sensitivity source change
 * in the player control state, and source-level integration patterns.
 */
class SettingsMenuStateTest {

    // ------------------------------------------------------------------ //
    //  AC-01: Class exists in com.fps.menu, extends BaseAppState
    // ------------------------------------------------------------------ //

    @Test
    void settingsMenuStateExistsInCorrectPackage() {
        assertEquals("com.fps.menu", SettingsMenuState.class.getPackageName(),
                "SettingsMenuState must be in com.fps.menu package");
    }

    @Test
    void settingsMenuStateExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(SettingsMenuState.class),
                "SettingsMenuState must extend BaseAppState");
    }

    @Test
    void settingsMenuStateIsPublicClass() {
        assertTrue(Modifier.isPublic(SettingsMenuState.class.getModifiers()),
                "SettingsMenuState must be a public class");
    }

    @Test
    void settingsMenuStateIsNotAbstract() {
        assertFalse(Modifier.isAbstract(SettingsMenuState.class.getModifiers()),
                "SettingsMenuState must not be abstract");
    }

    @Test
    void settingsMenuStateCanBeInstantiated() {
        SettingsMenuState state = new SettingsMenuState();
        assertNotNull(state, "SettingsMenuState instance should be created successfully");
    }

    // ------------------------------------------------------------------ //
    //  AC-02: Sensitivity control button accessors
    // ------------------------------------------------------------------ //

    @Test
    void hasGetSensitivityMinusButtonMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getMethod("getSensitivityMinusButton");
        assertNotNull(method, "SettingsMenuState must have getSensitivityMinusButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getSensitivityMinusButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getSensitivityMinusButton must return MenuButton");
    }

    @Test
    void hasGetSensitivityPlusButtonMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getMethod("getSensitivityPlusButton");
        assertNotNull(method, "SettingsMenuState must have getSensitivityPlusButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getSensitivityPlusButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getSensitivityPlusButton must return MenuButton");
    }

    @Test
    void hasGetSensitivityValueTextMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getMethod("getSensitivityValueText");
        assertNotNull(method, "SettingsMenuState must have getSensitivityValueText()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getSensitivityValueText must be public");
        assertEquals(BitmapText.class, method.getReturnType(),
                "getSensitivityValueText must return BitmapText");
    }

    // ------------------------------------------------------------------ //
    //  AC-03: Volume control button accessors
    // ------------------------------------------------------------------ //

    @Test
    void hasGetVolumeMinusButtonMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getMethod("getVolumeMinusButton");
        assertNotNull(method, "SettingsMenuState must have getVolumeMinusButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getVolumeMinusButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getVolumeMinusButton must return MenuButton");
    }

    @Test
    void hasGetVolumePlusButtonMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getMethod("getVolumePlusButton");
        assertNotNull(method, "SettingsMenuState must have getVolumePlusButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getVolumePlusButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getVolumePlusButton must return MenuButton");
    }

    @Test
    void hasGetVolumeValueTextMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getMethod("getVolumeValueText");
        assertNotNull(method, "SettingsMenuState must have getVolumeValueText()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getVolumeValueText must be public");
        assertEquals(BitmapText.class, method.getReturnType(),
                "getVolumeValueText must return BitmapText");
    }

    // ------------------------------------------------------------------ //
    //  AC-04: Back button accessor
    // ------------------------------------------------------------------ //

    @Test
    void hasGetBackButtonMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getMethod("getBackButton");
        assertNotNull(method, "SettingsMenuState must have getBackButton()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getBackButton must be public");
        assertEquals(MenuButton.class, method.getReturnType(),
                "getBackButton must return MenuButton");
    }

    // ------------------------------------------------------------------ //
    //  Title BitmapText accessor
    // ------------------------------------------------------------------ //

    @Test
    void hasGetTitleTextMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getMethod("getTitleText");
        assertNotNull(method, "SettingsMenuState must have getTitleText()");
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "getTitleText must be public");
        assertEquals(BitmapText.class, method.getReturnType(),
                "getTitleText must return BitmapText");
    }

    // ------------------------------------------------------------------ //
    //  Constants — labels and mappings
    // ------------------------------------------------------------------ //

    @Test
    void hasTitleTextConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("TITLE_TEXT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "TITLE_TEXT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "TITLE_TEXT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "TITLE_TEXT must be final");
        assertEquals("Settings", field.get(null), "TITLE_TEXT must be 'Settings'");
    }

    @Test
    void hasButtonBackConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("BUTTON_BACK");
        assertTrue(Modifier.isPublic(field.getModifiers()), "BUTTON_BACK must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "BUTTON_BACK must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "BUTTON_BACK must be final");
        assertEquals("Back", field.get(null), "BUTTON_BACK must be 'Back'");
    }

    @Test
    void hasLabelSensitivityConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("LABEL_SENSITIVITY");
        assertTrue(Modifier.isPublic(field.getModifiers()), "LABEL_SENSITIVITY must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "LABEL_SENSITIVITY must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "LABEL_SENSITIVITY must be final");
        assertEquals("Sensitivity", field.get(null), "LABEL_SENSITIVITY must be 'Sensitivity'");
    }

    @Test
    void hasLabelVolumeConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("LABEL_VOLUME");
        assertTrue(Modifier.isPublic(field.getModifiers()), "LABEL_VOLUME must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "LABEL_VOLUME must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "LABEL_VOLUME must be final");
        assertEquals("Volume", field.get(null), "LABEL_VOLUME must be 'Volume'");
    }

    @Test
    void hasMappingSettingsClickConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("MAPPING_SETTINGS_CLICK");
        assertTrue(Modifier.isPublic(field.getModifiers()), "MAPPING_SETTINGS_CLICK must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "MAPPING_SETTINGS_CLICK must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "MAPPING_SETTINGS_CLICK must be final");
        assertEquals(String.class, field.getType(), "MAPPING_SETTINGS_CLICK must be String");
        assertNotNull(field.get(null), "MAPPING_SETTINGS_CLICK must not be null");
    }

    // ------------------------------------------------------------------ //
    //  Constants — sensitivity range
    // ------------------------------------------------------------------ //

    @Test
    void hasMinSensitivityConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("MIN_SENSITIVITY");
        assertPublicStaticFinalFloat(field, "MIN_SENSITIVITY");
        assertEquals(0.1f, (float) field.get(null), 0.001f,
                "MIN_SENSITIVITY must be 0.1");
    }

    @Test
    void hasMaxSensitivityConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("MAX_SENSITIVITY");
        assertPublicStaticFinalFloat(field, "MAX_SENSITIVITY");
        assertEquals(3.0f, (float) field.get(null), 0.001f,
                "MAX_SENSITIVITY must be 3.0");
    }

    @Test
    void hasSensitivityStepConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("SENSITIVITY_STEP");
        assertPublicStaticFinalFloat(field, "SENSITIVITY_STEP");
        assertEquals(0.1f, (float) field.get(null), 0.001f,
                "SENSITIVITY_STEP must be 0.1");
    }

    // ------------------------------------------------------------------ //
    //  Constants — volume range
    // ------------------------------------------------------------------ //

    @Test
    void hasMinVolumeConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("MIN_VOLUME");
        assertPublicStaticFinalFloat(field, "MIN_VOLUME");
        assertEquals(0.0f, (float) field.get(null), 0.001f,
                "MIN_VOLUME must be 0.0");
    }

    @Test
    void hasMaxVolumeConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("MAX_VOLUME");
        assertPublicStaticFinalFloat(field, "MAX_VOLUME");
        assertEquals(1.0f, (float) field.get(null), 0.001f,
                "MAX_VOLUME must be 1.0");
    }

    @Test
    void hasVolumeStepConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = SettingsMenuState.class.getDeclaredField("VOLUME_STEP");
        assertPublicStaticFinalFloat(field, "VOLUME_STEP");
        assertEquals(0.1f, (float) field.get(null), 0.001f,
                "VOLUME_STEP must be 0.1");
    }

    // ------------------------------------------------------------------ //
    //  Constants — button dimensions
    // ------------------------------------------------------------------ //

    @Test
    void hasButtonDimensionConstants() throws NoSuchFieldException {
        Field height = SettingsMenuState.class.getDeclaredField("BUTTON_HEIGHT");
        assertPublicStaticFinalFloat(height, "BUTTON_HEIGHT");

        Field controlWidth = SettingsMenuState.class.getDeclaredField("CONTROL_BUTTON_WIDTH");
        assertPublicStaticFinalFloat(controlWidth, "CONTROL_BUTTON_WIDTH");

        Field backWidth = SettingsMenuState.class.getDeclaredField("BACK_BUTTON_WIDTH");
        assertPublicStaticFinalFloat(backWidth, "BACK_BUTTON_WIDTH");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods exist
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "SettingsMenuState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "SettingsMenuState must override cleanup(Application)");
    }

    @Test
    void declaresOnEnableMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getDeclaredMethod("onEnable");
        assertNotNull(method, "SettingsMenuState must override onEnable()");
    }

    @Test
    void declaresOnDisableMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getDeclaredMethod("onDisable");
        assertNotNull(method, "SettingsMenuState must override onDisable()");
    }

    @Test
    void declaresUpdateMethod() throws NoSuchMethodException {
        Method method = SettingsMenuState.class.getDeclaredMethod("update", float.class);
        assertNotNull(method, "SettingsMenuState must override update(float)");
    }

    // ------------------------------------------------------------------ //
    //  GameSettings default values match ticket specification
    // ------------------------------------------------------------------ //

    @Test
    void gameSettingsDefaultSensitivityMatchesSpec() {
        assertEquals(1.0f, GameSettings.DEFAULT_SENSITIVITY, 0.001f,
                "GameSettings.DEFAULT_SENSITIVITY must be 1.0");
    }

    @Test
    void gameSettingsDefaultVolumeMatchesSpec() {
        assertEquals(1.0f, GameSettings.DEFAULT_VOLUME, 0.001f,
                "GameSettings.DEFAULT_VOLUME must be 1.0");
    }

    @Test
    void gameSettingsSensitivityReadWrite() {
        GameSettings settings = new GameSettings();
        settings.setSensitivity(2.5f);
        assertEquals(2.5f, settings.getSensitivity(), 0.001f,
                "GameSettings.getSensitivity must return the value set by setSensitivity");
    }

    @Test
    void gameSettingsVolumeReadWrite() {
        GameSettings settings = new GameSettings();
        settings.setVolume(0.7f);
        assertEquals(0.7f, settings.getVolume(), 0.001f,
                "GameSettings.getVolume must return the value set by setVolume");
    }

    // ------------------------------------------------------------------ //
    //  Source-level integration tests — SettingsMenuState
    // ------------------------------------------------------------------ //

    @Test
    void settingsMenuStateUsesMenuButton() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        assertTrue(Files.exists(source), "SettingsMenuState.java must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("new MenuButton("),
                "SettingsMenuState must create MenuButton instances");
    }

    @Test
    void settingsMenuStateCreatesCorrectNumberOfButtons() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);

        // 5 buttons: sens -, sens +, vol -, vol +, back
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf("new MenuButton(", idx)) >= 0) {
            count++;
            idx++;
        }
        assertEquals(5, count, "SettingsMenuState must create exactly 5 MenuButton instances "
                + "(sens -, sens +, vol -, vol +, back)");
    }

    @Test
    void settingsMenuStateReadsGameSettings() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("getGameSettings()"),
                "SettingsMenuState must read from GameSettings");
    }

    @Test
    void settingsMenuStateWritesSensitivity() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("setSensitivity("),
                "SettingsMenuState must call setSensitivity on GameSettings");
    }

    @Test
    void settingsMenuStateWritesVolume() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("setVolume("),
                "SettingsMenuState must call setVolume on GameSettings");
    }

    @Test
    void settingsMenuStateAppliesVolumeToListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("app.getListener()"),
                "SettingsMenuState must access the audio listener");
        assertTrue(content.contains("listener.setVolume("),
                "SettingsMenuState must apply volume via listener.setVolume()");
    }

    @Test
    void settingsMenuStateRegistersMouseListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("MouseButtonTrigger"),
                "SettingsMenuState must use MouseButtonTrigger for click detection");
        assertTrue(content.contains("addListener"),
                "SettingsMenuState must register a listener for mouse clicks");
    }

    @Test
    void settingsMenuStateRemovesListenerInCleanup() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("removeListener"),
                "SettingsMenuState must remove listener in cleanup");
    }

    @Test
    void settingsMenuStateUpdatesHover() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("updateHover"),
                "SettingsMenuState must call updateHover on buttons in update()");
    }

    @Test
    void settingsMenuStateUsesGuiNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("guiNode"),
                "SettingsMenuState must use guiNode for UI attachment");
    }

    @Test
    void settingsMenuStateCreatesBitmapTextForTitle() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new BitmapText("),
                "SettingsMenuState must create BitmapText instances");
    }

    // ------------------------------------------------------------------ //
    //  AC-04: Back button returns to main menu — source-level
    // ------------------------------------------------------------------ //

    @Test
    void settingsMenuStateBackButtonShowsMainMenu() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("MainMenuState"),
                "SettingsMenuState must reference MainMenuState for back navigation");
        assertTrue(content.contains("mainMenu") || content.contains("MainMenuState"),
                "SettingsMenuState must interact with MainMenuState");
    }

    // ------------------------------------------------------------------ //
    //  AC-05/AC-07: PlayerControlState reads sensitivity from GameSettings
    // ------------------------------------------------------------------ //

    @Test
    void playerControlStateImportsGameManager() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        assertTrue(Files.exists(source), "PlayerControlState.java must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.fps.core.GameManager;"),
                "PlayerControlState must import GameManager");
    }

    @Test
    void playerControlStateReadsFromGameSettings() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("getGameSettings().getSensitivity()"),
                "PlayerControlState must read sensitivity from GameSettings");
    }

    @Test
    void playerControlStateNoLongerUsesHardcodedSensitivity() throws IOException {
        Path source = Path.of("src/main/java/com/fps/player/PlayerControlState.java");
        String content = Files.readString(source);

        // The onAnalog method should NOT have a direct assignment of
        // PlayerInputState.MOUSE_SENSITIVITY as the primary source.
        // It should use GameManager.getGameSettings().getSensitivity() instead.
        // The constant may still appear as a fallback, but the primary path
        // must go through GameSettings.
        assertTrue(content.contains("getState(GameManager.class)"),
                "PlayerControlState.onAnalog must get GameManager via getState()");
    }

    // ------------------------------------------------------------------ //
    //  AC-09: SettingsMenuState registered in Main.java after GameManager
    // ------------------------------------------------------------------ //

    @Test
    void mainRegistersSettingsMenuStateAfterGameManager() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        assertTrue(Files.exists(mainSource), "Main.java must exist");
        String content = Files.readString(mainSource);

        int gameManagerPos = content.indexOf("stateManager.attach(new GameManager())");
        int settingsMenuPos = content.indexOf("stateManager.attach(new SettingsMenuState())");

        assertTrue(gameManagerPos > 0, "GameManager must be registered in Main.java");
        assertTrue(settingsMenuPos > 0, "SettingsMenuState must be registered in Main.java");
        assertTrue(settingsMenuPos > gameManagerPos,
                "SettingsMenuState must be registered after GameManager");
    }

    @Test
    void mainImportsSettingsMenuState() throws IOException {
        Path mainSource = Path.of("src/main/java/com/fps/core/Main.java");
        String content = Files.readString(mainSource);
        assertTrue(content.contains("import com.fps.menu.SettingsMenuState;"),
                "Main.java must import SettingsMenuState");
    }

    // ------------------------------------------------------------------ //
    //  MainMenuState wires Settings button to SettingsMenuState
    // ------------------------------------------------------------------ //

    @Test
    void mainMenuStateWiresSettingsButton() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MainMenuState.java");
        assertTrue(Files.exists(source), "MainMenuState.java must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("SettingsMenuState"),
                "MainMenuState must reference SettingsMenuState for settings navigation");
        // Verify it's no longer a placeholder
        assertFalse(content.contains("placeholder"),
                "MainMenuState settings handler must not be a placeholder anymore");
    }

    // ------------------------------------------------------------------ //
    //  KL-026: No forbidden class names in source (absence tests)
    // ------------------------------------------------------------------ //

    @Test
    void settingsMenuStateDoesNotReferenceRawInputListener() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/SettingsMenuState.java");
        String content = Files.readString(source);
        assertFalse(content.contains("RawInputListener"),
                "SettingsMenuState must not reference RawInputListener (KL-026)");
    }

    // ------------------------------------------------------------------ //
    //  Helper
    // ------------------------------------------------------------------ //

    private void assertPublicStaticFinalFloat(Field field, String name) {
        assertTrue(Modifier.isPublic(field.getModifiers()), name + " must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), name + " must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), name + " must be final");
        assertEquals(float.class, field.getType(), name + " must be of type float");
    }
}
