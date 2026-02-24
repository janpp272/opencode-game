package com.fps.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link GameSettings} POJO (KL-005: headless CI compatible).
 *
 * <p>Verifies default values, getters, setters, and package membership.
 * GameSettings is a plain Java object with no jME dependencies, so full
 * behavioral testing is possible.
 */
class GameSettingsTest {

    @Test
    void gameSettingsIsInCorrectPackage() {
        assertEquals("com.fps.core", GameSettings.class.getPackageName(),
                "GameSettings must be in com.fps.core package");
    }

    @Test
    void gameSettingsCanBeInstantiated() {
        GameSettings settings = new GameSettings();
        assertNotNull(settings, "GameSettings instance should be created successfully");
    }

    @Test
    void defaultSensitivityIsOne() {
        GameSettings settings = new GameSettings();
        assertEquals(1.0f, settings.getSensitivity(),
                "Default sensitivity must be 1.0");
    }

    @Test
    void defaultVolumeIsOne() {
        GameSettings settings = new GameSettings();
        assertEquals(1.0f, settings.getVolume(),
                "Default volume must be 1.0");
    }

    @Test
    void sensitivityCanBeSet() {
        GameSettings settings = new GameSettings();
        settings.setSensitivity(2.5f);
        assertEquals(2.5f, settings.getSensitivity(),
                "Sensitivity must reflect the set value");
    }

    @Test
    void volumeCanBeSet() {
        GameSettings settings = new GameSettings();
        settings.setVolume(0.5f);
        assertEquals(0.5f, settings.getVolume(),
                "Volume must reflect the set value");
    }

    @Test
    void sensitivityDefaultConstantExists() {
        assertEquals(1.0f, GameSettings.DEFAULT_SENSITIVITY,
                "DEFAULT_SENSITIVITY constant must be 1.0f");
    }

    @Test
    void volumeDefaultConstantExists() {
        assertEquals(1.0f, GameSettings.DEFAULT_VOLUME,
                "DEFAULT_VOLUME constant must be 1.0f");
    }
}
