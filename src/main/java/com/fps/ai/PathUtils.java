package com.fps.ai;

import com.jme3.math.Vector3f;

import java.util.List;

/**
 * Static utility methods for path post-processing and coordinate conversion.
 *
 * <p>This class provides helper methods that operate on paths returned by
 * {@link Pathfinder} implementations. It is intentionally a utility class
 * with only static methods — it cannot be instantiated.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-013-27: Path utility class for post-processing</li>
 * </ul>
 */
public final class PathUtils {

    /** Prevent instantiation — utility class. */
    private PathUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Calculates the total length of a path by summing the distances between
     * consecutive waypoints.
     *
     * @param path the path to measure
     * @return the total path length in world units, or 0 if the path has
     *         fewer than 2 waypoints
     */
    public static float pathLength(List<Vector3f> path) {
        if (path == null || path.size() < 2) {
            return 0f;
        }
        float length = 0f;
        for (int i = 1; i < path.size(); i++) {
            length += path.get(i).distance(path.get(i - 1));
        }
        return length;
    }

    /**
     * Returns the number of waypoints in a path.
     *
     * @param path the path to count
     * @return the number of waypoints, or 0 if the path is null
     */
    public static int waypointCount(List<Vector3f> path) {
        return path == null ? 0 : path.size();
    }

    /**
     * Checks whether a path is valid (non-null and contains at least one
     * waypoint).
     *
     * @param path the path to check
     * @return {@code true} if the path is valid
     */
    public static boolean isValidPath(List<Vector3f> path) {
        return path != null && !path.isEmpty();
    }

    /**
     * Returns the direction vector from one waypoint to the next, normalized.
     * If the waypoints are at the same position, returns a zero vector.
     *
     * @param from the starting waypoint
     * @param to   the target waypoint
     * @return the normalized direction vector
     */
    public static Vector3f direction(Vector3f from, Vector3f to) {
        Vector3f dir = to.subtract(from);
        float length = dir.length();
        if (length < 1e-6f) {
            return Vector3f.ZERO.clone();
        }
        return dir.divideLocal(length);
    }

    /**
     * Converts grid coordinates to world-space position using the given grid.
     * This is a convenience wrapper around {@link Grid2D#gridToWorld(int, int)}.
     *
     * @param grid  the navigation grid
     * @param gridX X index in the grid
     * @param gridZ Z index in the grid
     * @return the world-space position at the center of the cell
     */
    public static Vector3f gridToWorld(Grid2D grid, int gridX, int gridZ) {
        return grid.gridToWorld(gridX, gridZ);
    }

    /**
     * Converts a world-space position to grid coordinates using the given grid.
     * This is a convenience wrapper around {@link Grid2D#worldToGrid(Vector3f)}.
     *
     * @param grid     the navigation grid
     * @param worldPos the world-space position
     * @return an array of two integers: [gridX, gridZ]
     */
    public static int[] worldToGrid(Grid2D grid, Vector3f worldPos) {
        return grid.worldToGrid(worldPos);
    }
}
