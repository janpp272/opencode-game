package com.fps.hud;

import com.fps.weapon.Weapon;
import com.fps.weapon.WeaponState;
import com.jme3.app.Application;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.BaseAppState;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.system.AppSettings;

import java.util.logging.Logger;

/**
 * HUD overlay AppState that displays crosshair, ammo counter, reload indicator,
 * and low-ammo warning. Pure read-only consumer of WeaponState.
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
 *   <li>REQ-008-07: Reload indicator during reload</li>
 *   <li>REQ-008-08: Registered last in Main</li>
 *   <li>REQ-008-09: Read-only consumer</li>
 *   <li>REQ-008-10: No external UI framework</li>
 *   <li>REQ-008-11: Cleanup removes all HUD elements</li>
 *   <li>REQ-008-13: Low-ammo warning color</li>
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

    // -- Runtime references --
    private Node guiNode;
    private AppSettings settings;

    // -- HUD elements --
    private BitmapText crosshair;
    private BitmapText ammoCounter;
    private BitmapText reloadIndicator;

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

        LOG.info("HudState initialization complete");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up HudState");
        crosshair.removeFromParent();
        ammoCounter.removeFromParent();
        reloadIndicator.removeFromParent();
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
    }
}
