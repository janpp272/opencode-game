package com.fps.ai;

import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link Pathfinder} interface.
 *
 * <p>Verifies the interface structure, method signature, and package membership.
 * Also verifies that AStarPathfinder implements this interface.
 *
 * <p>TICKET-013-01: AC-01 — Pathfinder interface in com.fps.ai.
 */
class PathfinderTest {

    // ================================================================== //
    //  AC-01: Interface exists in com.fps.ai
    // ================================================================== //

    @Test
    void interfaceExistsInCorrectPackage() {
        assertEquals("com.fps.ai", Pathfinder.class.getPackageName(),
                "Pathfinder must be in the com.fps.ai package");
    }

    @Test
    void isAnInterface() {
        assertTrue(Pathfinder.class.isInterface(),
                "Pathfinder must be an interface");
    }

    @Test
    void isPublic() {
        assertTrue(Modifier.isPublic(Pathfinder.class.getModifiers()),
                "Pathfinder must be public");
    }

    // ================================================================== //
    //  AC-01: findPath method signature
    // ================================================================== //

    @Test
    void hasFindPathMethod() throws NoSuchMethodException {
        Method method = Pathfinder.class.getDeclaredMethod("findPath",
                Vector3f.class, Vector3f.class);
        assertNotNull(method, "Pathfinder must declare findPath(Vector3f, Vector3f)");
    }

    @Test
    void findPathReturnsList() throws NoSuchMethodException {
        Method method = Pathfinder.class.getDeclaredMethod("findPath",
                Vector3f.class, Vector3f.class);
        assertEquals(List.class, method.getReturnType(),
                "findPath must return List<Vector3f>");
    }

    @Test
    void findPathIsAbstract() throws NoSuchMethodException {
        Method method = Pathfinder.class.getDeclaredMethod("findPath",
                Vector3f.class, Vector3f.class);
        assertTrue(Modifier.isAbstract(method.getModifiers()),
                "findPath must be abstract (interface method)");
    }

    @Test
    void isFunctionalInterface() {
        // Count abstract methods — should be exactly 1 for @FunctionalInterface
        long abstractMethodCount = 0;
        for (Method method : Pathfinder.class.getDeclaredMethods()) {
            if (Modifier.isAbstract(method.getModifiers())) {
                abstractMethodCount++;
            }
        }
        assertEquals(1, abstractMethodCount,
                "Pathfinder should be a functional interface with exactly one abstract method");
    }

    @Test
    void hasFunctionalInterfaceAnnotation() {
        assertNotNull(Pathfinder.class.getAnnotation(FunctionalInterface.class),
                "Pathfinder should be annotated with @FunctionalInterface");
    }

    // ================================================================== //
    //  AC-04: AStarPathfinder implements Pathfinder
    // ================================================================== //

    @Test
    void aStarPathfinderImplementsPathfinder() {
        assertTrue(Pathfinder.class.isAssignableFrom(AStarPathfinder.class),
                "AStarPathfinder must implement the Pathfinder interface");
    }
}
