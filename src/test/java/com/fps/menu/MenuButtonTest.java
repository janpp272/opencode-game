package com.fps.menu;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural/reflective tests for {@link MenuButton} (KL-005: headless CI compatible).
 *
 * <p>Verifies class existence, package membership, method signatures, constructor
 * parameters, constants, and material usage. No jME runtime context is required.
 */
class MenuButtonTest {

    // --- AC-01: Class exists in com.fps.menu ---

    @Test
    void menuButtonExistsInCorrectPackage() {
        assertEquals("com.fps.menu", MenuButton.class.getPackageName(),
                "MenuButton must be in com.fps.menu package");
    }

    @Test
    void menuButtonIsPublicClass() {
        assertTrue(Modifier.isPublic(MenuButton.class.getModifiers()),
                "MenuButton must be a public class");
    }

    @Test
    void menuButtonIsNotAbstract() {
        assertFalse(Modifier.isAbstract(MenuButton.class.getModifiers()),
                "MenuButton must not be abstract");
    }

    @Test
    void menuButtonDoesNotExtendBaseAppState() {
        assertFalse(
                com.jme3.app.state.BaseAppState.class.isAssignableFrom(MenuButton.class),
                "MenuButton is a utility, not an AppState");
    }

    // --- AC-02: Constructor accepts label, position, size, AssetManager ---

    @Test
    void menuButtonHasExpectedConstructor() throws NoSuchMethodException {
        Constructor<?> constructor = MenuButton.class.getConstructor(
                String.class, float.class, float.class, float.class, float.class,
                AssetManager.class);
        assertNotNull(constructor, "MenuButton must have constructor(String, float, float, float, float, AssetManager)");
        assertTrue(Modifier.isPublic(constructor.getModifiers()),
                "Constructor must be public");
    }

    // --- AC-03: isClicked method ---

    @Test
    void menuButtonHasIsClickedMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("isClicked", float.class, float.class);
        assertNotNull(method, "MenuButton must have isClicked(float, float)");
        assertEquals(boolean.class, method.getReturnType(),
                "isClicked must return boolean");
    }

    // --- AC-04: isHovered method ---

    @Test
    void menuButtonHasIsHoveredMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("isHovered", float.class, float.class);
        assertNotNull(method, "MenuButton must have isHovered(float, float)");
        assertEquals(boolean.class, method.getReturnType(),
                "isHovered must return boolean");
    }

    // --- AC-05: updateHover method for visual hover effect ---

    @Test
    void menuButtonHasUpdateHoverMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("updateHover", float.class, float.class);
        assertNotNull(method, "MenuButton must have updateHover(float, float)");
        assertEquals(void.class, method.getReturnType(),
                "updateHover must return void");
    }

    // --- AC-06: attachTo and detachFromParent methods ---

    @Test
    void menuButtonHasAttachToMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("attachTo", Node.class);
        assertNotNull(method, "MenuButton must have attachTo(Node)");
        assertEquals(void.class, method.getReturnType(),
                "attachTo must return void");
    }

    @Test
    void menuButtonHasDetachFromParentMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("detachFromParent");
        assertNotNull(method, "MenuButton must have detachFromParent()");
        assertEquals(void.class, method.getReturnType(),
                "detachFromParent must return void");
    }

    // --- Additional API methods ---

    @Test
    void menuButtonHasGetNodeMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("getNode");
        assertNotNull(method, "MenuButton must have getNode()");
        assertEquals(Node.class, method.getReturnType(),
                "getNode must return Node");
    }

    @Test
    void menuButtonHasGetBackgroundMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("getBackground");
        assertNotNull(method, "MenuButton must have getBackground()");
        assertEquals(Geometry.class, method.getReturnType(),
                "getBackground must return Geometry");
    }

    @Test
    void menuButtonHasGetLabelMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("getLabel");
        assertNotNull(method, "MenuButton must have getLabel()");
        assertEquals(BitmapText.class, method.getReturnType(),
                "getLabel must return BitmapText");
    }

    @Test
    void menuButtonHasSetNormalColorMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("setNormalColor", ColorRGBA.class);
        assertNotNull(method, "MenuButton must have setNormalColor(ColorRGBA)");
        assertEquals(void.class, method.getReturnType(),
                "setNormalColor must return void");
    }

    @Test
    void menuButtonHasSetHoverColorMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("setHoverColor", ColorRGBA.class);
        assertNotNull(method, "MenuButton must have setHoverColor(ColorRGBA)");
        assertEquals(void.class, method.getReturnType(),
                "setHoverColor must return void");
    }

    @Test
    void menuButtonHasSetTextColorMethod() throws NoSuchMethodException {
        Method method = MenuButton.class.getMethod("setTextColor", ColorRGBA.class);
        assertNotNull(method, "MenuButton must have setTextColor(ColorRGBA)");
        assertEquals(void.class, method.getReturnType(),
                "setTextColor must return void");
    }

    // --- AC-07: Uses Unshaded.j3md (KL-022) ---

    @Test
    void menuButtonUsesUnshadedMaterial() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MenuButton.java");
        assertTrue(Files.exists(source), "MenuButton.java must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("Unshaded.j3md"),
                "MenuButton must use Unshaded.j3md for background material");
        assertFalse(content.contains("Lighting.j3md"),
                "MenuButton must NOT use Lighting.j3md (2D overlay per KL-022)");
    }

    // --- AC-08: Z-ordering constants (KL-022) ---

    @Test
    void menuButtonHasBackgroundZConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = MenuButton.class.getDeclaredField("BACKGROUND_Z");
        assertTrue(Modifier.isPublic(field.getModifiers()), "BACKGROUND_Z must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "BACKGROUND_Z must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "BACKGROUND_Z must be final");
        assertEquals(float.class, field.getType(), "BACKGROUND_Z must be float");
        assertEquals(1f, field.getFloat(null), "BACKGROUND_Z must be 1 (KL-022)");
    }

    @Test
    void menuButtonHasTextZConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = MenuButton.class.getDeclaredField("TEXT_Z");
        assertTrue(Modifier.isPublic(field.getModifiers()), "TEXT_Z must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "TEXT_Z must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "TEXT_Z must be final");
        assertEquals(float.class, field.getType(), "TEXT_Z must be float");
        assertEquals(2f, field.getFloat(null), "TEXT_Z must be 2 (KL-022)");
    }

    @Test
    void textZIsGreaterThanBackgroundZ() {
        assertTrue(MenuButton.TEXT_Z > MenuButton.BACKGROUND_Z,
                "TEXT_Z must be greater than BACKGROUND_Z for correct layering");
    }

    // --- Default color constants ---

    @Test
    void menuButtonHasDefaultColorConstant() throws NoSuchFieldException {
        Field field = MenuButton.class.getDeclaredField("DEFAULT_COLOR");
        assertTrue(Modifier.isPublic(field.getModifiers()), "DEFAULT_COLOR must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "DEFAULT_COLOR must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "DEFAULT_COLOR must be final");
        assertEquals(ColorRGBA.class, field.getType(), "DEFAULT_COLOR must be ColorRGBA");
    }

    @Test
    void menuButtonHasDefaultHoverColorConstant() throws NoSuchFieldException {
        Field field = MenuButton.class.getDeclaredField("DEFAULT_HOVER_COLOR");
        assertTrue(Modifier.isPublic(field.getModifiers()), "DEFAULT_HOVER_COLOR must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "DEFAULT_HOVER_COLOR must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "DEFAULT_HOVER_COLOR must be final");
        assertEquals(ColorRGBA.class, field.getType(), "DEFAULT_HOVER_COLOR must be ColorRGBA");
    }

    @Test
    void hoverColorIsBrighterThanDefaultColor() {
        // Hover color should be visually distinguishable (brighter) than the default
        float defaultBrightness = MenuButton.DEFAULT_COLOR.r + MenuButton.DEFAULT_COLOR.g + MenuButton.DEFAULT_COLOR.b;
        float hoverBrightness = MenuButton.DEFAULT_HOVER_COLOR.r + MenuButton.DEFAULT_HOVER_COLOR.g + MenuButton.DEFAULT_HOVER_COLOR.b;
        assertTrue(hoverBrightness > defaultBrightness,
                "Hover color must be brighter than default color for visual feedback");
    }

    // --- Source-level checks ---

    @Test
    void menuButtonUsesQuadForBackground() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MenuButton.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.scene.shape.Quad"),
                "MenuButton must import Quad for background geometry");
        assertTrue(content.contains("new Quad("),
                "MenuButton must create a Quad instance");
    }

    @Test
    void menuButtonUsesBitmapTextForLabel() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MenuButton.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.font.BitmapText"),
                "MenuButton must import BitmapText for the label");
        assertTrue(content.contains("new BitmapText("),
                "MenuButton must create a BitmapText instance");
    }

    @Test
    void menuButtonDoesNotRegisterInputListeners() throws IOException {
        Path source = Path.of("src/main/java/com/fps/menu/MenuButton.java");
        String content = Files.readString(source);
        assertFalse(content.contains("InputManager"),
                "MenuButton must not reference InputManager (view+hit-test component only)");
        assertFalse(content.contains("ActionListener"),
                "MenuButton must not implement ActionListener");
        assertFalse(content.contains("addMapping"),
                "MenuButton must not register input mappings");
    }
}
