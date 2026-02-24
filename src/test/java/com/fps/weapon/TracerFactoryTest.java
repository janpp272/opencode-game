package com.fps.weapon;

import com.jme3.asset.AssetManager;
import com.jme3.math.Vector3f;
import com.jme3.scene.Spatial;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Structural tests for {@link TracerFactory} — verifies class structure,
 * factory method signature, and source-level Box/Unshaded/TracerControl
 * usage without starting the jME rendering pipeline (KL-005).
 */
class TracerFactoryTest {

    // ------------------------------------------------------------------ //
    //  Class structure
    // ------------------------------------------------------------------ //

    @Test
    void classExists() {
        assertNotNull(TracerFactory.class,
                "TracerFactory class must exist");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(TracerFactory.class.getModifiers()),
                "TracerFactory must be a public class");
    }

    @Test
    void residesInCorrectPackage() {
        assertEquals("com.fps.weapon", TracerFactory.class.getPackageName(),
                "TracerFactory must be in the com.fps.weapon package");
    }

    // ------------------------------------------------------------------ //
    //  Factory method — createTracer
    // ------------------------------------------------------------------ //

    @Test
    void createTracerMethodExists() throws NoSuchMethodException {
        Method method = TracerFactory.class.getDeclaredMethod(
                "createTracer", AssetManager.class, Vector3f.class, Vector3f.class);
        assertNotNull(method,
                "TracerFactory must declare createTracer(AssetManager, Vector3f, Vector3f)");
    }

    @Test
    void createTracerIsPublicStatic() throws NoSuchMethodException {
        Method method = TracerFactory.class.getDeclaredMethod(
                "createTracer", AssetManager.class, Vector3f.class, Vector3f.class);
        assertTrue(Modifier.isPublic(method.getModifiers()),
                "createTracer must be public");
        assertTrue(Modifier.isStatic(method.getModifiers()),
                "createTracer must be static");
    }

    @Test
    void createTracerReturnsSpatial() throws NoSuchMethodException {
        Method method = TracerFactory.class.getDeclaredMethod(
                "createTracer", AssetManager.class, Vector3f.class, Vector3f.class);
        assertEquals(Spatial.class, method.getReturnType(),
                "createTracer must return com.jme3.scene.Spatial");
    }

    // ------------------------------------------------------------------ //
    //  Source-level: Box geometry, Unshaded material, TracerControl
    // ------------------------------------------------------------------ //

    @Test
    void sourceCreatesBoxGeometry() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/weapon/TracerFactory.java");
        assertTrue(Files.exists(source),
                "TracerFactory.java source file must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("new Box("),
                "TracerFactory source must create a Box geometry");
    }

    @Test
    void sourceUsesUnshadedMaterial() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/weapon/TracerFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("Unshaded.j3md"),
                "TracerFactory source must use Unshaded.j3md material");
    }

    @Test
    void sourceCreatesTracerControl() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/weapon/TracerFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("new TracerControl("),
                "TracerFactory source must create a TracerControl");
    }

    @Test
    void sourceAttachesTracerControl() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/weapon/TracerFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("addControl("),
                "TracerFactory source must attach TracerControl to the geometry");
    }

    @Test
    void sourceImportsBox() throws IOException {
        Path source = Path.of(
                "src/main/java/com/fps/weapon/TracerFactory.java");
        String content = Files.readString(source);
        assertTrue(content.contains("import com.jme3.scene.shape.Box;"),
                "TracerFactory must import com.jme3.scene.shape.Box");
    }
}
