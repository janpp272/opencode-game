package com.fps.map;

import com.jme3.app.state.BaseAppState;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link MapState} — verifies class hierarchy, public API,
 * physics integration, programmatic materials, and scene graph organization
 * without starting the jME rendering pipeline.
 *
 * <p>TICKET-005-01: MapState replaces WorldState with a ground plane and
 * perimeter walls enclosing a ~60×60 unit outdoor area.
 */
class MapStateTest {

    // ------------------------------------------------------------------ //
    //  Class hierarchy and structure
    // ------------------------------------------------------------------ //

    @Test
    void extendsBaseAppState() {
        assertTrue(BaseAppState.class.isAssignableFrom(MapState.class),
                "MapState must extend BaseAppState");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(MapState.class.getModifiers()),
                "MapState must be a public class");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(MapState.class.getModifiers()),
                "MapState must not be abstract");
    }

    @Test
    void canBeInstantiated() {
        MapState state = new MapState();
        assertNotNull(state, "MapState instance should be created successfully");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.map", MapState.class.getPackageName(),
                "MapState must be in the com.fps.map package");
    }

    // ------------------------------------------------------------------ //
    //  Lifecycle methods
    // ------------------------------------------------------------------ //

    @Test
    void declaresInitializeMethod() throws NoSuchMethodException {
        Method method = MapState.class.getDeclaredMethod("initialize",
                com.jme3.app.Application.class);
        assertNotNull(method, "MapState must override initialize(Application)");
    }

    @Test
    void declaresCleanupMethod() throws NoSuchMethodException {
        Method method = MapState.class.getDeclaredMethod("cleanup",
                com.jme3.app.Application.class);
        assertNotNull(method, "MapState must override cleanup(Application)");
    }

    // ------------------------------------------------------------------ //
    //  SPAWN_POINT constant (AC-08)
    // ------------------------------------------------------------------ //

    @Test
    void hasSpawnPointConstant() throws NoSuchFieldException, IllegalAccessException {
        Field field = MapState.class.getField("SPAWN_POINT");
        assertTrue(Modifier.isPublic(field.getModifiers()), "SPAWN_POINT must be public");
        assertTrue(Modifier.isStatic(field.getModifiers()), "SPAWN_POINT must be static");
        assertTrue(Modifier.isFinal(field.getModifiers()), "SPAWN_POINT must be final");
        assertEquals(Vector3f.class, field.getType(), "SPAWN_POINT must be of type Vector3f");
        Vector3f value = (Vector3f) field.get(null);
        assertNotNull(value, "SPAWN_POINT must not be null");
    }

    // ------------------------------------------------------------------ //
    //  Source-level checks: programmatic materials (AC-06, KL-012)
    // ------------------------------------------------------------------ //

    @Test
    void sourceUsesUnshadedMaterial() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        assertTrue(Files.exists(source), "MapState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("Unshaded.j3md"),
                "MapState must use Unshaded.j3md for programmatic materials");
    }

    @Test
    void sourceDoesNotLoadTextures() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        assertTrue(Files.exists(source), "MapState.java source must exist");
        String content = Files.readString(source);
        assertFalse(content.contains("loadTexture"),
                "MapState must not call loadTexture (KL-012)");
        assertFalse(content.contains("loadModel"),
                "MapState must not call loadModel (KL-012)");
    }

    // ------------------------------------------------------------------ //
    //  Source-level checks: physics collision (AC-05)
    // ------------------------------------------------------------------ //

    @Test
    void sourceImportsRigidBodyControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        assertTrue(Files.exists(source), "MapState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.bullet.control.RigidBodyControl;"),
                "MapState must import RigidBodyControl for physics collision");
    }

    @Test
    void sourceCreatesRigidBodyControl() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        assertTrue(Files.exists(source), "MapState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("new RigidBodyControl(0f)"),
                "MapState must create RigidBodyControl(0f) for static collision bodies");
    }

    // ------------------------------------------------------------------ //
    //  WorldState deletion verification (AC-02)
    // ------------------------------------------------------------------ //

    @Test
    void worldStateDoesNotExist() {
        Path worldState = Path.of("src/main/java/com/fps/world/WorldState.java");
        assertFalse(Files.exists(worldState),
                "WorldState.java must be deleted — replaced by MapState");
    }
}
