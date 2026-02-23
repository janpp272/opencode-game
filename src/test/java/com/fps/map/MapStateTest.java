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

    // ------------------------------------------------------------------ //
    //  Building structure (TICKET-005-02, AC-01, AC-04, AC-07)
    // ------------------------------------------------------------------ //

    @Test
    void sourceContainsBuildingNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        assertTrue(Files.exists(source), "MapState.java source must exist");
        String content = Files.readString(source);
        assertTrue(content.contains("\"BuildingNode\""),
                "MapState must create a BuildingNode for the building");
    }

    @Test
    void sourceAttachesBuildingNodeToMapNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("mapNode.attachChild(buildingNode)"),
                "BuildingNode must be attached as a child of MapNode");
    }

    @Test
    void sourceContainsBuildingFloor() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"BuildingFloor\""),
                "Building must have a floor geometry named BuildingFloor");
    }

    @Test
    void sourceContainsBuildingRoof() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"BuildingRoof\""),
                "Building must have a roof geometry named BuildingRoof");
    }

    @Test
    void sourceContainsBuildingWalls() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        // At least 3 solid walls (south, east, west) plus doorway segments
        assertTrue(content.contains("\"BuildingWallSouth\""),
                "Building must have a south wall");
        assertTrue(content.contains("\"BuildingWallEast\""),
                "Building must have an east wall");
        assertTrue(content.contains("\"BuildingWallWest\""),
                "Building must have a west wall");
    }

    @Test
    void sourceContainsDoorwaySegments() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"BuildingDoorwayLeft\""),
                "Building must have a left doorway segment (gap in wall)");
        assertTrue(content.contains("\"BuildingDoorwayRight\""),
                "Building must have a right doorway segment (gap in wall)");
    }

    @Test
    void sourceContainsDoorwayLintel() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"BuildingDoorwayLintel\""),
                "Building must have a lintel above the doorway opening");
    }

    // ------------------------------------------------------------------ //
    //  Building physics (TICKET-005-02, AC-03, AC-06)
    // ------------------------------------------------------------------ //

    @Test
    void sourceAddsBuildingPhysics() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        // All building surfaces call addStaticPhysics — verify the method
        // is used for building geometries (floor, roof, walls, doorway)
        // Count occurrences of addStaticPhysics to ensure building surfaces are covered
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf("addStaticPhysics(", idx)) != -1) {
            count++;
            idx++;
        }
        // Original: ground(1) + 4 perimeter walls(4) = 5
        // Building adds: floor(1) + roof(1) + 3 solid walls(3)
        //   + 2 doorway segments(2) + lintel(1) = 8
        // Total = 13
        assertTrue(count >= 13,
                "Expected at least 13 addStaticPhysics calls (5 existing + 8 building), found " + count);
    }

    // ------------------------------------------------------------------ //
    //  Building dimensions (TICKET-005-02, SA guidance)
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasBuildingDimensions() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("BUILDING_WIDTH") && content.contains("10f"),
                "Building width should be ~10 units per SA guidance");
        assertTrue(content.contains("BUILDING_DEPTH") && content.contains("8f"),
                "Building depth should be ~8 units per SA guidance");
        assertTrue(content.contains("BUILDING_WALL_HEIGHT") && content.contains("3f"),
                "Building wall height should be ~3 units per SA guidance");
    }

    @Test
    void sourceHasDoorwayDimensions() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("DOORWAY_WIDTH") && content.contains("1.5f"),
                "Doorway width must be >= 1.2 units (player capsule 0.8 wide)");
        assertTrue(content.contains("DOORWAY_HEIGHT") && content.contains("2.5f"),
                "Doorway height must be >= 2.2 units (player capsule 1.8 tall)");
    }

    // ------------------------------------------------------------------ //
    //  Building materials — programmatic only (TICKET-005-02, AC-05)
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasBuildingColors() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("BUILDING_WALL_COLOR"),
                "Building must define a wall color constant");
        assertTrue(content.contains("BUILDING_ROOF_COLOR"),
                "Building must define a roof color constant");
        assertTrue(content.contains("BUILDING_FLOOR_COLOR"),
                "Building must define a floor color constant");
    }

    @Test
    void sourceUsesCreateBuildingFactory() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("createBuilding("),
                "Building should be created via a factory method for modularity");
    }

    // ------------------------------------------------------------------ //
    //  Obstacles structure (TICKET-005-03, AC-01 through AC-08)
    // ------------------------------------------------------------------ //

    @Test
    void sourceContainsObstaclesNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"ObstaclesNode\""),
                "MapState must create an ObstaclesNode for obstacles");
    }

    @Test
    void sourceAttachesObstaclesNodeToMapNode() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("mapNode.attachChild(obstaclesNode)"),
                "ObstaclesNode must be attached as a child of MapNode");
    }

    @Test
    void sourceContainsFreestandingWall() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"FreestandingWall\""),
                "MapState must create a FreestandingWall geometry (AC-01)");
    }

    @Test
    void sourceContainsCrateSmall() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"CrateSmall\""),
                "MapState must create a CrateSmall geometry (AC-02)");
    }

    @Test
    void sourceContainsCrateLarge() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"CrateLarge\""),
                "MapState must create a CrateLarge geometry (AC-02)");
    }

    @Test
    void sourceContainsRamp() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("\"Ramp\""),
                "MapState must create a Ramp geometry (AC-03)");
    }

    @Test
    void sourceUsesCreateObstaclesFactory() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("createObstacles("),
                "Obstacles should be created via a factory method for modularity");
    }

    @Test
    void sourceUsesCreateRampFactory() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("createRamp("),
                "Ramp should be created via a dedicated factory method for modularity");
    }

    @Test
    void sourceUsesCreateObstacleBoxFactory() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("createObstacleBox("),
                "Obstacle boxes should be created via a factory method for modularity");
    }

    // ------------------------------------------------------------------ //
    //  Obstacle physics (TICKET-005-03, AC-04, AC-05)
    // ------------------------------------------------------------------ //

    @Test
    void sourceAddsObstaclePhysics() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        // Count occurrences of addStaticPhysics to ensure obstacle surfaces are covered
        // Original: ground(1) + 4 perimeter walls(4) = 5
        // Building: floor(1) + roof(1) + 3 solid walls(3) + 2 doorway segments(2) + lintel(1) = 8
        // Obstacles: freestandingWall(1) + crateSmall(1) + crateLarge(1) + ramp(1) = 4
        // Total = 17
        int count = 0;
        int idx = 0;
        while ((idx = content.indexOf("addStaticPhysics(", idx)) != -1) {
            count++;
            idx++;
        }
        assertTrue(count >= 17,
                "Expected at least 17 addStaticPhysics calls (5 ground/walls + 8 building + 4 obstacles), found " + count);
    }

    // ------------------------------------------------------------------ //
    //  Obstacle materials (TICKET-005-03, AC-07)
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasObstacleColors() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        assertTrue(content.contains("CRATE_COLOR"),
                "Obstacles must define a crate color constant");
        assertTrue(content.contains("OBSTACLE_WALL_COLOR"),
                "Obstacles must define a wall color constant");
        assertTrue(content.contains("RAMP_COLOR"),
                "Obstacles must define a ramp color constant");
    }

    // ------------------------------------------------------------------ //
    //  Ramp angle (TICKET-005-03, AC-03 — ≤45° for BetterCharacterControl)
    // ------------------------------------------------------------------ //

    @Test
    void sourceHasRampAngleWithin45Degrees() throws IOException {
        Path source = Path.of("src/main/java/com/fps/map/MapState.java");
        String content = Files.readString(source);
        // Verify the ramp uses a rotation and the angle is ≤45°
        assertTrue(content.contains("Quaternion"),
                "Ramp must use a Quaternion for rotation");
        assertTrue(content.contains("fromAngleAxis"),
                "Ramp must use fromAngleAxis for rotation");
        // Verify the angle is 30° (well under 45°)
        assertTrue(content.contains("Math.toRadians(30)"),
                "Ramp angle should be 30° (≤45° for BetterCharacterControl compatibility)");
    }
}
