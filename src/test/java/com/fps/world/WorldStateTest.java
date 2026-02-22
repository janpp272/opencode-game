package com.fps.world;

import com.jme3.app.state.BaseAppState;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link WorldState} that verify class structure and contract
 * without starting the jME rendering pipeline (which requires a display).
 */
class WorldStateTest {

    @Test
    void worldStateExtendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(WorldState.class),
                "WorldState must extend BaseAppState");
    }

    @Test
    void worldStateCanBeInstantiated() {
        WorldState state = new WorldState();
        assertNotNull(state, "WorldState instance should be created successfully");
    }

    @Test
    void worldStateIsPublic() {
        assertTrue(Modifier.isPublic(WorldState.class.getModifiers()),
                "WorldState must be a public class");
    }

    @Test
    void worldStateDeclaresInitializeMethod() throws NoSuchMethodException {
        // Verify that WorldState overrides initialize(Application)
        Method initMethod = WorldState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(initMethod,
                "WorldState must override initialize(Application)");
    }

    @Test
    void worldStateDeclaresCleanupMethod() throws NoSuchMethodException {
        // Verify that WorldState overrides cleanup(Application)
        Method cleanupMethod = WorldState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(cleanupMethod,
                "WorldState must override cleanup(Application)");
    }

    @Test
    void worldStateIsNotAbstract() {
        assertFalse(Modifier.isAbstract(WorldState.class.getModifiers()),
                "WorldState must not be abstract");
    }

    @Test
    void worldStateResideInCorrectPackage() {
        assertEquals("com.fps.world", WorldState.class.getPackageName(),
                "WorldState must be in the com.fps.world package");
    }
}
