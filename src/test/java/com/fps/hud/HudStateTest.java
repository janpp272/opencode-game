package com.fps.hud;

import com.jme3.app.state.BaseAppState;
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
}
