package com.fps.menu;

import com.fps.core.GameManager;
import com.fps.core.GameSettings;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.audio.Listener;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.input.InputManager;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.scene.Node;
import com.jme3.system.AppSettings;

import java.util.logging.Logger;

/**
 * Settings menu AppState. Provides controls for mouse sensitivity and
 * master volume, accessible from the main menu.
 *
 * <p>Displays a title ("Settings"), two control rows (sensitivity and
 * volume) each with "-" and "+" buttons flanking a value label, and a
 * "Back" button that returns to the main menu.
 *
 * <p>Sensitivity range: {@value #MIN_SENSITIVITY} to {@value #MAX_SENSITIVITY},
 * step {@value #SENSITIVITY_STEP}, default {@value GameSettings#DEFAULT_SENSITIVITY}.
 * Changes update {@link GameSettings#setSensitivity(float)} and are read
 * each frame by the player control state via
 * {@link GameSettings#getSensitivity()}.
 *
 * <p>Volume range: {@value #MIN_VOLUME} to {@value #MAX_VOLUME}, step
 * {@value #VOLUME_STEP}, default {@value GameSettings#DEFAULT_VOLUME}. Changes
 * update {@link GameSettings#setVolume(float)} and are applied immediately
 * via {@code app.getListener().setVolume()}.
 *
 * <p>UI elements are attached to / detached from the guiNode in
 * {@code onEnable()} / {@code onDisable()}, following the standard
 * AppState visibility pattern. The state starts disabled and is enabled
 * by the main menu when the "Settings" button is clicked.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-015-16: Settings menu with mouse sensitivity control</li>
 *   <li>REQ-015-17: Settings menu with master volume control</li>
 *   <li>REQ-015-18: Back button returns to main menu</li>
 *   <li>REQ-015-32: Controls use +/- buttons flanking a value display</li>
 * </ul>
 *
 * @see GameManager
 * @see GameSettings
 * @see MenuButton
 */
public class SettingsMenuState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(SettingsMenuState.class.getName());

    /** Input mapping name for the settings menu mouse click. */
    public static final String MAPPING_SETTINGS_CLICK = "SettingsMenuClick";

    /** Title text displayed above the controls. */
    public static final String TITLE_TEXT = "Settings";

    /** Label text for the sensitivity row. */
    public static final String LABEL_SENSITIVITY = "Sensitivity";

    /** Label text for the volume row. */
    public static final String LABEL_VOLUME = "Volume";

    /** Label for the "Back" button. */
    public static final String BUTTON_BACK = "Back";

    /** Label for decrement buttons. */
    public static final String BUTTON_MINUS = "-";

    /** Label for increment buttons. */
    public static final String BUTTON_PLUS = "+";

    /** Button dimensions for +/- control buttons in pixels. */
    public static final float CONTROL_BUTTON_WIDTH = 50f;

    /** Button dimensions for the Back button in pixels. */
    public static final float BACK_BUTTON_WIDTH = 200f;

    /** Button height in pixels (used for all buttons). */
    public static final float BUTTON_HEIGHT = 50f;

    /** Width of the value display label area in pixels. */
    public static final float VALUE_LABEL_WIDTH = 100f;

    /** Vertical gap between rows in pixels. */
    public static final float ROW_GAP = 20f;

    /** Minimum sensitivity value. */
    public static final float MIN_SENSITIVITY = 0.1f;

    /** Maximum sensitivity value. */
    public static final float MAX_SENSITIVITY = 3.0f;

    /** Sensitivity adjustment step. */
    public static final float SENSITIVITY_STEP = 0.1f;

    /** Minimum volume value. */
    public static final float MIN_VOLUME = 0.0f;

    /** Maximum volume value. */
    public static final float MAX_VOLUME = 1.0f;

    /** Volume adjustment step. */
    public static final float VOLUME_STEP = 0.1f;

    // -- Runtime references --
    private SimpleApplication app;
    private Node guiNode;
    private InputManager inputManager;
    private AppSettings appSettings;

    // -- UI elements --
    private BitmapText titleText;
    private Node menuNode;

    // Sensitivity row
    private BitmapText sensitivityLabel;
    private MenuButton sensitivityMinusButton;
    private BitmapText sensitivityValueText;
    private MenuButton sensitivityPlusButton;

    // Volume row
    private BitmapText volumeLabel;
    private MenuButton volumeMinusButton;
    private BitmapText volumeValueText;
    private MenuButton volumePlusButton;

    // Back button
    private MenuButton backButton;

    // -- Input listener --
    private ActionListener clickListener;

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application application) {
        LOG.info("Initializing SettingsMenuState");

        this.app = (SimpleApplication) application;
        this.guiNode = app.getGuiNode();
        this.inputManager = application.getInputManager();
        this.appSettings = application.getContext().getSettings();

        // Container node for all settings menu UI elements
        menuNode = new Node("SettingsMenuNode");

        BitmapFont guiFont = application.getAssetManager()
                .loadFont("Interface/Fonts/Default.fnt");

        int screenWidth = appSettings.getWidth();
        int screenHeight = appSettings.getHeight();

        // -- Title --
        titleText = new BitmapText(guiFont);
        titleText.setText(TITLE_TEXT);
        titleText.setSize(guiFont.getCharSet().getRenderedSize() * 3f);
        titleText.setColor(ColorRGBA.White);

        // Layout: 3 rows (sensitivity, volume, back button) + title
        float totalRowHeight = 3 * BUTTON_HEIGHT + 2 * ROW_GAP;
        float menuBlockTop = screenHeight / 2f + totalRowHeight / 2f;
        float titleX = screenWidth / 2f - titleText.getLineWidth() / 2f;
        float titleY = menuBlockTop + 60f + titleText.getLineHeight();
        titleText.setLocalTranslation(titleX, titleY, 2f);
        menuNode.attachChild(titleText);

        // Get current settings values
        GameManager gameManager = getState(GameManager.class);
        GameSettings gameSettings = (gameManager != null) ? gameManager.getGameSettings() : null;
        float currentSensitivity = (gameSettings != null) ? gameSettings.getSensitivity() : GameSettings.DEFAULT_SENSITIVITY;
        float currentVolume = (gameSettings != null) ? gameSettings.getVolume() : GameSettings.DEFAULT_VOLUME;

        // -- Row dimensions: [Label] [- button] [value] [+ button] --
        float rowWidth = CONTROL_BUTTON_WIDTH + VALUE_LABEL_WIDTH + CONTROL_BUTTON_WIDTH;
        float labelWidth = 120f;
        float totalRowWidth = labelWidth + rowWidth;
        float rowStartX = screenWidth / 2f - totalRowWidth / 2f;
        float controlStartX = rowStartX + labelWidth;

        float renderedSize = guiFont.getCharSet().getRenderedSize();

        // -- Sensitivity Row --
        float sensitivityRowY = menuBlockTop - BUTTON_HEIGHT;

        sensitivityLabel = new BitmapText(guiFont);
        sensitivityLabel.setText(LABEL_SENSITIVITY);
        sensitivityLabel.setSize(renderedSize);
        sensitivityLabel.setColor(ColorRGBA.White);
        float labelTextY = sensitivityRowY + (BUTTON_HEIGHT + sensitivityLabel.getLineHeight()) / 2f;
        sensitivityLabel.setLocalTranslation(rowStartX, labelTextY, 2f);
        menuNode.attachChild(sensitivityLabel);

        sensitivityMinusButton = new MenuButton(BUTTON_MINUS, controlStartX, sensitivityRowY,
                CONTROL_BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        sensitivityMinusButton.attachTo(menuNode);

        sensitivityValueText = new BitmapText(guiFont);
        sensitivityValueText.setText(formatValue(currentSensitivity));
        sensitivityValueText.setSize(renderedSize);
        sensitivityValueText.setColor(ColorRGBA.White);
        float valueX = controlStartX + CONTROL_BUTTON_WIDTH + (VALUE_LABEL_WIDTH - sensitivityValueText.getLineWidth()) / 2f;
        float valueTextY = sensitivityRowY + (BUTTON_HEIGHT + sensitivityValueText.getLineHeight()) / 2f;
        sensitivityValueText.setLocalTranslation(valueX, valueTextY, 2f);
        menuNode.attachChild(sensitivityValueText);

        sensitivityPlusButton = new MenuButton(BUTTON_PLUS,
                controlStartX + CONTROL_BUTTON_WIDTH + VALUE_LABEL_WIDTH, sensitivityRowY,
                CONTROL_BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        sensitivityPlusButton.attachTo(menuNode);

        // -- Volume Row --
        float volumeRowY = sensitivityRowY - ROW_GAP - BUTTON_HEIGHT;

        volumeLabel = new BitmapText(guiFont);
        volumeLabel.setText(LABEL_VOLUME);
        volumeLabel.setSize(renderedSize);
        volumeLabel.setColor(ColorRGBA.White);
        float volumeLabelTextY = volumeRowY + (BUTTON_HEIGHT + volumeLabel.getLineHeight()) / 2f;
        volumeLabel.setLocalTranslation(rowStartX, volumeLabelTextY, 2f);
        menuNode.attachChild(volumeLabel);

        volumeMinusButton = new MenuButton(BUTTON_MINUS, controlStartX, volumeRowY,
                CONTROL_BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        volumeMinusButton.attachTo(menuNode);

        volumeValueText = new BitmapText(guiFont);
        volumeValueText.setText(formatValue(currentVolume));
        volumeValueText.setSize(renderedSize);
        volumeValueText.setColor(ColorRGBA.White);
        float volValueX = controlStartX + CONTROL_BUTTON_WIDTH + (VALUE_LABEL_WIDTH - volumeValueText.getLineWidth()) / 2f;
        float volValueTextY = volumeRowY + (BUTTON_HEIGHT + volumeValueText.getLineHeight()) / 2f;
        volumeValueText.setLocalTranslation(volValueX, volValueTextY, 2f);
        menuNode.attachChild(volumeValueText);

        volumePlusButton = new MenuButton(BUTTON_PLUS,
                controlStartX + CONTROL_BUTTON_WIDTH + VALUE_LABEL_WIDTH, volumeRowY,
                CONTROL_BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        volumePlusButton.attachTo(menuNode);

        // -- Back Button (centered horizontally) --
        float backY = volumeRowY - ROW_GAP - BUTTON_HEIGHT;
        float backX = screenWidth / 2f - BACK_BUTTON_WIDTH / 2f;
        backButton = new MenuButton(BUTTON_BACK, backX, backY,
                BACK_BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        backButton.attachTo(menuNode);

        // -- Mouse click listener --
        inputManager.addMapping(MAPPING_SETTINGS_CLICK,
                new MouseButtonTrigger(MouseInput.BUTTON_LEFT));

        clickListener = (name, isPressed, tpf) -> {
            if (!isPressed || !isEnabled()) {
                return;
            }
            Vector2f cursor = inputManager.getCursorPosition();
            float cx = cursor.x;
            float cy = cursor.y;

            if (sensitivityMinusButton.isClicked(cx, cy)) {
                onSensitivityMinus();
            } else if (sensitivityPlusButton.isClicked(cx, cy)) {
                onSensitivityPlus();
            } else if (volumeMinusButton.isClicked(cx, cy)) {
                onVolumeMinus();
            } else if (volumePlusButton.isClicked(cx, cy)) {
                onVolumePlus();
            } else if (backButton.isClicked(cx, cy)) {
                onBackClicked();
            }
        };
        inputManager.addListener(clickListener, MAPPING_SETTINGS_CLICK);

        // Start disabled — MainMenuState enables when "Settings" is clicked
        setEnabled(false);

        LOG.info("SettingsMenuState initialization complete");
    }

    @Override
    protected void cleanup(Application application) {
        LOG.info("Cleaning up SettingsMenuState");

        // Deregister input listener and mapping
        if (inputManager != null) {
            inputManager.removeListener(clickListener);
            if (inputManager.hasMapping(MAPPING_SETTINGS_CLICK)) {
                inputManager.deleteMapping(MAPPING_SETTINGS_CLICK);
            }
        }

        // Remove all UI elements from guiNode
        menuNode.removeFromParent();
        menuNode.detachAllChildren();

        titleText = null;
        sensitivityLabel = null;
        sensitivityMinusButton = null;
        sensitivityValueText = null;
        sensitivityPlusButton = null;
        volumeLabel = null;
        volumeMinusButton = null;
        volumeValueText = null;
        volumePlusButton = null;
        backButton = null;
        menuNode = null;
        clickListener = null;

        LOG.info("SettingsMenuState cleanup complete");
    }

    @Override
    protected void onEnable() {
        LOG.fine("SettingsMenuState enabled — attaching UI to guiNode");
        refreshValues();
        guiNode.attachChild(menuNode);
    }

    @Override
    protected void onDisable() {
        LOG.fine("SettingsMenuState disabled — detaching UI from guiNode");
        menuNode.removeFromParent();
    }

    @Override
    public void update(float tpf) {
        if (!isEnabled()) {
            return;
        }

        // Update hover effects for all buttons
        Vector2f cursor = inputManager.getCursorPosition();
        float cx = cursor.x;
        float cy = cursor.y;

        sensitivityMinusButton.updateHover(cx, cy);
        sensitivityPlusButton.updateHover(cx, cy);
        volumeMinusButton.updateHover(cx, cy);
        volumePlusButton.updateHover(cx, cy);
        backButton.updateHover(cx, cy);
    }

    // ------------------------------------------------------------------ //
    //  Button handlers
    // ------------------------------------------------------------------ //

    private void onSensitivityMinus() {
        GameSettings settings = getGameSettings();
        if (settings == null) {
            return;
        }
        float current = settings.getSensitivity();
        float newValue = Math.max(MIN_SENSITIVITY, current - SENSITIVITY_STEP);
        // Round to avoid floating-point drift
        newValue = Math.round(newValue * 10f) / 10f;
        settings.setSensitivity(newValue);
        updateSensitivityDisplay(newValue);
        LOG.fine("Sensitivity decreased to " + newValue);
    }

    private void onSensitivityPlus() {
        GameSettings settings = getGameSettings();
        if (settings == null) {
            return;
        }
        float current = settings.getSensitivity();
        float newValue = Math.min(MAX_SENSITIVITY, current + SENSITIVITY_STEP);
        newValue = Math.round(newValue * 10f) / 10f;
        settings.setSensitivity(newValue);
        updateSensitivityDisplay(newValue);
        LOG.fine("Sensitivity increased to " + newValue);
    }

    private void onVolumeMinus() {
        GameSettings settings = getGameSettings();
        if (settings == null) {
            return;
        }
        float current = settings.getVolume();
        float newValue = Math.max(MIN_VOLUME, current - VOLUME_STEP);
        newValue = Math.round(newValue * 10f) / 10f;
        settings.setVolume(newValue);
        updateVolumeDisplay(newValue);
        applyVolume(newValue);
        LOG.fine("Volume decreased to " + newValue);
    }

    private void onVolumePlus() {
        GameSettings settings = getGameSettings();
        if (settings == null) {
            return;
        }
        float current = settings.getVolume();
        float newValue = Math.min(MAX_VOLUME, current + VOLUME_STEP);
        newValue = Math.round(newValue * 10f) / 10f;
        settings.setVolume(newValue);
        updateVolumeDisplay(newValue);
        applyVolume(newValue);
        LOG.fine("Volume increased to " + newValue);
    }

    private void onBackClicked() {
        LOG.info("Back button clicked — returning to main menu");

        // Hide settings menu
        setEnabled(false);

        // Show main menu
        MainMenuState mainMenu = getState(MainMenuState.class);
        if (mainMenu != null) {
            mainMenu.setEnabled(true);
        }
    }

    // ------------------------------------------------------------------ //
    //  Internal helpers
    // ------------------------------------------------------------------ //

    /**
     * Returns the game settings from GameManager, or null if unavailable.
     */
    private GameSettings getGameSettings() {
        GameManager gameManager = getState(GameManager.class);
        return (gameManager != null) ? gameManager.getGameSettings() : null;
    }

    /**
     * Applies the given volume to the audio listener immediately.
     */
    private void applyVolume(float volume) {
        Listener listener = app.getListener();
        if (listener != null) {
            listener.setVolume(volume);
        }
    }

    /**
     * Updates the sensitivity value display label.
     */
    private void updateSensitivityDisplay(float value) {
        sensitivityValueText.setText(formatValue(value));
    }

    /**
     * Updates the volume value display label.
     */
    private void updateVolumeDisplay(float value) {
        volumeValueText.setText(formatValue(value));
    }

    /**
     * Refreshes the displayed values from the current game settings.
     * Called when the menu is shown (onEnable).
     */
    private void refreshValues() {
        GameSettings settings = getGameSettings();
        if (settings != null) {
            updateSensitivityDisplay(settings.getSensitivity());
            updateVolumeDisplay(settings.getVolume());
        }
    }

    /**
     * Formats a float value to one decimal place for display.
     */
    private String formatValue(float value) {
        return String.format("%.1f", value);
    }

    // ------------------------------------------------------------------ //
    //  Accessors (for testing)
    // ------------------------------------------------------------------ //

    /**
     * Returns the sensitivity minus button.
     *
     * @return the sensitivity "-" MenuButton
     */
    public MenuButton getSensitivityMinusButton() {
        return sensitivityMinusButton;
    }

    /**
     * Returns the sensitivity plus button.
     *
     * @return the sensitivity "+" MenuButton
     */
    public MenuButton getSensitivityPlusButton() {
        return sensitivityPlusButton;
    }

    /**
     * Returns the volume minus button.
     *
     * @return the volume "-" MenuButton
     */
    public MenuButton getVolumeMinusButton() {
        return volumeMinusButton;
    }

    /**
     * Returns the volume plus button.
     *
     * @return the volume "+" MenuButton
     */
    public MenuButton getVolumePlusButton() {
        return volumePlusButton;
    }

    /**
     * Returns the back button.
     *
     * @return the Back MenuButton
     */
    public MenuButton getBackButton() {
        return backButton;
    }

    /**
     * Returns the title BitmapText.
     *
     * @return the title text
     */
    public BitmapText getTitleText() {
        return titleText;
    }

    /**
     * Returns the sensitivity value display text.
     *
     * @return the sensitivity value BitmapText
     */
    public BitmapText getSensitivityValueText() {
        return sensitivityValueText;
    }

    /**
     * Returns the volume value display text.
     *
     * @return the volume value BitmapText
     */
    public BitmapText getVolumeValueText() {
        return volumeValueText;
    }
}
