package com.fps.ai;

import com.jme3.math.Vector3f;

import java.util.List;

/**
 * Contract for pathfinding algorithms that compute obstacle-free routes
 * between two world-space positions.
 *
 * <p>Implementations accept a start and goal position in world coordinates
 * and return an ordered list of waypoints describing the path. If no valid
 * path exists (e.g., one of the positions is inside a blocked region), an
 * empty list is returned.
 *
 * <p>This is a single-method functional interface, intentionally minimal
 * to allow future algorithm swapping (e.g., NavMesh) without changing
 * consumers (ADR-009 Decision 1).
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-013-01: Pathfinding interface for NPC navigation</li>
 * </ul>
 */
@FunctionalInterface
public interface Pathfinder {

    /**
     * Finds an obstacle-free path from the start position to the goal position.
     *
     * @param start the starting world-space position
     * @param goal  the target world-space position
     * @return an ordered list of waypoints in world coordinates, or an empty
     *         list if no path exists
     */
    List<Vector3f> findPath(Vector3f start, Vector3f goal);
}
