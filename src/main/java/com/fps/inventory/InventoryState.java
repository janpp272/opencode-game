package com.fps.inventory;

import com.fps.weapon.Handgun;
import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;

import java.util.logging.Logger;

/**
 * AppState that manages the 9-slot hotbar inventory and all hotbar input.
 *
 * <p>On initialization, creates an {@link Inventory} with a {@link Handgun} in
 * slot 0 and all other slots empty. The active slot starts at 0.
 *
 * <p>Owns all hotbar input mappings: number keys 1–9 for direct slot selection,
 * and mouse scroll wheel for cycling forward/backward through slots.
 *
 * <p>Exposes {@link #getInventory()} so that other AppStates (WeaponState,
 * HudState) can read inventory state.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-006-04: InventoryState wraps Inventory data model</li>
 *   <li>REQ-006-05: Number keys 1–9 set active slot</li>
 *   <li>REQ-006-06: Scroll wheel cycles active slot</li>
 *   <li>REQ-006-07: Player spawns with handgun in slot 0</li>
 *   <li>REQ-006-08: Registered in Main.java in correct order</li>
 *   <li>REQ-006-09: Cleanup removes all hotbar input mappings</li>
 * </ul>
 */
public class InventoryState extends BaseAppState
        implements ActionListener, AnalogListener {

    private static final Logger LOG = Logger.getLogger(InventoryState.class.getName());

    // ------------------------------------------------------------------ //
    //  Input mapping name constants
    // ------------------------------------------------------------------ //

    /** Mapping name for hotbar slot 1 (key 1 → slot index 0). */
    public static final String MAPPING_SLOT_1 = "InventorySlot1";
    /** Mapping name for hotbar slot 2 (key 2 → slot index 1). */
    public static final String MAPPING_SLOT_2 = "InventorySlot2";
    /** Mapping name for hotbar slot 3 (key 3 → slot index 2). */
    public static final String MAPPING_SLOT_3 = "InventorySlot3";
    /** Mapping name for hotbar slot 4 (key 4 → slot index 3). */
    public static final String MAPPING_SLOT_4 = "InventorySlot4";
    /** Mapping name for hotbar slot 5 (key 5 → slot index 4). */
    public static final String MAPPING_SLOT_5 = "InventorySlot5";
    /** Mapping name for hotbar slot 6 (key 6 → slot index 5). */
    public static final String MAPPING_SLOT_6 = "InventorySlot6";
    /** Mapping name for hotbar slot 7 (key 7 → slot index 6). */
    public static final String MAPPING_SLOT_7 = "InventorySlot7";
    /** Mapping name for hotbar slot 8 (key 8 → slot index 7). */
    public static final String MAPPING_SLOT_8 = "InventorySlot8";
    /** Mapping name for hotbar slot 9 (key 9 → slot index 8). */
    public static final String MAPPING_SLOT_9 = "InventorySlot9";

    /** Mapping name for scroll wheel up (cycle active slot forward). */
    public static final String MAPPING_SCROLL_UP = "InventoryScrollUp";
    /** Mapping name for scroll wheel down (cycle active slot backward). */
    public static final String MAPPING_SCROLL_DOWN = "InventoryScrollDown";

    /** All inventory mapping names for bulk registration/cleanup. */
    public static final String[] INVENTORY_MAPPINGS = {
            MAPPING_SLOT_1, MAPPING_SLOT_2, MAPPING_SLOT_3,
            MAPPING_SLOT_4, MAPPING_SLOT_5, MAPPING_SLOT_6,
            MAPPING_SLOT_7, MAPPING_SLOT_8, MAPPING_SLOT_9,
            MAPPING_SCROLL_UP, MAPPING_SCROLL_DOWN
    };

    // ------------------------------------------------------------------ //
    //  Slot mapping names array (indexed 0–8 for lookup by key press)
    // ------------------------------------------------------------------ //

    private static final String[] SLOT_MAPPINGS = {
            MAPPING_SLOT_1, MAPPING_SLOT_2, MAPPING_SLOT_3,
            MAPPING_SLOT_4, MAPPING_SLOT_5, MAPPING_SLOT_6,
            MAPPING_SLOT_7, MAPPING_SLOT_8, MAPPING_SLOT_9
    };

    /** Key codes for keys 1–9, indexed 0–8. */
    private static final int[] SLOT_KEY_CODES = {
            KeyInput.KEY_1, KeyInput.KEY_2, KeyInput.KEY_3,
            KeyInput.KEY_4, KeyInput.KEY_5, KeyInput.KEY_6,
            KeyInput.KEY_7, KeyInput.KEY_8, KeyInput.KEY_9
    };

    // ------------------------------------------------------------------ //
    //  Instance state
    // ------------------------------------------------------------------ //

    private Inventory inventory;

    // ------------------------------------------------------------------ //
    //  Public API
    // ------------------------------------------------------------------ //

    /**
     * Returns the inventory managed by this AppState.
     *
     * @return the inventory instance, or {@code null} if not yet initialized
     */
    public Inventory getInventory() {
        return inventory;
    }

    // ------------------------------------------------------------------ //
    //  BaseAppState lifecycle
    // ------------------------------------------------------------------ //

    @Override
    protected void initialize(Application app) {
        LOG.info("Initializing InventoryState");

        // Create inventory with handgun in slot 0
        inventory = new Inventory();
        inventory.setItem(0, new Handgun());
        inventory.setActiveSlot(0);

        // Register input mappings
        InputManager inputManager = app.getInputManager();

        // Number keys 1–9 → slots 0–8
        for (int i = 0; i < Inventory.SLOT_COUNT; i++) {
            inputManager.addMapping(SLOT_MAPPINGS[i],
                    new KeyTrigger(SLOT_KEY_CODES[i]));
        }

        // Scroll wheel
        inputManager.addMapping(MAPPING_SCROLL_UP,
                new MouseAxisTrigger(MouseInput.AXIS_WHEEL, false));
        inputManager.addMapping(MAPPING_SCROLL_DOWN,
                new MouseAxisTrigger(MouseInput.AXIS_WHEEL, true));

        // Register listeners
        inputManager.addListener(this, SLOT_MAPPINGS);
        inputManager.addListener((AnalogListener) this,
                MAPPING_SCROLL_UP, MAPPING_SCROLL_DOWN);

        LOG.info("InventoryState initialized — Handgun in slot 0, active slot 0");
    }

    @Override
    protected void cleanup(Application app) {
        LOG.info("Cleaning up InventoryState — removing input mappings");

        InputManager inputManager = app.getInputManager();
        for (String mapping : INVENTORY_MAPPINGS) {
            if (inputManager.hasMapping(mapping)) {
                inputManager.deleteMapping(mapping);
            }
        }

        LOG.info("InventoryState cleanup complete");
    }

    @Override
    protected void onEnable() {
        // No action needed.
    }

    @Override
    protected void onDisable() {
        // No action needed.
    }

    // ------------------------------------------------------------------ //
    //  ActionListener — number key presses
    // ------------------------------------------------------------------ //

    @Override
    public void onAction(String name, boolean isPressed, float tpf) {
        if (!isPressed) {
            return; // Only react on key press, not release
        }

        for (int i = 0; i < SLOT_MAPPINGS.length; i++) {
            if (name.equals(SLOT_MAPPINGS[i])) {
                inventory.setActiveSlot(i);
                Item activeItem = inventory.getActiveItem();
                LOG.info("Active slot set to " + i
                        + " [" + (activeItem != null ? activeItem.getName() : "empty") + "]");
                return;
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  AnalogListener — scroll wheel
    // ------------------------------------------------------------------ //

    @Override
    public void onAnalog(String name, float value, float tpf) {
        int currentSlot = inventory.getActiveSlot();
        int newSlot;

        if (MAPPING_SCROLL_UP.equals(name)) {
            // Cycle forward: 0→1→2→...→8→0
            newSlot = (currentSlot + 1) % Inventory.SLOT_COUNT;
        } else if (MAPPING_SCROLL_DOWN.equals(name)) {
            // Cycle backward: 0→8→7→...→1→0
            newSlot = (currentSlot - 1 + Inventory.SLOT_COUNT) % Inventory.SLOT_COUNT;
        } else {
            return;
        }

        inventory.setActiveSlot(newSlot);
        Item activeItem = inventory.getActiveItem();
        LOG.info("Scroll slot to " + newSlot
                + " [" + (activeItem != null ? activeItem.getName() : "empty") + "]");
    }
}
