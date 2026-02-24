package com.fps.core;

/**
 * In-memory POJO holding user-adjustable game settings.
 *
 * <p>Currently holds mouse sensitivity and master volume. Settings are
 * in-memory only — they are not persisted to disk. Designed for future
 * serialization as an additive extension.
 *
 * <p>{@link GameManager} holds the canonical instance. {@code PlayerControlState}
 * reads sensitivity each frame; {@code SettingsMenuState} writes to it.
 *
 * @see GameManager#getGameSettings()
 */
public class GameSettings {

    /** Default mouse sensitivity. */
    public static final float DEFAULT_SENSITIVITY = 1.0f;

    /** Default master volume. */
    public static final float DEFAULT_VOLUME = 1.0f;

    private float sensitivity = DEFAULT_SENSITIVITY;
    private float volume = DEFAULT_VOLUME;

    /**
     * Returns the current mouse sensitivity.
     *
     * @return mouse sensitivity (default {@value #DEFAULT_SENSITIVITY})
     */
    public float getSensitivity() {
        return sensitivity;
    }

    /**
     * Sets the mouse sensitivity.
     *
     * @param sensitivity the new sensitivity value
     */
    public void setSensitivity(float sensitivity) {
        this.sensitivity = sensitivity;
    }

    /**
     * Returns the current master volume.
     *
     * @return master volume (default {@value #DEFAULT_VOLUME})
     */
    public float getVolume() {
        return volume;
    }

    /**
     * Sets the master volume.
     *
     * @param volume the new volume value
     */
    public void setVolume(float volume) {
        this.volume = volume;
    }
}
