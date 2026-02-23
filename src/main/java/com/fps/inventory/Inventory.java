package com.fps.inventory;

/**
 * A 9-slot hotbar inventory with active-slot tracking.
 * <p>
 * Slots are indexed 0–8. Each slot holds an {@link Item} or {@code null}
 * (empty). The active slot determines which item the player is currently
 * using; it defaults to slot 0 on construction.
 * <p>
 * Pure Java — no jME dependencies.
 */
public class Inventory {

    /** Number of hotbar slots. */
    public static final int SLOT_COUNT = 9;

    private final Item[] slots = new Item[SLOT_COUNT];
    private int activeSlot = 0;

    /**
     * Returns the item in the given slot.
     *
     * @param slot the slot index (0–8)
     * @return the item, or {@code null} if the slot is empty
     * @throws IllegalArgumentException if {@code slot} is out of range
     */
    public Item getItem(int slot) {
        validateSlot(slot);
        return slots[slot];
    }

    /**
     * Places an item in the given slot, replacing any existing item.
     *
     * @param slot the slot index (0–8)
     * @param item the item to place, or {@code null} to clear the slot
     * @throws IllegalArgumentException if {@code slot} is out of range
     */
    public void setItem(int slot, Item item) {
        validateSlot(slot);
        slots[slot] = item;
    }

    /**
     * Returns the item in the currently active slot.
     *
     * @return the active item, or {@code null} if the active slot is empty
     */
    public Item getActiveItem() {
        return slots[activeSlot];
    }

    /**
     * Returns the index of the currently active slot.
     *
     * @return the active slot index (0–8)
     */
    public int getActiveSlot() {
        return activeSlot;
    }

    /**
     * Sets the active slot.
     *
     * @param slot the slot index (0–8)
     * @throws IllegalArgumentException if {@code slot} is out of range
     */
    public void setActiveSlot(int slot) {
        validateSlot(slot);
        this.activeSlot = slot;
    }

    private void validateSlot(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            throw new IllegalArgumentException(
                    "Slot index must be 0–" + (SLOT_COUNT - 1) + ", got: " + slot);
        }
    }
}
