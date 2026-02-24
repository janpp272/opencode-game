package com.fps.hud;

import com.fps.core.GameManager;
import com.fps.core.GameState;
import com.fps.inventory.Inventory;
import com.fps.inventory.InventoryState;
import com.fps.inventory.Item;
import com.fps.menu.MenuButton;
import com.fps.player.PlayerHealthState;
import com.fps.weapon.Weapon;
import com.fps.weapon.WeaponState;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.input.InputManager;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Quad;
import com.jme3.system.AppSettings;

import java.util.logging.Logger;

/**
 * HUD overlay AppState that displays crosshair, ammo counter, reload indicator,
 * low-ammo warning, health display, death screen, and death screen buttons.
 * Pure read-only consumer of WeaponState, InventoryState, and PlayerHealthState.
 *
 * <p>All elements are BitmapText attached to the guiNode. No external
 * UI framework — pure jME BitmapText only.
 *
 * <p>When the player dies, HudState is disabled by the game coordinator as
 * part of the DEAD state transition. The {@code onDisable()} method detects
 * the DEAD state and makes the death overlay visible (death message and three
 * buttons: Restart, Return to Main Menu, Quit to Desktop). A mouse click
 * listener registered in {@code initialize()} handles button clicks only
 * when the player is dead. Hover effects are updated within the click
 * listener since {@code update()} does not run when the state is disabled.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-008-01: HudState AppState in com.fps.hud</li>
 *   <li>REQ-008-02: Crosshair at screen center</li>
 *   <li>REQ-008-03: Ammo counter (magazine / reserve)</li>
 *   <li>REQ-008-04: Placeholder when no weapon active</li>
 *   <li>REQ-008-05: 9-slot hotbar display with slot numbers and item names</li>
 *   <li>REQ-008-06: Active slot highlight</li>
 *   <li>REQ-008-07: Reload indicator during reload</li>
 *   <li>REQ-008-08: Registered last in Main</li>
 *   <li>REQ-008-09: Read-only consumer</li>
 *   <li>REQ-008-10: No external UI framework</li>
 *   <li>REQ-008-11: Cleanup removes all HUD elements</li>
 *   <li>REQ-008-12: Distinct positioning to avoid overlapping</li>
 *   <li>REQ-008-13: Low-ammo warning color</li>
 *   <li>REQ-013-16: Health display from PlayerHealthState</li>
 *   <li>REQ-013-17: Death screen when player dies</li>
 *   <li>REQ-015-20: Restart button on death screen</li>
 *   <li>REQ-015-21: Return to Main Menu button on death screen</li>
 *   <li>REQ-015-22: Quit to Desktop button on death screen</li>
 *   <li>REQ-015-23: Death screen buttons visible only when dead</li>
 * </ul>
 */
public class HudState extends BaseAppState {

    private static final Logger LOG = Logger.getLogger(HudState.class.getName());

    /** Ammo threshold at or below which the low-ammo warning color is shown. */
    public static final int LOW_AMMO_THRESHOLD = 3;

    /** Normal ammo counter color. */
    public static final ColorRGBA AMMO_COLOR_NORMAL = ColorRGBA.White;

    /** Low-ammo warning color. */
    public static final ColorRGBA AMMO_COLOR_LOW = ColorRGBA.Red;

    /** Reload indicator text. */
    public static final String RELOAD_TEXT = "RELOADING...";

    /** Placeholder text when no weapon is active. */
    public static final String NO_WEAPON_TEXT = "-- / --";

    /** Crosshair symbol. */
    public static final String CROSSHAIR_TEXT = "+";

    /** Death message text displayed when the player dies. */
    public static final String DEATH_MESSAGE_TEXT = "You Died";

    /** Health display prefix. */
    public static final String HEALTH_PREFIX = "HP: ";

    /** Death message color. */
    public static final ColorRGBA DEATH_MESSAGE_COLOR = ColorRGBA.Red;

    /** Number of hotbar slots. */
    public static final int SLOT_COUNT = 9;

    /** Width of each hotbar slot in pixels. */
    public static final float SLOT_WIDTH = 50f;

    /** Height of each hotbar slot in pixels. */
    public static final float SLOT_HEIGHT = 50f;

    /** Gap between hotbar slots in pixels. */
    public static final float SLOT_GAP = 4f;

    /** Background color for active hotbar slot. */
    public static final ColorRGBA SLOT_COLOR_ACTIVE = new ColorRGBA(1f, 1f, 0.3f, 0.6f);

    /** Background color for inactive hotbar slots. */
    public static final ColorRGBA SLOT_COLOR_INACTIVE = new ColorRGBA(0.2f, 0.2f, 0.2f, 0.5f);

    /** Input mapping name for the death screen mouse click. */
    public static final String MAPPING_DEATH_CLICK = "DeathScreenClick";

    /** Death screen button labels. */
    public static final String BUTTON_RESTART = "Restart";
    public static final String BUTTON_RETURN_MENU = "Return to Main Menu";
    public static final String BUTTON_QUIT_DESKTOP = "Quit to Desktop";

    /** Death screen button dimensions in pixels. */
    public static final float DEATH_BUTTON_WIDTH = 250f;
    public static final float DEATH_BUTTON_HEIGHT = 50f;

    /** Vertical gap between death screen buttons in pixels. */
    public static final float DEATH_BUTTON_GAP = 20f;

    // -- Runtime references --
    private SimpleApplication app;
    private Node guiNode;
    private InputManager inputManager;
    private AppSettings settings;

    // -- HUD elements --
    private BitmapText crosshair;
    private BitmapText ammoCounter;
    private BitmapText reloadIndicator;
    private BitmapText healthText;
    private BitmapText deathMessage;

    // -- Death screen buttons --
    private MenuButton restartButton;
    private MenuButton returnMenuButton;
    private MenuButton quitDesktopButton;
    private ActionListener deathClickListener;
    private boolean deathButtonsVisible;

    // -- Hotbar elements --
    private Geometry[] slotBackgrounds;
    private BitmapText[] slotNumbers;
    private BitmapText[] slotItemNames;
    private Material[] slotMaterials;

    @Override
    protected void initialize(Application application) {
        LOG.info("Initializing HudState");

        this.app = (SimpleApplication) application;
        guiNode = app.getGuiNode();
        inputManager = application.getInputManager();
        settings = application.getContext().getSettings();
        deathButtonsVisible = false;

        BitmapFont guiFont = application.getAssetManager()
                .loadFont("Interface/Fonts/Default.fnt");

        // -- Crosshair --
        crosshair = new BitmapText(guiFont);
        crosshair.setText(CROSSHAIR_TEXT);
        crosshair.setSize(guiFont.getCharSet().getRenderedSize());
        crosshair.setColor(ColorRGBA.White);
        float crosshairX = settings.getWidth() / 2f - crosshair.getLineWidth() / 2f;
        float crosshairY = settings.getHeight() / 2f + crosshair.getLineHeight() / 2f;
        crosshair.setLocalTranslation(crosshairX, crosshairY, 0);
        guiNode.attachChild(crosshair);

        // -- Ammo counter (lower-right) --
        ammoCounter = new BitmapText(guiFont);
        ammoCounter.setText(NO_WEAPON_TEXT);
        ammoCounter.setSize(guiFont.getCharSet().getRenderedSize());
        ammoCounter.setColor(AMMO_COLOR_NORMAL);
        float ammoX = settings.getWidth() - 150f;
        float ammoY = 50f;
        ammoCounter.setLocalTranslation(ammoX, ammoY, 0);
        guiNode.attachChild(ammoCounter);

        // -- Reload indicator (above ammo counter) --
        reloadIndicator = new BitmapText(guiFont);
        reloadIndicator.setText(RELOAD_TEXT);
        reloadIndicator.setSize(guiFont.getCharSet().getRenderedSize());
        reloadIndicator.setColor(ColorRGBA.Yellow);
        reloadIndicator.setLocalTranslation(ammoX, ammoY + 30f, 0);
        reloadIndicator.setCullHint(Spatial.CullHint.Always); // Hidden initially
        guiNode.attachChild(reloadIndicator);

        // -- Health display (lower-left) --
        healthText = new BitmapText(guiFont);
        healthText.setText(HEALTH_PREFIX + PlayerHealthState.MAX_HEALTH);
        healthText.setSize(guiFont.getCharSet().getRenderedSize());
        healthText.setColor(ColorRGBA.White);
        healthText.setLocalTranslation(20f, 50f, 2);
        guiNode.attachChild(healthText);

        // -- Death message (centered, large, red, initially hidden) --
        deathMessage = new BitmapText(guiFont);
        deathMessage.setText(DEATH_MESSAGE_TEXT);
        deathMessage.setSize(guiFont.getCharSet().getRenderedSize() * 3f);
        deathMessage.setColor(DEATH_MESSAGE_COLOR);
        float deathX = settings.getWidth() / 2f - deathMessage.getLineWidth() / 2f;
        float deathY = settings.getHeight() / 2f + deathMessage.getLineHeight() / 2f;
        deathMessage.setLocalTranslation(deathX, deathY, 3);
        deathMessage.setCullHint(Spatial.CullHint.Always); // Hidden initially
        guiNode.attachChild(deathMessage);

        // -- Death screen buttons (below "You Died" text, centered, initially hidden) --
        float buttonX = settings.getWidth() / 2f - DEATH_BUTTON_WIDTH / 2f;
        float buttonTopY = deathY - deathMessage.getLineHeight() - DEATH_BUTTON_GAP;

        float restartY = buttonTopY - DEATH_BUTTON_HEIGHT;
        restartButton = new MenuButton(BUTTON_RESTART, buttonX, restartY,
                DEATH_BUTTON_WIDTH, DEATH_BUTTON_HEIGHT, application.getAssetManager());
        restartButton.getNode().setCullHint(Spatial.CullHint.Always);
        restartButton.attachTo(guiNode);

        float returnMenuY = restartY - DEATH_BUTTON_GAP - DEATH_BUTTON_HEIGHT;
        returnMenuButton = new MenuButton(BUTTON_RETURN_MENU, buttonX, returnMenuY,
                DEATH_BUTTON_WIDTH, DEATH_BUTTON_HEIGHT, application.getAssetManager());
        returnMenuButton.getNode().setCullHint(Spatial.CullHint.Always);
        returnMenuButton.attachTo(guiNode);

        float quitDesktopY = returnMenuY - DEATH_BUTTON_GAP - DEATH_BUTTON_HEIGHT;
        quitDesktopButton = new MenuButton(BUTTON_QUIT_DESKTOP, buttonX, quitDesktopY,
                DEATH_BUTTON_WIDTH, DEATH_BUTTON_HEIGHT, application.getAssetManager());
        quitDesktopButton.getNode().setCullHint(Spatial.CullHint.Always);
        quitDesktopButton.attachTo(guiNode);

        // -- Mouse click listener for death screen buttons --
        inputManager.addMapping(MAPPING_DEATH_CLICK,
                new MouseButtonTrigger(MouseInput.BUTTON_LEFT));

        deathClickListener = (name, isPressed, tpf) -> {
            if (!isPressed || !deathButtonsVisible) {
                return;
            }
            Vector2f cursor = inputManager.getCursorPosition();
            float cx = cursor.x;
            float cy = cursor.y;

            // Update hover effects on click (since update() does not run when disabled)
            restartButton.updateHover(cx, cy);
            returnMenuButton.updateHover(cx, cy);
            quitDesktopButton.updateHover(cx, cy);

            if (restartButton.isClicked(cx, cy)) {
                onRestartClicked();
            } else if (returnMenuButton.isClicked(cx, cy)) {
                onReturnToMenuClicked();
            } else if (quitDesktopButton.isClicked(cx, cy)) {
                onQuitToDesktopClicked();
            }
        };
        inputManager.addListener(deathClickListener, MAPPING_DEATH_CLICK);

        // -- Hotbar (bottom-center, 9 slots) --
        float totalWidth = SLOT_COUNT * SLOT_WIDTH + (SLOT_COUNT - 1) * SLOT_GAP;
        float startX = settings.getWidth() / 2f - totalWidth / 2f;
        float startY = SLOT_HEIGHT + 10f; // 10px padding from bottom

        slotBackgrounds = new Geometry[SLOT_COUNT];
        slotNumbers = new BitmapText[SLOT_COUNT];
        slotItemNames = new BitmapText[SLOT_COUNT];
        slotMaterials = new Material[SLOT_COUNT];

        for (int i = 0; i < SLOT_COUNT; i++) {
            float slotX = startX + i * (SLOT_WIDTH + SLOT_GAP);

            // Slot background quad
            Quad quad = new Quad(SLOT_WIDTH, SLOT_HEIGHT);
            Geometry bg = new Geometry("HotbarSlot" + i, quad);
            Material mat = new Material(application.getAssetManager(),
                    "Common/MatDefs/Misc/Unshaded.j3md");
            mat.setColor("Color", SLOT_COLOR_INACTIVE);
            bg.setMaterial(mat);
            bg.setLocalTranslation(slotX, startY - SLOT_HEIGHT, 1);
            guiNode.attachChild(bg);
            slotBackgrounds[i] = bg;
            slotMaterials[i] = mat;

            // Slot number label (top-left corner of slot)
            BitmapText numberLabel = new BitmapText(guiFont);
            numberLabel.setText(String.valueOf(i + 1));
            numberLabel.setSize(guiFont.getCharSet().getRenderedSize() * 0.8f);
            numberLabel.setColor(ColorRGBA.White);
            numberLabel.setLocalTranslation(slotX + 2f, startY - 2f, 2);
            guiNode.attachChild(numberLabel);
            slotNumbers[i] = numberLabel;

            // Slot item name label (center of slot)
            BitmapText nameLabel = new BitmapText(guiFont);
            nameLabel.setText("");
            nameLabel.setSize(guiFont.getCharSet().getRenderedSize() * 0.6f);
            nameLabel.setColor(ColorRGBA.White);
            nameLabel.setLocalTranslation(slotX + 2f, startY - SLOT_HEIGHT + 20f, 2);
            guiNode.attachChild(nameLabel);
            slotItemNames[i] = nameLabel;
        }

        LOG.info("HudState initialization complete");
    }

    @Override
    protected void cleanup(Application application) {
        LOG.info("Cleaning up HudState");
        crosshair.removeFromParent();
        ammoCounter.removeFromParent();
        reloadIndicator.removeFromParent();
        healthText.removeFromParent();
        deathMessage.removeFromParent();

        // Cleanup death screen buttons
        restartButton.detachFromParent();
        returnMenuButton.detachFromParent();
        quitDesktopButton.detachFromParent();

        // Deregister death screen click listener and mapping
        if (inputManager != null) {
            inputManager.removeListener(deathClickListener);
            if (inputManager.hasMapping(MAPPING_DEATH_CLICK)) {
                inputManager.deleteMapping(MAPPING_DEATH_CLICK);
            }
        }

        // Cleanup hotbar elements
        for (int i = 0; i < SLOT_COUNT; i++) {
            slotBackgrounds[i].removeFromParent();
            slotNumbers[i].removeFromParent();
            slotItemNames[i].removeFromParent();
        }

        crosshair = null;
        ammoCounter = null;
        reloadIndicator = null;
        healthText = null;
        deathMessage = null;
        restartButton = null;
        returnMenuButton = null;
        quitDesktopButton = null;
        deathClickListener = null;
        deathButtonsVisible = false;
        slotBackgrounds = null;
        slotNumbers = null;
        slotItemNames = null;
        slotMaterials = null;

        LOG.info("HudState cleanup complete");
    }

    @Override
    protected void onEnable() {
        // Hide death screen buttons when re-enabled (game restarted)
        hideDeathButtons();
    }

    @Override
    protected void onDisable() {
        // When HudState is disabled due to the DEAD state, show the death
        // overlay (message and buttons). In other states (PAUSED, MAIN_MENU),
        // the death screen remains hidden.
        GameManager gameManager = getState(GameManager.class);
        if (gameManager != null && gameManager.getCurrentState() == GameState.DEAD) {
            showDeathButtons();
        }
    }

    @Override
    public void update(float tpf) {
        if (!isEnabled()) {
            return;
        }

        // -- Update health display and death screen --
        PlayerHealthState playerHealthState = getState(PlayerHealthState.class);
        if (playerHealthState != null) {
            healthText.setText(HEALTH_PREFIX + playerHealthState.getHealth());

            if (!playerHealthState.isAlive()) {
                deathMessage.setCullHint(Spatial.CullHint.Inherit);
            }
        }

        // -- Update hover effects for death buttons when visible --
        if (deathButtonsVisible) {
            Vector2f cursor = inputManager.getCursorPosition();
            float cx = cursor.x;
            float cy = cursor.y;
            restartButton.updateHover(cx, cy);
            returnMenuButton.updateHover(cx, cy);
            quitDesktopButton.updateHover(cx, cy);
        }

        WeaponState weaponState = getState(WeaponState.class);
        Weapon weapon = (weaponState != null) ? weaponState.getActiveWeapon() : null;

        if (weapon != null) {
            // Update ammo counter
            int mag = weapon.getMagazineAmmo();
            int reserve = weapon.getReserveAmmo();
            ammoCounter.setText(mag + " / " + reserve);

            // Low-ammo warning color
            if (mag <= LOW_AMMO_THRESHOLD) {
                ammoCounter.setColor(AMMO_COLOR_LOW);
            } else {
                ammoCounter.setColor(AMMO_COLOR_NORMAL);
            }

            // Reload indicator
            if (weapon.isReloading()) {
                reloadIndicator.setCullHint(Spatial.CullHint.Inherit);
            } else {
                reloadIndicator.setCullHint(Spatial.CullHint.Always);
            }
        } else {
            // No weapon active — placeholder
            ammoCounter.setText(NO_WEAPON_TEXT);
            ammoCounter.setColor(AMMO_COLOR_NORMAL);
            reloadIndicator.setCullHint(Spatial.CullHint.Always);
        }

        // -- Update hotbar display --
        InventoryState inventoryState = getState(InventoryState.class);
        if (inventoryState != null) {
            Inventory inventory = inventoryState.getInventory();
            if (inventory != null) {
                int activeSlot = inventory.getActiveSlot();
                for (int i = 0; i < SLOT_COUNT; i++) {
                    // Update slot highlight
                    if (i == activeSlot) {
                        slotMaterials[i].setColor("Color", SLOT_COLOR_ACTIVE);
                    } else {
                        slotMaterials[i].setColor("Color", SLOT_COLOR_INACTIVE);
                    }

                    // Update item name
                    Item item = inventory.getItem(i);
                    if (item != null) {
                        slotItemNames[i].setText(item.getName());
                    } else {
                        slotItemNames[i].setText("");
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  Death screen visibility management
    // ------------------------------------------------------------------ //

    /**
     * Shows the death overlay: death message and three death screen buttons.
     * Called from {@code onDisable()} when the game transitions to the DEAD
     * state.
     */
    private void showDeathButtons() {
        deathMessage.setCullHint(Spatial.CullHint.Inherit);
        restartButton.getNode().setCullHint(Spatial.CullHint.Inherit);
        returnMenuButton.getNode().setCullHint(Spatial.CullHint.Inherit);
        quitDesktopButton.getNode().setCullHint(Spatial.CullHint.Inherit);
        deathButtonsVisible = true;
        LOG.info("Death screen buttons shown");
    }

    /**
     * Hides the death overlay: death message and three death screen buttons.
     * Called from {@code onEnable()} when the game transitions away from
     * the DEAD state (e.g., restart).
     */
    private void hideDeathButtons() {
        deathMessage.setCullHint(Spatial.CullHint.Always);
        restartButton.getNode().setCullHint(Spatial.CullHint.Always);
        returnMenuButton.getNode().setCullHint(Spatial.CullHint.Always);
        quitDesktopButton.getNode().setCullHint(Spatial.CullHint.Always);
        deathButtonsVisible = false;
        LOG.info("Death screen buttons hidden");
    }

    // ------------------------------------------------------------------ //
    //  Death screen button handlers
    // ------------------------------------------------------------------ //

    /**
     * Handles the "Restart" button click. Detaches all gameplay states
     * (returning to main menu) then immediately starts a fresh game.
     * This ensures a complete reset — fresh health, position, and enemies.
     */
    private void onRestartClicked() {
        LOG.info("Restart button clicked — resetting and starting fresh game");
        GameManager gameManager = getState(GameManager.class);
        if (gameManager != null) {
            hideDeathButtons();
            gameManager.returnToMainMenu();
            gameManager.startGame();
        }
    }

    /**
     * Handles the "Return to Main Menu" button click. Detaches all gameplay
     * states and transitions to the main menu screen.
     */
    private void onReturnToMenuClicked() {
        LOG.info("Return to Main Menu button clicked — returning to main menu");
        GameManager gameManager = getState(GameManager.class);
        if (gameManager != null) {
            hideDeathButtons();
            gameManager.returnToMainMenu();
        }
    }

    /**
     * Handles the "Quit to Desktop" button click. Stops the application.
     */
    private void onQuitToDesktopClicked() {
        LOG.info("Quit to Desktop button clicked — stopping application");
        app.stop();
    }

    // ------------------------------------------------------------------ //
    //  Accessors (for testing)
    // ------------------------------------------------------------------ //

    /**
     * Returns the restart button.
     *
     * @return the Restart MenuButton
     */
    public MenuButton getRestartButton() {
        return restartButton;
    }

    /**
     * Returns the Return to Main Menu button.
     *
     * @return the Return to Main Menu MenuButton
     */
    public MenuButton getReturnMenuButton() {
        return returnMenuButton;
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
     * Returns whether the death screen buttons are currently visible.
     *
     * @return true if death buttons are visible
     */
    public boolean isDeathButtonsVisible() {
        return deathButtonsVisible;
    }
}
