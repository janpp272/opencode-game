package com.fps.inventory;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural and behavioral tests for {@link Inventory} — verifies class
 * structure, required methods, and behavioral correctness of slot management
 * and active-slot tracking. No jME runtime required.
 */
class InventoryTest {

    // ------------------------------------------------------------------ //
    //  Structural: Inventory is a public class
    // ------------------------------------------------------------------ //

    @Test
    void isAClass() {
        assertFalse(Inventory.class.isInterface(),
                "Inventory must be a class, not an interface");
        assertFalse(Inventory.class.isEnum(),
                "Inventory must be a class, not an enum");
    }

    @Test
    void isPublic() {
        assertTrue(Modifier.isPublic(Inventory.class.getModifiers()),
                "Inventory must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(Inventory.class.getModifiers()),
                "Inventory must not be abstract");
    }

    @Test
    void canBeInstantiated() {
        Inventory inv = new Inventory();
        assertNotNull(inv, "Inventory should be instantiable");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.inventory", Inventory.class.getPackageName(),
                "Inventory must be in the com.fps.inventory package");
    }

    // ------------------------------------------------------------------ //
    //  Structural: required methods exist with correct signatures
    // ------------------------------------------------------------------ //

    @Test
    void declaresGetItemMethod() throws NoSuchMethodException {
        Method method = Inventory.class.getMethod("getItem", int.class);
        assertEquals(Item.class, method.getReturnType(),
                "getItem(int) must return Item");
    }

    @Test
    void declaresSetItemMethod() throws NoSuchMethodException {
        Method method = Inventory.class.getMethod("setItem", int.class, Item.class);
        assertEquals(void.class, method.getReturnType(),
                "setItem(int, Item) must return void");
    }

    @Test
    void declaresGetActiveItemMethod() throws NoSuchMethodException {
        Method method = Inventory.class.getMethod("getActiveItem");
        assertEquals(Item.class, method.getReturnType(),
                "getActiveItem() must return Item");
        assertEquals(0, method.getParameterCount(),
                "getActiveItem() must take no parameters");
    }

    @Test
    void declaresGetActiveSlotMethod() throws NoSuchMethodException {
        Method method = Inventory.class.getMethod("getActiveSlot");
        assertEquals(int.class, method.getReturnType(),
                "getActiveSlot() must return int");
        assertEquals(0, method.getParameterCount(),
                "getActiveSlot() must take no parameters");
    }

    @Test
    void declaresSetActiveSlotMethod() throws NoSuchMethodException {
        Method method = Inventory.class.getMethod("setActiveSlot", int.class);
        assertEquals(void.class, method.getReturnType(),
                "setActiveSlot(int) must return void");
    }

    // ------------------------------------------------------------------ //
    //  Behavioral: active slot defaults to 0
    // ------------------------------------------------------------------ //

    @Test
    void activeSlotDefaultsToZero() {
        Inventory inv = new Inventory();
        assertEquals(0, inv.getActiveSlot(),
                "Active slot must default to 0 on construction");
    }

    // ------------------------------------------------------------------ //
    //  Behavioral: empty slots return null
    // ------------------------------------------------------------------ //

    @Test
    void emptySlotReturnsNull() {
        Inventory inv = new Inventory();
        for (int i = 0; i < 9; i++) {
            assertNull(inv.getItem(i),
                    "Slot " + i + " should be null when inventory is freshly created");
        }
    }

    @Test
    void activeItemIsNullWhenSlotEmpty() {
        Inventory inv = new Inventory();
        assertNull(inv.getActiveItem(),
                "getActiveItem() should return null when active slot is empty");
    }

    // ------------------------------------------------------------------ //
    //  Behavioral: set and get items
    // ------------------------------------------------------------------ //

    @Test
    void setAndGetItem() {
        Inventory inv = new Inventory();
        Item mockItem = new StubItem("TestItem", ItemType.WEAPON);

        inv.setItem(3, mockItem);
        assertSame(mockItem, inv.getItem(3),
                "getItem(3) should return the item placed in slot 3");
    }

    @Test
    void setItemToNullClearsSlot() {
        Inventory inv = new Inventory();
        Item mockItem = new StubItem("TestItem", ItemType.WEAPON);

        inv.setItem(0, mockItem);
        assertNotNull(inv.getItem(0), "Slot 0 should have an item");

        inv.setItem(0, null);
        assertNull(inv.getItem(0), "Slot 0 should be null after clearing");
    }

    @Test
    void setItemReplacesExisting() {
        Inventory inv = new Inventory();
        Item first = new StubItem("First", ItemType.WEAPON);
        Item second = new StubItem("Second", ItemType.WEAPON);

        inv.setItem(5, first);
        inv.setItem(5, second);

        assertSame(second, inv.getItem(5),
                "Setting a new item in the same slot should replace the old one");
    }

    @Test
    void slotsAreIndependent() {
        Inventory inv = new Inventory();
        Item itemA = new StubItem("A", ItemType.WEAPON);
        Item itemB = new StubItem("B", ItemType.WEAPON);

        inv.setItem(0, itemA);
        inv.setItem(8, itemB);

        assertSame(itemA, inv.getItem(0));
        assertSame(itemB, inv.getItem(8));
        assertNull(inv.getItem(4), "Untouched slot should remain null");
    }

    // ------------------------------------------------------------------ //
    //  Behavioral: active slot management
    // ------------------------------------------------------------------ //

    @Test
    void setActiveSlotChangesActiveSlot() {
        Inventory inv = new Inventory();
        inv.setActiveSlot(5);
        assertEquals(5, inv.getActiveSlot(),
                "getActiveSlot() should reflect the value set by setActiveSlot()");
    }

    @Test
    void getActiveItemReflectsActiveSlot() {
        Inventory inv = new Inventory();
        Item itemInSlot3 = new StubItem("Slot3Item", ItemType.WEAPON);
        inv.setItem(3, itemInSlot3);

        inv.setActiveSlot(3);
        assertSame(itemInSlot3, inv.getActiveItem(),
                "getActiveItem() should return the item in the active slot");
    }

    @Test
    void activeItemUpdatesWhenSlotContentsChange() {
        Inventory inv = new Inventory();
        Item item = new StubItem("DynamicItem", ItemType.WEAPON);

        inv.setActiveSlot(2);
        assertNull(inv.getActiveItem(), "Active item should be null before placing");

        inv.setItem(2, item);
        assertSame(item, inv.getActiveItem(),
                "Active item should reflect newly placed item in active slot");
    }

    @Test
    void setActiveSlotAllValidSlots() {
        Inventory inv = new Inventory();
        for (int i = 0; i < 9; i++) {
            inv.setActiveSlot(i);
            assertEquals(i, inv.getActiveSlot(),
                    "Active slot should be settable to " + i);
        }
    }

    // ------------------------------------------------------------------ //
    //  Behavioral: slot validation (0–8)
    // ------------------------------------------------------------------ //

    @Test
    void getItemThrowsForNegativeSlot() {
        Inventory inv = new Inventory();
        assertThrows(IllegalArgumentException.class, () -> inv.getItem(-1),
                "getItem(-1) should throw IllegalArgumentException");
    }

    @Test
    void getItemThrowsForSlotNine() {
        Inventory inv = new Inventory();
        assertThrows(IllegalArgumentException.class, () -> inv.getItem(9),
                "getItem(9) should throw IllegalArgumentException");
    }

    @Test
    void setItemThrowsForNegativeSlot() {
        Inventory inv = new Inventory();
        Item item = new StubItem("X", ItemType.WEAPON);
        assertThrows(IllegalArgumentException.class, () -> inv.setItem(-1, item),
                "setItem(-1, ...) should throw IllegalArgumentException");
    }

    @Test
    void setItemThrowsForSlotNine() {
        Inventory inv = new Inventory();
        Item item = new StubItem("X", ItemType.WEAPON);
        assertThrows(IllegalArgumentException.class, () -> inv.setItem(9, item),
                "setItem(9, ...) should throw IllegalArgumentException");
    }

    @Test
    void setActiveSlotThrowsForNegativeSlot() {
        Inventory inv = new Inventory();
        assertThrows(IllegalArgumentException.class, () -> inv.setActiveSlot(-1),
                "setActiveSlot(-1) should throw IllegalArgumentException");
    }

    @Test
    void setActiveSlotThrowsForSlotNine() {
        Inventory inv = new Inventory();
        assertThrows(IllegalArgumentException.class, () -> inv.setActiveSlot(9),
                "setActiveSlot(9) should throw IllegalArgumentException");
    }

    @Test
    void setActiveSlotThrowsForLargeSlot() {
        Inventory inv = new Inventory();
        assertThrows(IllegalArgumentException.class, () -> inv.setActiveSlot(100),
                "setActiveSlot(100) should throw IllegalArgumentException");
    }

    // ------------------------------------------------------------------ //
    //  No jME imports (source-level check)
    // ------------------------------------------------------------------ //

    @Test
    void sourceFileHasNoJmeImports() throws Exception {
        Path source = Path.of("src/main/java/com/fps/inventory/Inventory.java");
        assertTrue(Files.exists(source), "Inventory.java source file must exist");
        String content = Files.readString(source);
        assertFalse(content.contains("com.jme3"),
                "Inventory.java must not contain any com.jme3 imports");
    }

    // ------------------------------------------------------------------ //
    //  Stub implementation for behavioral testing
    // ------------------------------------------------------------------ //

    /**
     * Minimal Item implementation for behavioral testing.
     */
    private static class StubItem implements Item {
        private final String name;
        private final ItemType type;

        StubItem(String name, ItemType type) {
            this.name = name;
            this.type = type;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public ItemType getType() {
            return type;
        }
    }
}
