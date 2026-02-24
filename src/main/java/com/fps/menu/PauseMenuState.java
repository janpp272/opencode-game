package com.fps.menu;

import com.fps.core.GameManager;
import com.fps.core.GameState;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.scene.Node;
import com.jme3.system.AppSettings;

import java.util.logging.Logger;

/**
 * Pause menu AppState. Provides ESC-key-driven pause/resume toggle and
 * three menu buttons: Resume, Quit to Main Menu, Quit to Desktop.
 *
 * <p>This state is always attached (registered in Main.java) but its UI
 * elements are only visible when the game is in the {@link GameState#PAUSED}
 * state. The ESC key mapping is registered in {@code initialize()} and
 * removed in {@code cleanup()}.
 *
 * <p>ESC key behavior depends on the current game state:
 * <ul>
 *   <li>{@link GameState#PLAYING} — transitions to PAUSED (game freezes,
 *       pause menu appears, cursor visible)</li>
 *   <li>{@link GameState#PAUSED} — transitions to PLAYING (game unfreezes,
 *       pause menu disappears, cursor hidden)</li>
 *   <li>{@link GameState#MAIN_MENU}, {@link GameState#DEAD} — ESC ignored</li>
 * </ul>
 *
 * <p>Buttons use {@link MenuButton} for consistent look and hover behavior.
 * A mouse click listener is registered for button interaction. Hover effects
 * are updated each frame in {@code update()}.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-015-11: ESC pauses gameplay</li>
 *   <li>REQ-015-12: ESC resumes gameplay from paused</li>
 *   <li>REQ-015-13: Resume button</li>
 *   <li>REQ-015-14: Quit to Main Menu button</li>
 *   <li>REQ-015-15: Quit to Desktop button</li>
 * </ul>
 *
 * @see GameManager
 * @see MenuButton
 */
public class PauseMenuState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(PauseMenuState.class.getName());

    /** Input mapping name for the ESC key toggle. */
    public static final String MAPPING_PAUSE_ESC = "PauseMenuEsc";

    /** Input mapping name for the pause menu mouse click. */
    public static final String MAPPING_PAUSE_CLICK = "PauseMenuClick";

    /** Title text displayed above the buttons. */
    public static final String TITLE_TEXT = "Paused";

    /** Button labels. */
    public static final String BUTTON_RESUME = "Resume";
    public static final String BUTTON_QUIT_MENU = "Quit to Main Menu";
    public static final String BUTTON_QUIT_DESKTOP = "Quit to Desktop";

    /** Button dimensions in pixels. */
    public static final float BUTTON_WIDTH = 250f;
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
    private MenuButton resumeButton;
    private MenuButton quitMenuButton;
    private MenuButton quitDesktopButton;

    // -- Input listeners --
    private ActionListener escListener;
    private ActionListener clickListener;

    // -- UI visibility state --
    private boolean uiAttached;

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application application) {
        LOG.info("Initializing PauseMenuState");

        this.app = (SimpleApplication) application;
        this.guiNode = app.getGuiNode();
        this.inputManager = application.getInputManager();
        this.settings = application.getContext().getSettings();
        this.uiAttached = false;

        // Container node for all pause menu UI elements
        menuNode = new Node("PauseMenuNode");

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

        float resumeY = menuBlockTop - BUTTON_HEIGHT;
        resumeButton = new MenuButton(BUTTON_RESUME, buttonX, resumeY,
                BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        resumeButton.attachTo(menuNode);

        float quitMenuY = resumeY - BUTTON_GAP - BUTTON_HEIGHT;
        quitMenuButton = new MenuButton(BUTTON_QUIT_MENU, buttonX, quitMenuY,
                BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        quitMenuButton.attachTo(menuNode);

        float quitDesktopY = quitMenuY - BUTTON_GAP - BUTTON_HEIGHT;
        quitDesktopButton = new MenuButton(BUTTON_QUIT_DESKTOP, buttonX, quitDesktopY,
                BUTTON_WIDTH, BUTTON_HEIGHT, application.getAssetManager());
        quitDesktopButton.attachTo(menuNode);

        // -- ESC key listener --
        inputManager.addMapping(MAPPING_PAUSE_ESC,
                new KeyTrigger(KeyInput.KEY_ESCAPE));

        escListener = (name, isPressed, tpf) -> {
            if (!isPressed) {
                return;
            }
            onEscPressed();
        };
        inputManager.addListener(escListener, MAPPING_PAUSE_ESC);

        // -- Mouse click listener --
        inputManager.addMapping(MAPPING_PAUSE_CLICK,
                new MouseButtonTrigger(MouseInput.BUTTON_LEFT));

        clickListener = (name, isPressed, tpf) -> {
            if (!isPressed || !uiAttached) {
                return;
            }
            Vector2f cursor = inputManager.getCursorPosition();
            float cx = cursor.x;
            float cy = cursor.y;

            if (resumeButton.isClicked(cx, cy)) {
                onResumeClicked();
            } else if (quitMenuButton.isClicked(cx, cy)) {
                onQuitToMenuClicked();
            } else if (quitDesktopButton.isClicked(cx, cy)) {
                onQuitToDesktopClicked();
            }
        };
        inputManager.addListener(clickListener, MAPPING_PAUSE_CLICK);

        LOG.info("PauseMenuState initialization complete");
    }

    @Override
    protected void cleanup(Application application) {
        LOG.info("Cleaning up PauseMenuState");

        // Deregister input listeners and mappings
        if (inputManager != null) {
            inputManager.removeListener(escListener);
            inputManager.removeListener(clickListener);
            if (inputManager.hasMapping(MAPPING_PAUSE_ESC)) {
                inputManager.deleteMapping(MAPPING_PAUSE_ESC);
            }
            if (inputManager.hasMapping(MAPPING_PAUSE_CLICK)) {
                inputManager.deleteMapping(MAPPING_PAUSE_CLICK);
            }
        }

        // Remove all UI elements from guiNode
        menuNode.removeFromParent();
        menuNode.detachAllChildren();

        titleText = null;
        resumeButton = null;
        quitMenuButton = null;
        quitDesktopButton = null;
        menuNode = null;
        escListener = null;
        clickListener = null;
        uiAttached = false;

        LOG.info("PauseMenuState cleanup complete");
    }

    @Override
    protected void onEnable() {
        // PauseMenuState is always enabled — UI visibility is managed
        // by showPauseMenu() / hidePauseMenu() based on GameState.
        LOG.fine("PauseMenuState enabled");
    }

    @Override
    protected void onDisable() {
        LOG.fine("PauseMenuState disabled");
        hidePauseMenu();
    }

    @Override
    public void update(float tpf) {
        if (!isEnabled() || !uiAttached) {
            return;
        }

        // Update hover effects for all buttons
        Vector2f cursor = inputManager.getCursorPosition();
        float cx = cursor.x;
        float cy = cursor.y;

        resumeButton.updateHover(cx, cy);
        quitMenuButton.updateHover(cx, cy);
        quitDesktopButton.updateHover(cx, cy);
    }

    // ------------------------------------------------------------------ //
    //  ESC key handler
    // ------------------------------------------------------------------ //

    /**
     * Handles ESC key press. Toggles between PLAYING and PAUSED states
     * via GameManager. Ignores ESC in MAIN_MENU and DEAD states.
     */
    private void onEscPressed() {
        GameManager gameManager = getState(GameManager.class);
        if (gameManager == null) {
            return;
        }

        GameState current = gameManager.getCurrentState();
        if (current == GameState.PLAYING) {
            LOG.info("ESC pressed during PLAYING — requesting PAUSED");
            gameManager.requestState(GameState.PAUSED);
            showPauseMenu();
        } else if (current == GameState.PAUSED) {
            LOG.info("ESC pressed during PAUSED — requesting PLAYING");
            gameManager.requestState(GameState.PLAYING);
            hidePauseMenu();
        }
        // MAIN_MENU, DEAD: ESC is ignored
    }

    // ------------------------------------------------------------------ //
    //  UI visibility management
    // ------------------------------------------------------------------ //

    /**
     * Shows the pause menu by attaching the menu node to the guiNode.
     */
    private void showPauseMenu() {
        if (!uiAttached) {
            guiNode.attachChild(menuNode);
            uiAttached = true;
            LOG.fine("Pause menu UI attached to guiNode");
        }
    }

    /**
     * Hides the pause menu by detaching the menu node from the guiNode.
     */
    private void hidePauseMenu() {
        if (uiAttached) {
            menuNode.removeFromParent();
            uiAttached = false;
            LOG.fine("Pause menu UI detached from guiNode");
        }
    }

    // ------------------------------------------------------------------ //
    //  Button handlers
    // ------------------------------------------------------------------ //

    private void onResumeClicked() {
        LOG.info("Resume button clicked — requesting PLAYING");
        GameManager gameManager = getState(GameManager.class);
        if (gameManager != null) {
            gameManager.requestState(GameState.PLAYING);
            hidePauseMenu();
        }
    }

    private void onQuitToMenuClicked() {
        LOG.info("Quit to Main Menu button clicked — returning to main menu");
        GameManager gameManager = getState(GameManager.class);
        if (gameManager != null) {
            hidePauseMenu();
            gameManager.returnToMainMenu();
        }
    }

    private void onQuitToDesktopClicked() {
        LOG.info("Quit to Desktop button clicked — stopping application");
        app.stop();
    }

    // ------------------------------------------------------------------ //
    //  Accessors (for testing)
    // ------------------------------------------------------------------ //

    /**
     * Returns the resume button.
     *
     * @return the Resume MenuButton
     */
    public MenuButton getResumeButton() {
        return resumeButton;
    }

    /**
     * Returns the Quit to Main Menu button.
     *
     * @return the Quit to Main Menu MenuButton
     */
    public MenuButton getQuitMenuButton() {
        return quitMenuButton;
    }

    /**
     * Returns the Quit to Desktop button.
     *
     * @return the Quit to Desktop MenuButton
     */
    public MenuButton getQuitDesktopButton() {
        return quitDesktopButton;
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
     * Returns whether the pause menu UI is currently attached to the guiNode.
     *
     * @return true if the pause menu is visible
     */
    public boolean isUiAttached() {
        return uiAttached;
    }
}
