package com.fps.inventory;

/**
 * Represents an item that can be held in the inventory.
 * <p>
 * This is an interface (not abstract class) per SA guidance (ADR-005) so that
 * weapons can extend an abstract {@code Weapon} class while also implementing
 * {@code Item} — avoiding the single-inheritance constraint.
 * <p>
 * Pure Java — no jME dependencies.
 */
public interface Item {

    /**
     * Returns the display name of this item.
     *
     * @return the item name, never {@code null}
     */
    String getName();

    /**
     * Returns the type/category of this item.
     *
     * @return the item type, never {@code null}
     */
    ItemType getType();
}
