package com.fps.hud;

import com.jme3.app.state.BaseAppState;
import com.jme3.math.ColorRGBA;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for HudState (KL-005: headless CI compatible).
 */
class HudStateTest {

    @Test
    void hudStateExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(HudState.class),
                "HudState must extend BaseAppState");
    }

    @Test
    void hudStateIsInCorrectPackage() {
        assertEquals("com.fps.hud", HudState.class.getPackageName(),
                "HudState must be in com.fps.hud package");
    }

    @Test
    void hudStateHasUpdateMethod() throws NoSuchMethodException {
        Method updateMethod = HudState.class.getMethod("update", float.class);
        assertNotNull(updateMethod, "HudState must have update(float) method");
    }

    @Test
    void hudStateHasLowAmmoThresholdConstant() throws NoSuchFieldException {
        Field field = HudState.class.getDeclaredField("LOW_AMMO_THRESHOLD");
        assertTrue(Modifier.isPublic(field.getModifiers()), "LOW_AMMO_THRESHOLD must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "LOW_AMMO_THRESHOLD must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "LOW_AMMO_THRESHOLD must be final");
        assertEquals(int.class, field.getType(), "LOW_AMMO_THRESHOLD must be int");
    }

    @Test
    void lowAmmoThresholdValue() {
        assertEquals(3, HudState.LOW_AMMO_THRESHOLD,
                "LOW_AMMO_THRESHOLD must be 3");
    }

    @Test
    void hudStateHasNoNiftyImports() throws IOException {
        Path source = Path.of("src/main/java/com/fps/hud/HudState.java");
        assertTrue(Files.exists(source), "HudState.java must exist");
        String content = Files.readString(source);
        assertFalse(content.contains("nifty"), "HudState must not import Nifty classes");
        assertFalse(content.contains("Nifty"), "HudState must not import Nifty classes");
    }

    @Test
    void hudStateHasCrosshairText() {
        assertEquals("+", HudState.CROSSHAIR_TEXT,
                "Crosshair text must be '+'");
    }

    @Test
    void hudStateHasReloadText() {
        assertEquals("RELOADING...", HudState.RELOAD_TEXT,
                "Reload text must be 'RELOADING...'");
    }

    @Test
    void hudStateHasNoWeaponText() {
        assertEquals("-- / --", HudState.NO_WEAPON_TEXT,
                "No-weapon text must be '-- / --'");
    }

    @Test
    void hudStateHasAmmoColorConstants() throws NoSuchFieldException {
        Field normalField = HudState.class.getDeclaredField("AMMO_COLOR_NORMAL");
        assertTrue(Modifier.isPublic(normalField.getModifiers()));
        assertTrue(Modifier.isStatic(normalField.getModifiers()));
        assertTrue(Modifier.isFinal(normalField.getModifiers()));

        Field lowField = HudState.class.getDeclaredField("AMMO_COLOR_LOW");
        assertTrue(Modifier.isPublic(lowField.getModifiers()));
        assertTrue(Modifier.isStatic(lowField.getModifiers()));
        assertTrue(Modifier.isFinal(lowField.getModifiers()));
    }

    // --- TICKET-008-02: Hotbar tests ---

    @Test
    void hudStateHasSlotCountConstant() throws NoSuchFieldException {
        Field field = HudState.class.getDeclaredField("SLOT_COUNT");
        assertTrue(Modifier.isPublic(field.getModifiers()));
        assertTrue(Modifier.isStatic(field.getModifiers()));
        assertTrue(Modifier.isFinal(field.getModifiers()));
        assertEquals(int.class, field.getType());
    }

    @Test
    void slotCountValueIs9() {
        assertEquals(9, HudState.SLOT_COUNT, "SLOT_COUNT must be 9");
    }

    @Test
    void hudStateHasSlotDimensionConstants() throws NoSuchFieldException {
        Field widthField = HudState.class.getDeclaredField("SLOT_WIDTH");
        assertTrue(Modifier.isPublic(widthField.getModifiers()));
        assertTrue(Modifier.isStatic(widthField.getModifiers()));
        assertTrue(Modifier.isFinal(widthField.getModifiers()));
        assertEquals(float.class, widthField.getType());

        Field heightField = HudState.class.getDeclaredField("SLOT_HEIGHT");
        assertTrue(Modifier.isPublic(heightField.getModifiers()));
        assertTrue(Modifier.isStatic(heightField.getModifiers()));
        assertTrue(Modifier.isFinal(heightField.getModifiers()));
        assertEquals(float.class, heightField.getType());

        Field gapField = HudState.class.getDeclaredField("SLOT_GAP");
        assertTrue(Modifier.isPublic(gapField.getModifiers()));
        assertTrue(Modifier.isStatic(gapField.getModifiers()));
        assertTrue(Modifier.isFinal(gapField.getModifiers()));
        assertEquals(float.class, gapField.getType());
    }

    @Test
    void hudStateHasSlotColorConstants() throws NoSuchFieldException {
        Field activeField = HudState.class.getDeclaredField("SLOT_COLOR_ACTIVE");
        assertTrue(Modifier.isPublic(activeField.getModifiers()));
        assertTrue(Modifier.isStatic(activeField.getModifiers()));
        assertTrue(Modifier.isFinal(activeField.getModifiers()));
        assertEquals(ColorRGBA.class, activeField.getType());

        Field inactiveField = HudState.class.getDeclaredField("SLOT_COLOR_INACTIVE");
        assertTrue(Modifier.isPublic(inactiveField.getModifiers()));
        assertTrue(Modifier.isStatic(inactiveField.getModifiers()));
        assertTrue(Modifier.isFinal(inactiveField.getModifiers()));
        assertEquals(ColorRGBA.class, inactiveField.getType());
    }

    @Test
    void hudStateUsesUnshadedMaterial() throws IOException {
        Path source = Path.of("src/main/java/com/fps/hud/HudState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("Unshaded.j3md"),
                "HudState must use Unshaded.j3md for slot backgrounds");
        assertFalse(content.contains("Lighting.j3md"),
                "HudState must NOT use Lighting.j3md (HUD is 2D overlay)");
    }

    @Test
    void hudStateImportsInventory() throws IOException {
        Path source = Path.of("src/main/java/com/fps/hud/HudState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.fps.inventory.InventoryState;"),
                "HudState must import InventoryState for hotbar data");
        assertTrue(content.contains("import com.fps.inventory.Inventory;"),
                "HudState must import Inventory for hotbar data");
    }

    // --- TICKET-013-04: Health display and death screen tests ---

    @Test
    void hudStateReferencesPlayerHealthState() throws IOException {
        Path source = Path.of("src/main/java/com/fps/hud/HudState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("PlayerHealthState"),
                "HudState must reference PlayerHealthState for health display");
        assertTrue(content.contains("getState(PlayerHealthState.class)"),
                "HudState must get PlayerHealthState via getState()");
    }

    @Test
    void hudStateCallsGetHealth() throws IOException {
        Path source = Path.of("src/main/java/com/fps/hud/HudState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("getHealth()"),
                "HudState must call getHealth() to read player health");
    }

    @Test
    void hudStateCallsIsAlive() throws IOException {
        Path source = Path.of("src/main/java/com/fps/hud/HudState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("isAlive()"),
                "HudState must call isAlive() to check player liveness");
    }

    @Test
    void hudStateContainsYouDiedText() throws IOException {
        Path source = Path.of("src/main/java/com/fps/hud/HudState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("You Died"),
                "HudState must contain 'You Died' death message text");
    }

    @Test
    void hudStateUsesCullHintForDeathMessage() throws IOException {
        Path source = Path.of("src/main/java/com/fps/hud/HudState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("CullHint"),
                "HudState must use CullHint for death message visibility");
    }

    @Test
    void hudStateHasDeathMessageTextConstant() {
        assertEquals("You Died", HudState.DEATH_MESSAGE_TEXT,
                "DEATH_MESSAGE_TEXT must be 'You Died'");
    }

    @Test
    void hudStateHasHealthPrefixConstant() {
        assertEquals("HP: ", HudState.HEALTH_PREFIX,
                "HEALTH_PREFIX must be 'HP: '");
    }

    @Test
    void hudStateHasDeathMessageColorConstant() throws NoSuchFieldException {
        Field field = HudState.class.getDeclaredField("DEATH_MESSAGE_COLOR");
        assertTrue(Modifier.isPublic(field.getModifiers()));
        assertTrue(Modifier.isStatic(field.getModifiers()));
        assertTrue(Modifier.isFinal(field.getModifiers()));
        assertEquals(ColorRGBA.class, field.getType());
    }

    @Test
    void deathMessageColorIsRed() {
        assertEquals(ColorRGBA.Red, HudState.DEATH_MESSAGE_COLOR,
                "Death message color must be Red");
    }
}
