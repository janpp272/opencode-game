package com.fps.ai;

import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link AStarPathfinder} class.
 *
 * <p>Includes both structural tests and functional tests. AStarPathfinder
 * uses only Grid2D and Vector3f — no jME Application dependency — so full
 * unit tests can run headlessly.
 *
 * <p>TICKET-013-01: AC-04, AC-05, AC-06, AC-07, AC-09.
 */
class AStarPathfinderTest {

    // ================================================================== //
    //  AC-04: Class structure
    // ================================================================== //

    @Test
    void classExistsInCorrectPackage() {
        assertEquals("com.fps.ai", AStarPathfinder.class.getPackageName(),
                "AStarPathfinder must be in the com.fps.ai package");
    }

    @Test
    void isPublicClass() {
        assertTrue(Modifier.isPublic(AStarPathfinder.class.getModifiers()),
                "AStarPathfinder must be public");
    }

    @Test
    void implementsPathfinder() {
        assertTrue(Pathfinder.class.isAssignableFrom(AStarPathfinder.class),
                "AStarPathfinder must implement Pathfinder");
    }

    @Test
    void hasGrid2DConstructor() throws NoSuchMethodException {
        Constructor<?> ctor = AStarPathfinder.class.getConstructor(Grid2D.class);
        assertNotNull(ctor,
                "AStarPathfinder must have a constructor accepting Grid2D");
    }

    // ================================================================== //
    //  AC-05: Valid paths around obstacles
    // ================================================================== //

    @Test
    void findsPathInEmptyGrid() {
        Grid2D grid = new Grid2D(20, 20, 0.5f);
        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        // Start and goal in world coordinates relative to grid center
        Vector3f start = grid.gridToWorld(0, 0);
        Vector3f goal = grid.gridToWorld(19, 19);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertFalse(path.isEmpty(), "Path should be found in empty grid");
        assertTrue(path.size() >= 2, "Path should have at least start and end");
    }

    @Test
    void findsPathAroundObstacle() {
        // Create a 10x10 grid with a wall blocking the direct path
        Grid2D grid = new Grid2D(10, 10, 1.0f);

        // Block a wall across the middle (x=0..7 at z=5)
        for (int x = 0; x < 8; x++) {
            grid.setBlocked(x, 5, true);
        }

        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f start = grid.gridToWorld(0, 0);
        Vector3f goal = grid.gridToWorld(0, 9);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertFalse(path.isEmpty(), "Path should be found around the wall");

        // Verify no waypoint is in a blocked cell
        for (Vector3f waypoint : path) {
            int[] gridPos = grid.worldToGrid(waypoint);
            assertTrue(grid.isWalkable(gridPos[0], gridPos[1]),
                    "Waypoint at " + waypoint + " must be in a walkable cell");
        }
    }

    @Test
    void pathStartsAtStartAndEndsAtGoal() {
        Grid2D grid = new Grid2D(10, 10, 1.0f);
        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f start = grid.gridToWorld(1, 1);
        Vector3f goal = grid.gridToWorld(8, 8);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertFalse(path.isEmpty());

        // First waypoint should be at/near start
        Vector3f first = path.get(0);
        assertEquals(start.x, first.x, 0.01f, "Path should start at start X");
        assertEquals(start.z, first.z, 0.01f, "Path should start at start Z");

        // Last waypoint should be at/near goal
        Vector3f last = path.get(path.size() - 1);
        assertEquals(goal.x, last.x, 0.01f, "Path should end at goal X");
        assertEquals(goal.z, last.z, 0.01f, "Path should end at goal Z");
    }

    // ================================================================== //
    //  AC-06: Path through narrow doorway
    // ================================================================== //

    @Test
    void findsPathThroughNarrowDoorway() {
        // Simulate a wall with a 3-cell-wide doorway (1.5 world units at 0.5 cell size)
        Grid2D grid = new Grid2D(20, 20, 0.5f);

        // Block a wall across z=10, leaving a doorway at x=9,10,11
        for (int x = 0; x < 20; x++) {
            if (x < 9 || x > 11) {
                grid.setBlocked(x, 10, true);
            }
        }

        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f start = grid.gridToWorld(10, 5);
        Vector3f goal = grid.gridToWorld(10, 15);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertFalse(path.isEmpty(),
                "Path should be found through the 3-cell-wide doorway");

        // Verify all waypoints are walkable
        for (Vector3f waypoint : path) {
            int[] gridPos = grid.worldToGrid(waypoint);
            assertTrue(grid.isWalkable(gridPos[0], gridPos[1]),
                    "All waypoints must be in walkable cells");
        }
    }

    // ================================================================== //
    //  AC-07: Empty list when no path exists
    // ================================================================== //

    @Test
    void returnsEmptyListWhenNoPathExists() {
        Grid2D grid = new Grid2D(10, 10, 1.0f);

        // Completely block a ring around the goal
        for (int x = 6; x <= 9; x++) {
            for (int z = 6; z <= 9; z++) {
                grid.setBlocked(x, z, true);
            }
        }

        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f start = grid.gridToWorld(0, 0);
        Vector3f goal = grid.gridToWorld(8, 8); // Inside blocked area

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertTrue(path.isEmpty(),
                "Path should be empty when goal is unreachable");
    }

    @Test
    void returnsEmptyListWhenStartIsBlocked() {
        Grid2D grid = new Grid2D(10, 10, 1.0f);
        grid.setBlocked(0, 0, true);

        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f start = grid.gridToWorld(0, 0);
        Vector3f goal = grid.gridToWorld(9, 9);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertTrue(path.isEmpty(),
                "Path should be empty when start is blocked");
    }

    @Test
    void returnsEmptyListWhenGoalIsBlocked() {
        Grid2D grid = new Grid2D(10, 10, 1.0f);
        grid.setBlocked(9, 9, true);

        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f start = grid.gridToWorld(0, 0);
        Vector3f goal = grid.gridToWorld(9, 9);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertTrue(path.isEmpty(),
                "Path should be empty when goal is blocked");
    }

    @Test
    void returnsSinglePointWhenStartEqualsGoal() {
        Grid2D grid = new Grid2D(10, 10, 1.0f);
        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f pos = grid.gridToWorld(5, 5);

        List<Vector3f> path = pathfinder.findPath(pos, pos);
        assertEquals(1, path.size(),
                "Path should contain single point when start equals goal");
    }

    // ================================================================== //
    //  AC-09: Path smoothing removes collinear waypoints
    // ================================================================== //

    @Test
    void smoothPathRemovesCollinearPoints() {
        Grid2D grid = new Grid2D(20, 20, 1.0f);
        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        // Straight-line path along X axis — should be smoothed to just 2 points
        Vector3f start = grid.gridToWorld(0, 10);
        Vector3f goal = grid.gridToWorld(19, 10);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertFalse(path.isEmpty(), "Path should exist");
        assertEquals(2, path.size(),
                "Straight-line path should be smoothed to 2 waypoints (start + end)");
    }

    @Test
    void smoothPathKeepsTurnPoints() {
        Grid2D grid = new Grid2D(10, 10, 1.0f);

        // Block cells to force an L-shaped path
        for (int x = 0; x < 8; x++) {
            grid.setBlocked(x, 5, true);
        }

        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f start = grid.gridToWorld(0, 0);
        Vector3f goal = grid.gridToWorld(0, 9);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertFalse(path.isEmpty(), "Path should exist");
        // Path must have at least 3 points (start, turn, end) since it
        // needs to go around the wall
        assertTrue(path.size() >= 3,
                "Path around obstacle should have at least 3 waypoints");
    }

    // ================================================================== //
    //  AC-05: All path waypoints are in walkable cells
    // ================================================================== //

    @Test
    void allWaypointsAreWalkable() {
        Grid2D grid = new Grid2D(20, 20, 0.5f);

        // Create scattered obstacles
        grid.setBlocked(5, 5, true);
        grid.setBlocked(6, 5, true);
        grid.setBlocked(7, 5, true);
        grid.setBlocked(10, 10, true);
        grid.setBlocked(11, 10, true);
        grid.setBlocked(15, 15, true);

        AStarPathfinder pathfinder = new AStarPathfinder(grid);

        Vector3f start = grid.gridToWorld(0, 0);
        Vector3f goal = grid.gridToWorld(19, 19);

        List<Vector3f> path = pathfinder.findPath(start, goal);
        assertFalse(path.isEmpty(), "Path should exist");

        for (Vector3f waypoint : path) {
            int[] gridPos = grid.worldToGrid(waypoint);
            assertTrue(grid.isWalkable(gridPos[0], gridPos[1]),
                    "All waypoints must be in walkable cells, but " + waypoint + " is not");
        }
    }

    // ================================================================== //
    //  AC-10: PathUtils exists
    // ================================================================== //

    @Test
    void pathUtilsClassExists() {
        assertEquals("com.fps.ai", PathUtils.class.getPackageName(),
                "PathUtils must be in com.fps.ai package");
    }

    @Test
    void pathUtilsIsFinalClass() {
        assertTrue(Modifier.isFinal(PathUtils.class.getModifiers()),
                "PathUtils must be final (utility class)");
    }

    @Test
    void pathUtilsHasPathLengthMethod() throws NoSuchMethodException {
        java.lang.reflect.Method m = PathUtils.class.getMethod("pathLength", List.class);
        assertTrue(Modifier.isStatic(m.getModifiers()),
                "pathLength must be static");
    }

    @Test
    void pathUtilsHasIsValidPathMethod() throws NoSuchMethodException {
        java.lang.reflect.Method m = PathUtils.class.getMethod("isValidPath", List.class);
        assertTrue(Modifier.isStatic(m.getModifiers()),
                "isValidPath must be static");
    }
}
