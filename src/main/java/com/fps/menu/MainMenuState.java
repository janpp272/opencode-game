package com.fps.menu;

import com.fps.core.GameManager;
import com.fps.core.GameState;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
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
 * Main menu screen AppState. Displays a title and three buttons:
 * Start, Settings, and Quit.
 *
 * <p>The game boots into this state (MAIN_MENU). When the player clicks
 * "Start", {@link GameManager#startGame()} is called to attach fresh
 * gameplay AppStates and transition to PLAYING. "Settings" disables
 * MainMenuState and enables {@link SettingsMenuState} to show the settings
 * controls. "Quit" exits the application via {@code app.stop()}.
 *
 * <p>Buttons use {@link MenuButton} for consistent look and hover behavior.
 * A mouse click listener is registered in {@code initialize()} and removed
 * in {@code cleanup()}. Hover effects are updated each frame in
 * {@code update()}.
 *
 * <p>UI elements are attached to / detached from the guiNode in
 * {@code onEnable()} / {@code onDisable()}, following the standard
 * AppState visibility pattern.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-015-07: Main menu screen with title</li>
 *   <li>REQ-015-08: Start button begins gameplay</li>
 *   <li>REQ-015-09: Settings button opens settings menu</li>
 *   <li>REQ-015-10: Quit button exits application</li>
 *   <li>REQ-015-27: Boot into MAIN_MENU state</li>
 *   <li>REQ-015-28: Gameplay AppStates not attached at startup</li>
 *   <li>REQ-015-31: Centralized cursor management</li>
 * </ul>
 *
 * @see GameManager
 * @see MenuButton
 */
public class MainMenuState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(MainMenuState.class.getName());

    /** Input mapping name for the main menu mouse click. */
    public static final String MAPPING_MENU_CLICK = "MainMenuClick";

    /** Title text displayed above the buttons. */
    public static final String TITLE_TEXT = "FPS Game";

    /** Button labels. */
    public static final String BUTTON_START = "Start";
    public static final String BUTTON_SETTINGS = "Settings";
    public static final String BUTTON_QUIT = "Quit";

    /** Button dimensions in pixels. */
    public static final float BUTTON_WIDTH = 200f;
    public static final float BUTTON_HEIGHT = 50f;

    /** Vertical gap between buttons in pixels. */
    public static final float BUTTON_GAP = 20f;

    // -- Runtime references --
    private SimpleApplication app;
    private Node guiNode;
    private InputManager inputManager;
    private AppSettings settings;

    // -- UI elements --
    private BitmapText titleText;
    private Node menuNode;
    private MenuButton startButton;
    private MenuButton settingsButton;
    private MenuButton quitButton;

    // -- Input listener --
    private ActionListener clickListener;

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application application) {
        LOG.info("Initializing MainMenuState");

        this.app = (SimpleApplication) application;
        this.guiNode = app.getGuiNode();
        this.inputManager = application.getInputManager();
        this.settings = application.getContext().getSettings();

        // Container node for all menu UI elements
        menuNode = new Node("MainMenuNode");

        BitmapFont guiFont = application.getAssetManager()
                .loadFont("Interface/Fonts/Default.fnt");

        int screenWidth = settings.getWidth();
        int screenHeight = settings.getHeight();

        // -- Title --
        titleText = new BitmapText(guiFont);
        titleText.setText(TITLE_TEXT);
        titleText.setSize(guiFont.getCharSet().getRenderedSize() * 3f);
        titleText.setColor(ColorRGBA.White);

        // Center title horizontally, position above buttons
        float totalButtonHeight = 3 * BUTTON_HEIGHT + 2 * BUTTON_GAP;
        float menuBlockTop = screenHeight / 2f + totalButtonHeight / 2f;
        float titleX = screenWidth / 2f - titleText.getLineWidth() / 2f;
        float titleY = menuBlockTop + 60f + titleText.getLineHeight();
        titleText.setLocalTranslation(titleX, titleY, 2f);
        menuNode.attachChild(titleText);

        // -- Buttons (centered horizontally, stacked vertically) --
        float buttonX = screenWidth / 2f - BUTTON_WIDTH / 2f;

        float startY = menuBlockTop - BUTTON_HEIGHT;
        startButton = new MenuButton(BUTTON_START, buttonX, startY,
                BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        startButton.attachTo(menuNode);

        float settingsY = startY - BUTTON_GAP - BUTTON_HEIGHT;
        settingsButton = new MenuButton(BUTTON_SETTINGS, buttonX, settingsY,
                BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        settingsButton.attachTo(menuNode);

        float quitY = settingsY - BUTTON_GAP - BUTTON_HEIGHT;
        quitButton = new MenuButton(BUTTON_QUIT, buttonX, quitY,
                BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        quitButton.attachTo(menuNode);

        // -- Mouse click listener --
        inputManager.addMapping(MAPPING_MENU_CLICK,
                new MouseButtonTrigger(MouseInput.BUTTON_LEFT));

        clickListener = (name, isPressed, tpf) -> {
            if (!isPressed || !isEnabled()) {
                return;
            }
            Vector2f cursor = inputManager.getCursorPosition();
            float cx = cursor.x;
            float cy = cursor.y;

            if (startButton.isClicked(cx, cy)) {
                onStartClicked();
            } else if (settingsButton.isClicked(cx, cy)) {
                onSettingsClicked();
            } else if (quitButton.isClicked(cx, cy)) {
                onQuitClicked();
            }
        };
        inputManager.addListener(clickListener, MAPPING_MENU_CLICK);

        LOG.info("MainMenuState initialization complete");
    }

    @Override
    protected void cleanup(Application application) {
        LOG.info("Cleaning up MainMenuState");

        // Deregister input listener and mapping
        if (inputManager != null) {
            inputManager.removeListener(clickListener);
            if (inputManager.hasMapping(MAPPING_MENU_CLICK)) {
                inputManager.deleteMapping(MAPPING_MENU_CLICK);
            }
        }

        // Remove all UI elements from guiNode
        menuNode.removeFromParent();
        menuNode.detachAllChildren();

        titleText = null;
        startButton = null;
        settingsButton = null;
        quitButton = null;
        menuNode = null;
        clickListener = null;

        LOG.info("MainMenuState cleanup complete");
    }

    @Override
    protected void onEnable() {
        LOG.fine("MainMenuState enabled — attaching UI to guiNode");
        guiNode.attachChild(menuNode);
    }

    @Override
    protected void onDisable() {
        LOG.fine("MainMenuState disabled — detaching UI from guiNode");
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

        startButton.updateHover(cx, cy);
        settingsButton.updateHover(cx, cy);
        quitButton.updateHover(cx, cy);
    }

    // ------------------------------------------------------------------ //
    //  Button handlers
    // ------------------------------------------------------------------ //

    private void onStartClicked() {
        LOG.info("Start button clicked — starting game");
        GameManager gameManager = getState(GameManager.class);
        if (gameManager != null) {
            gameManager.startGame();
        }
    }

    private void onSettingsClicked() {
        LOG.info("Settings button clicked — showing SettingsMenuState");

        // Hide main menu
        setEnabled(false);

        // Show settings menu
        SettingsMenuState settingsMenu = getState(SettingsMenuState.class);
        if (settingsMenu != null) {
            settingsMenu.setEnabled(true);
        }
    }

    private void onQuitClicked() {
        LOG.info("Quit button clicked — exiting application");
        app.stop();
    }

    // ------------------------------------------------------------------ //
    //  Accessors (for testing)
    // ------------------------------------------------------------------ //

    /**
     * Returns the start button.
     *
     * @return the Start MenuButton
     */
    public MenuButton getStartButton() {
        return startButton;
    }

    /**
     * Returns the settings button.
     *
     * @return the Settings MenuButton
     */
    public MenuButton getSettingsButton() {
        return settingsButton;
    }

    /**
     * Returns the quit button.
     *
     * @return the Quit MenuButton
     */
    public MenuButton getQuitButton() {
        return quitButton;
    }

    /**
     * Returns the title BitmapText.
     *
     * @return the title text
     */
    public BitmapText getTitleText() {
        return titleText;
    }
}
