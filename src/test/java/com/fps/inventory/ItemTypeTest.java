package com.fps.inventory;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural and reflective tests for {@link ItemType} — verifies it is an
 * enum with the required constants and no jME dependencies.
 */
class ItemTypeTest {

    // ------------------------------------------------------------------ //
    //  Structural: ItemType is an enum
    // ------------------------------------------------------------------ //

    @Test
    void isAnEnum() {
        assertTrue(ItemType.class.isEnum(),
                "ItemType must be an enum");
    }

    @Test
    void isPublic() {
        assertTrue(Modifier.isPublic(ItemType.class.getModifiers()),
                "ItemType must be a public enum");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.inventory", ItemType.class.getPackageName(),
                "ItemType must be in the com.fps.inventory package");
    }

    // ------------------------------------------------------------------ //
    //  Enum constants
    // ------------------------------------------------------------------ //

    @Test
    void hasWeaponValue() {
        assertNotNull(ItemType.valueOf("WEAPON"),
                "ItemType must have a WEAPON constant");
    }

    @Test
    void weaponConstantExistsAmongValues() {
        List<String> names = Arrays.stream(ItemType.values())
                .map(Enum::name)
                .collect(Collectors.toList());
        assertTrue(names.contains("WEAPON"),
                "ItemType.values() must include WEAPON");
    }

    @Test
    void hasAtLeastOneValue() {
        assertTrue(ItemType.values().length >= 1,
                "ItemType must have at least one enum constant");
    }

    // ------------------------------------------------------------------ //
    //  No jME imports (source-level check)
    // ------------------------------------------------------------------ //

    @Test
    void sourceFileHasNoJmeImports() throws Exception {
        Path source = Path.of("src/main/java/com/fps/inventory/ItemType.java");
        assertTrue(Files.exists(source), "ItemType.java source file must exist");
        String content = Files.readString(source);
        assertFalse(content.contains("com.jme3"),
                "ItemType.java must not contain any com.jme3 imports");
    }
}
