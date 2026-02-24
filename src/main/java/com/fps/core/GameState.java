package com.fps.core;

/**
 * Defines the possible states of the game lifecycle.
 *
 * <p>Used by {@link GameManager} to track the current game phase and validate
 * state transitions. Each state implies specific behavior regarding cursor
 * visibility and gameplay AppState enablement:
 * <ul>
 *   <li>{@link #MAIN_MENU} — cursor visible, gameplay disabled</li>
 *   <li>{@link #PLAYING} — cursor hidden, gameplay enabled</li>
 *   <li>{@link #PAUSED} — cursor visible, gameplay disabled</li>
 *   <li>{@link #DEAD} — cursor visible, gameplay disabled</li>
 * </ul>
 *
 * @see GameManager#requestState(GameState)
 */
public enum GameState {

    /** Main menu screen — game is not active. */
    MAIN_MENU,

    /** Active gameplay — player is in control. */
    PLAYING,

    /** Game is paused — gameplay frozen, pause menu visible. */
    PAUSED,

    /** Player is dead — gameplay frozen, death screen visible. */
    DEAD
}
