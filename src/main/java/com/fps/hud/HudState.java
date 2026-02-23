package com.fps.hud;

import com.fps.inventory.Inventory;
import com.fps.inventory.InventoryState;
import com.fps.inventory.Item;
import com.fps.player.PlayerHealthState;
import com.fps.weapon.Weapon;
import com.fps.weapon.WeaponState;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Quad;
import com.jme3.system.AppSettings;

import java.util.logging.Logger;

/**
 * HUD overlay AppState that displays crosshair, ammo counter, reload indicator,
 * low-ammo warning, health display, and death screen. Pure read-only consumer
 * of WeaponState, InventoryState, and PlayerHealthState.
 *
 * <p>All elements are BitmapText attached to the guiNode. No external
 * UI framework — pure jME BitmapText only.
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

    // -- Runtime references --
    private Node guiNode;
    private AppSettings settings;

    // -- HUD elements --
    private BitmapText crosshair;
    private BitmapText ammoCounter;
    private BitmapText reloadIndicator;
    private BitmapText healthText;
    private BitmapText deathMessage;

    // -- Hotbar elements --
    private Geometry[] slotBackgrounds;
    private BitmapText[] slotNumbers;
    private BitmapText[] slotItemNames;
    private Material[] slotMaterials;

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing HudState");

        SimpleApplication simpleApp = (SimpleApplication) app;
        guiNode = simpleApp.getGuiNode();
        settings = app.getContext().getSettings();

        BitmapFont guiFont = app.getAssetManager().loadFont("Interface/Fonts/Default.fnt");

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
            Material mat = new Material(app.getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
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
    protected void cleanup(Application app) {
        LOG.info("Cleaning up HudState");
        crosshair.removeFromParent();
        ammoCounter.removeFromParent();
        reloadIndicator.removeFromParent();
        healthText.removeFromParent();
        deathMessage.removeFromParent();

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
        slotBackgrounds = null;
        slotNumbers = null;
        slotItemNames = null;
        slotMaterials = null;

        LOG.info("HudState cleanup complete");
    }

    @Override
    protected void onEnable() {
        // No action needed.
    }

    @Override
    protected void onDisable() {
        // No action needed.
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
}
