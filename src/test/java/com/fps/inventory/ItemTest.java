package com.fps.inventory;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural and reflective tests for {@link Item} — verifies it is an
 * interface with the required method signatures and no jME dependencies.
 */
class ItemTest {

    // ------------------------------------------------------------------ //
    //  Structural: Item is an interface
    // ------------------------------------------------------------------ //

    @Test
    void isAnInterface() {
        assertTrue(Item.class.isInterface(),
                "Item must be an interface, not a class");
    }

    @Test
    void isPublic() {
        assertTrue(Modifier.isPublic(Item.class.getModifiers()),
                "Item must be a public interface");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.inventory", Item.class.getPackageName(),
                "Item must be in the com.fps.inventory package");
    }

    // ------------------------------------------------------------------ //
    //  Method signatures
    // ------------------------------------------------------------------ //

    @Test
    void declaresGetNameReturningString() throws NoSuchMethodException {
        Method method = Item.class.getMethod("getName");
        assertEquals(String.class, method.getReturnType(),
                "getName() must return String");
        assertEquals(0, method.getParameterCount(),
                "getName() must take no parameters");
    }

    @Test
    void declaresGetTypeReturningItemType() throws NoSuchMethodException {
        Method method = Item.class.getMethod("getType");
        assertEquals(ItemType.class, method.getReturnType(),
                "getType() must return ItemType");
        assertEquals(0, method.getParameterCount(),
                "getType() must take no parameters");
    }

    @Test
    void hasExactlyTwoDeclaredMethods() {
        // Item should declare getName() and getType() — nothing else
        Method[] methods = Item.class.getDeclaredMethods();
        assertEquals(2, methods.length,
                "Item interface should declare exactly 2 methods (getName, getType)");
    }

    // ------------------------------------------------------------------ //
    //  No jME imports (source-level check)
    // ------------------------------------------------------------------ //

    @Test
    void sourceFileHasNoJmeImports() throws Exception {
        Path source = Path.of("src/main/java/com/fps/inventory/Item.java");
        assertTrue(Files.exists(source), "Item.java source file must exist");
        String content = Files.readString(source);
        assertFalse(content.contains("com.jme3"),
                "Item.java must not contain any com.jme3 imports");
    }
}
