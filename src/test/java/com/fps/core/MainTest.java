package com.fps.core;

import com.jme3.app.SimpleApplication;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Main} that verify class structure and contract
 * without starting the jME rendering pipeline (which requires a display).
 */
class MainTest {

    @Test
    void mainExtendsSimpApplication() {
        assertTrue(SimpleApplication.class.isAssignableFrom(Main.class),
                "Main must extend SimpleApplication");
    }

    @Test
    void mainCanBeInstantiatedWithoutStarting() {
        // Verifies that the constructor doesn't trigger rendering or throw.
        Main app = new Main();
        assertNotNull(app, "Main instance should be created successfully");
    }

    @Test
    void mainHasPublicStaticMainMethod() throws NoSuchMethodException {
        Method mainMethod = Main.class.getMethod("main", String[].class);
        assertTrue(Modifier.isStatic(mainMethod.getModifiers()),
                "main(String[]) must be static");
        assertTrue(Modifier.isPublic(mainMethod.getModifiers()),
                "main(String[]) must be public");
        assertEquals(void.class, mainMethod.getReturnType(),
                "main(String[]) must return void");
    }

    @Test
    void simpleInitAppMethodExists() throws NoSuchMethodException {
        // Verify the override is declared on Main (not just inherited).
        Method initMethod = Main.class.getDeclaredMethod("simpleInitApp");
        assertNotNull(initMethod, "simpleInitApp() must be overridden in Main");
    }
}
