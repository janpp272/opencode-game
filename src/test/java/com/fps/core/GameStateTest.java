package com.fps.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link GameState} enum (KL-005: headless CI compatible).
 *
 * <p>Verifies enum values, package membership, and ordinal consistency.
 */
class GameStateTest {

    @Test
    void gameStateIsEnum() {
        assertTrue(GameState.class.isEnum(),
                "GameState must be an enum");
    }

    @Test
    void gameStateIsInCorrectPackage() {
        assertEquals("com.fps.core", GameState.class.getPackageName(),
                "GameState must be in com.fps.core package");
    }

    @Test
    void gameStateHasFourValues() {
        assertEquals(4, GameState.values().length,
                "GameState must have exactly 4 values");
    }

    @Test
    void gameStateHasMainMenu() {
        assertNotNull(GameState.valueOf("MAIN_MENU"),
                "GameState must have MAIN_MENU value");
    }

    @Test
    void gameStateHasPlaying() {
        assertNotNull(GameState.valueOf("PLAYING"),
                "GameState must have PLAYING value");
    }

    @Test
    void gameStateHasPaused() {
        assertNotNull(GameState.valueOf("PAUSED"),
                "GameState must have PAUSED value");
    }

    @Test
    void gameStateHasDead() {
        assertNotNull(GameState.valueOf("DEAD"),
                "GameState must have DEAD value");
    }

    @Test
    void gameStateEnumValuesOrder() {
        GameState[] values = GameState.values();
        assertEquals(GameState.MAIN_MENU, values[0], "First value must be MAIN_MENU");
        assertEquals(GameState.PLAYING, values[1], "Second value must be PLAYING");
        assertEquals(GameState.PAUSED, values[2], "Third value must be PAUSED");
        assertEquals(GameState.DEAD, values[3], "Fourth value must be DEAD");
    }
}
