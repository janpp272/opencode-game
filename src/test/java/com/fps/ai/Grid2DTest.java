package com.fps.ai;

import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link Grid2D} class.
 *
 * <p>Includes both structural tests (class hierarchy, methods, constants)
 * and functional tests (Grid2D is pure computation — no jME Application
 * dependency, only uses Vector3f which works headlessly).
 *
 * <p>TICKET-013-01: AC-02, AC-03, AC-08.
 */
class Grid2DTest {

    // ================================================================== //
    //  AC-02: Class exists in com.fps.ai
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.ai", Grid2D.class.getPackageName(),
                "Grid2D must be in the com.fps.ai package");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(Grid2D.class.getModifiers()),
                "Grid2D must be public");
    }

    @Test
    void isNotAbstract() {
        assertFalse(Modifier.isAbstract(Grid2D.class.getModifiers()),
                "Grid2D must not be abstract");
    }

    // ================================================================== //
    //  Constructors exist
    // ================================================================== //

    @Test
    void hasManualConstructor() throws NoSuchMethodException {
        Constructor<?> ctor = Grid2D.class.getConstructor(
                int.class, int.class, float.class);
        assertNotNull(ctor,
                "Grid2D must have a constructor (int, int, float) for testing");
    }

    @Test
    void hasSceneGraphConstructor() throws NoSuchMethodException {
        Constructor<?> ctor = Grid2D.class.getConstructor(
                com.jme3.scene.Node.class, float.class, float.class);
        assertNotNull(ctor,
                "Grid2D must have a constructor (Node, float, float) for scene-graph construction");
    }

    // ================================================================== //
    //  Public methods exist
    // ================================================================== //

    @Test
    void hasIsWalkableMethod() throws NoSuchMethodException {
        Method m = Grid2D.class.getMethod("isWalkable", int.class, int.class);
        assertEquals(boolean.class, m.getReturnType(),
                "isWalkable must return boolean");
    }

    @Test
    void hasWorldToGridMethod() throws NoSuchMethodException {
        Method m = Grid2D.class.getMethod("worldToGrid", Vector3f.class);
        assertEquals(int[].class, m.getReturnType(),
                "worldToGrid must return int[]");
    }

    @Test
    void hasGridToWorldMethod() throws NoSuchMethodException {
        Method m = Grid2D.class.getMethod("gridToWorld", int.class, int.class);
        assertEquals(Vector3f.class, m.getReturnType(),
                "gridToWorld must return Vector3f");
    }

    @Test
    void hasGetWidthMethod() throws NoSuchMethodException {
        Method m = Grid2D.class.getMethod("getWidth");
        assertEquals(int.class, m.getReturnType());
    }

    @Test
    void hasGetHeightMethod() throws NoSuchMethodException {
        Method m = Grid2D.class.getMethod("getHeight");
        assertEquals(int.class, m.getReturnType());
    }

    @Test
    void hasGetCellSizeMethod() throws NoSuchMethodException {
        Method m = Grid2D.class.getMethod("getCellSize");
        assertEquals(float.class, m.getReturnType());
    }

    // ================================================================== //
    //  AC-02: Default cell size constant
    // ================================================================== //

    @Test
    void hasDefaultCellSizeConstant() throws NoSuchFieldException,
            IllegalAccessException {
        var field = Grid2D.class.getField("DEFAULT_CELL_SIZE");
        assertTrue(Modifier.isPublic(field.getModifiers()));
        assertTrue(Modifier.isStatic(field.getModifiers()));
        assertTrue(Modifier.isFinal(field.getModifiers()));
        float value = (float) field.get(null);
        assertEquals(0.5f, value, 0.001f,
                "DEFAULT_CELL_SIZE must be 0.5 world units per ADR-009");
    }

    @Test
    void hasDefaultEntityRadiusConstant() throws NoSuchFieldException,
            IllegalAccessException {
        var field = Grid2D.class.getField("DEFAULT_ENTITY_RADIUS");
        assertTrue(Modifier.isPublic(field.getModifiers()));
        assertTrue(Modifier.isStatic(field.getModifiers()));
        assertTrue(Modifier.isFinal(field.getModifiers()));
        float value = (float) field.get(null);
        assertEquals(0.4f, value, 0.001f,
                "DEFAULT_ENTITY_RADIUS must be ~0.4 world units");
    }

    // ================================================================== //
    //  Functional tests — Grid2D is pure computation
    // ================================================================== //

    @Test
    void newGridIsAllWalkable() {
        Grid2D grid = new Grid2D(10, 10, 0.5f);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 10; z++) {
                assertTrue(grid.isWalkable(x, z),
                        "Cell (" + x + "," + z + ") should be walkable by default");
            }
        }
    }

    @Test
    void outOfBoundsIsNotWalkable() {
        Grid2D grid = new Grid2D(10, 10, 0.5f);
        assertFalse(grid.isWalkable(-1, 0), "Negative X should not be walkable");
        assertFalse(grid.isWalkable(0, -1), "Negative Z should not be walkable");
        assertFalse(grid.isWalkable(10, 0), "X >= width should not be walkable");
        assertFalse(grid.isWalkable(0, 10), "Z >= height should not be walkable");
    }

    @Test
    void setBlockedMakesCellUnwalkable() {
        Grid2D grid = new Grid2D(10, 10, 0.5f);
        grid.setBlocked(5, 5, true);
        assertFalse(grid.isWalkable(5, 5),
                "Cell (5,5) should be blocked after setBlocked(true)");
    }

    @Test
    void setBlockedFalseMakesCellWalkable() {
        Grid2D grid = new Grid2D(10, 10, 0.5f);
        grid.setBlocked(5, 5, true);
        grid.setBlocked(5, 5, false);
        assertTrue(grid.isWalkable(5, 5),
                "Cell (5,5) should be walkable after setBlocked(false)");
    }

    @Test
    void gridDimensions() {
        Grid2D grid = new Grid2D(20, 30, 0.5f);
        assertEquals(20, grid.getWidth());
        assertEquals(30, grid.getHeight());
        assertEquals(0.5f, grid.getCellSize(), 0.001f);
    }

    // ================================================================== //
    //  Coordinate conversion tests
    // ================================================================== //

    @Test
    void worldToGridAndBackRoundTrips() {
        Grid2D grid = new Grid2D(120, 120, 0.5f);
        // Grid origin is at (-30, -30) for a 120x120 grid at 0.5 cell size
        // Center of grid should map to around (60, 60)
        Vector3f worldPos = new Vector3f(0f, 0f, 0f);
        int[] gridCoords = grid.worldToGrid(worldPos);
        Vector3f backToWorld = grid.gridToWorld(gridCoords[0], gridCoords[1]);
        // The round-tripped position should be close to the original
        // (within half a cell size since we snap to cell centers)
        assertEquals(worldPos.x, backToWorld.x, grid.getCellSize(),
                "X coordinate should round-trip within one cell size");
        assertEquals(worldPos.z, backToWorld.z, grid.getCellSize(),
                "Z coordinate should round-trip within one cell size");
    }

    @Test
    void gridToWorldReturnsYZero() {
        Grid2D grid = new Grid2D(10, 10, 0.5f);
        Vector3f worldPos = grid.gridToWorld(5, 5);
        assertEquals(0f, worldPos.y, 0.001f,
                "gridToWorld should always return Y = 0");
    }

    @Test
    void worldToGridIgnoresYCoordinate() {
        Grid2D grid = new Grid2D(120, 120, 0.5f);
        Vector3f pos1 = new Vector3f(5f, 0f, 5f);
        Vector3f pos2 = new Vector3f(5f, 100f, 5f);
        int[] g1 = grid.worldToGrid(pos1);
        int[] g2 = grid.worldToGrid(pos2);
        assertEquals(g1[0], g2[0], "Y should not affect grid X");
        assertEquals(g1[1], g2[1], "Y should not affect grid Z");
    }

    // ================================================================== //
    //  AC-03: Source does not hardcode obstacle positions
    // ================================================================== //

    @Test
    void sourceDoesNotHardcodeObstaclePositions() throws Exception {
        java.nio.file.Path source = java.nio.file.Path.of(
                "src/main/java/com/fps/ai/Grid2D.java");
        assertTrue(java.nio.file.Files.exists(source),
                "Grid2D.java source must exist");
        String content = java.nio.file.Files.readString(source);
        // Should NOT contain hardcoded map obstacle coordinates
        assertFalse(content.contains("new Vector3f(-5f, 1f, 5f)"),
                "Grid2D must not hardcode freestanding wall position");
        assertFalse(content.contains("new Vector3f(10f, 0.5f, -5f)"),
                "Grid2D must not hardcode small crate position");
        assertFalse(content.contains("new Vector3f(-8f, 0.75f, 8f)"),
                "Grid2D must not hardcode large crate position");
        assertFalse(content.contains("new Vector3f(15f, 0f, -10f)"),
                "Grid2D must not hardcode building position");
    }

    @Test
    void sourceUsesDepthFirstTraversal() throws Exception {
        java.nio.file.Path source = java.nio.file.Path.of(
                "src/main/java/com/fps/ai/Grid2D.java");
        String content = java.nio.file.Files.readString(source);
        assertTrue(content.contains("depthFirstTraversal"),
                "Grid2D must use depthFirstTraversal for scene-graph inspection");
    }

    @Test
    void sourceUsesWorldBound() throws Exception {
        java.nio.file.Path source = java.nio.file.Path.of(
                "src/main/java/com/fps/ai/Grid2D.java");
        String content = java.nio.file.Files.readString(source);
        assertTrue(content.contains("getWorldBound"),
                "Grid2D must use getWorldBound() for geometry bounding boxes");
    }

    @Test
    void sourceUsesBoundingBox() throws Exception {
        java.nio.file.Path source = java.nio.file.Path.of(
                "src/main/java/com/fps/ai/Grid2D.java");
        String content = java.nio.file.Files.readString(source);
        assertTrue(content.contains("BoundingBox"),
                "Grid2D must use BoundingBox for obstacle detection");
    }
}
