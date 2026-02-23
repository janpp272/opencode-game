package com.fps.ai;

import com.jme3.math.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * A* pathfinding implementation that finds shortest obstacle-free paths on a
 * {@link Grid2D} navigation grid.
 *
 * <p>This class implements the {@link Pathfinder} interface, accepting start
 * and goal positions in world coordinates and returning an ordered list of
 * waypoints. The A* algorithm uses an 8-connected grid (diagonal movement
 * allowed) with Chebyshev distance as the heuristic function.
 *
 * <p>Path smoothing (P2, REQ-013-22) is applied automatically to remove
 * unnecessary intermediate waypoints — collinear points are eliminated for
 * more natural NPC movement.
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-013-01: Pathfinder interface implementation</li>
 *   <li>REQ-013-02: A* search on Grid2D</li>
 *   <li>REQ-013-22: Path smoothing (collinear waypoint removal)</li>
 * </ul>
 */
public class AStarPathfinder implements Pathfinder {

    private final Grid2D grid;

    /** Cost of moving to an orthogonal neighbor. */
    private static final float ORTHOGONAL_COST = 1.0f;

    /** Cost of moving to a diagonal neighbor. */
    private static final float DIAGONAL_COST = 1.414f;

    /**
     * The 8 directions for neighbor exploration: 4 cardinal + 4 diagonal.
     * Each entry is {dx, dz}.
     */
    private static final int[][] DIRECTIONS = {
            {0, 1}, {0, -1}, {1, 0}, {-1, 0},   // cardinal
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}   // diagonal
    };

    /**
     * Creates a new A* pathfinder operating on the given grid.
     *
     * @param grid the navigation grid to search
     */
    public AStarPathfinder(Grid2D grid) {
        this.grid = grid;
    }

    /**
     * Finds the shortest obstacle-free path from start to goal using A*
     * search. The path is returned as a list of world-coordinate waypoints
     * with collinear points removed (path smoothing).
     *
     * @param start the starting world-space position
     * @param goal  the target world-space position
     * @return an ordered list of waypoints, or an empty list if no path exists
     */
    @Override
    public List<Vector3f> findPath(Vector3f start, Vector3f goal) {
        int[] startGrid = grid.worldToGrid(start);
        int[] goalGrid = grid.worldToGrid(goal);

        int startX = startGrid[0];
        int startZ = startGrid[1];
        int goalX = goalGrid[0];
        int goalZ = goalGrid[1];

        // If start or goal is not walkable, no path exists
        if (!grid.isWalkable(startX, startZ) || !grid.isWalkable(goalX, goalZ)) {
            return Collections.emptyList();
        }

        // If start equals goal, return single point
        if (startX == goalX && startZ == goalZ) {
            List<Vector3f> result = new ArrayList<>();
            result.add(grid.gridToWorld(startX, startZ));
            return result;
        }

        // A* data structures
        PriorityQueue<AStarNode> openSet = new PriorityQueue<>();
        Map<Long, AStarNode> allNodes = new HashMap<>();

        AStarNode startNode = new AStarNode(startX, startZ);
        startNode.gCost = 0f;
        startNode.hCost = heuristic(startX, startZ, goalX, goalZ);
        startNode.fCost = startNode.gCost + startNode.hCost;

        openSet.add(startNode);
        allNodes.put(nodeKey(startX, startZ), startNode);

        while (!openSet.isEmpty()) {
            AStarNode current = openSet.poll();

            // Skip if already processed with a better cost
            if (current.closed) {
                continue;
            }
            current.closed = true;

            // Goal reached — reconstruct path
            if (current.x == goalX && current.z == goalZ) {
                List<Vector3f> path = reconstructPath(current);
                return smoothPath(path);
            }

            // Explore neighbors
            for (int[] dir : DIRECTIONS) {
                int nx = current.x + dir[0];
                int nz = current.z + dir[1];

                if (!grid.isWalkable(nx, nz)) {
                    continue;
                }

                // For diagonal moves, check that both adjacent orthogonal
                // cells are walkable to prevent corner-cutting
                if (dir[0] != 0 && dir[1] != 0) {
                    if (!grid.isWalkable(current.x + dir[0], current.z)
                            || !grid.isWalkable(current.x, current.z + dir[1])) {
                        continue;
                    }
                }

                float moveCost = (dir[0] != 0 && dir[1] != 0)
                        ? DIAGONAL_COST : ORTHOGONAL_COST;
                float tentativeG = current.gCost + moveCost;

                long key = nodeKey(nx, nz);
                AStarNode neighbor = allNodes.get(key);

                if (neighbor == null) {
                    neighbor = new AStarNode(nx, nz);
                    neighbor.gCost = tentativeG;
                    neighbor.hCost = heuristic(nx, nz, goalX, goalZ);
                    neighbor.fCost = neighbor.gCost + neighbor.hCost;
                    neighbor.parent = current;
                    allNodes.put(key, neighbor);
                    openSet.add(neighbor);
                } else if (!neighbor.closed && tentativeG < neighbor.gCost) {
                    neighbor.gCost = tentativeG;
                    neighbor.fCost = neighbor.gCost + neighbor.hCost;
                    neighbor.parent = current;
                    // Re-add to priority queue with updated cost
                    openSet.add(neighbor);
                }
            }
        }

        // No path found
        return Collections.emptyList();
    }

    // ------------------------------------------------------------------ //
    //  Heuristic
    // ------------------------------------------------------------------ //

    /**
     * Chebyshev distance heuristic for 8-connected grid. This is admissible
     * and consistent for grids allowing diagonal movement.
     */
    private float heuristic(int x1, int z1, int x2, int z2) {
        int dx = Math.abs(x1 - x2);
        int dz = Math.abs(z1 - z2);
        return ORTHOGONAL_COST * Math.max(dx, dz)
                + (DIAGONAL_COST - ORTHOGONAL_COST) * Math.min(dx, dz);
    }

    // ------------------------------------------------------------------ //
    //  Path reconstruction
    // ------------------------------------------------------------------ //

    /**
     * Reconstructs the path from the goal node back to the start by following
     * parent pointers, then reverses it to start-to-goal order.
     */
    private List<Vector3f> reconstructPath(AStarNode goalNode) {
        List<Vector3f> path = new ArrayList<>();
        AStarNode current = goalNode;
        while (current != null) {
            path.add(grid.gridToWorld(current.x, current.z));
            current = current.parent;
        }
        Collections.reverse(path);
        return path;
    }

    // ------------------------------------------------------------------ //
    //  Path smoothing (P2, REQ-013-22)
    // ------------------------------------------------------------------ //

    /**
     * Removes collinear intermediate waypoints from the path. If three
     * consecutive waypoints lie on the same line (same direction vector),
     * the middle one is removed.
     *
     * @param path the raw path from A* reconstruction
     * @return the smoothed path with collinear points removed
     */
    List<Vector3f> smoothPath(List<Vector3f> path) {
        if (path.size() <= 2) {
            return path;
        }

        List<Vector3f> smoothed = new ArrayList<>();
        smoothed.add(path.get(0));

        for (int i = 1; i < path.size() - 1; i++) {
            Vector3f prev = path.get(i - 1);
            Vector3f curr = path.get(i);
            Vector3f next = path.get(i + 1);

            // Direction from prev to curr
            float dx1 = curr.x - prev.x;
            float dz1 = curr.z - prev.z;

            // Direction from curr to next
            float dx2 = next.x - curr.x;
            float dz2 = next.z - curr.z;

            // If direction changes, keep this waypoint
            if (!isCollinear(dx1, dz1, dx2, dz2)) {
                smoothed.add(curr);
            }
        }

        smoothed.add(path.get(path.size() - 1));
        return smoothed;
    }

    /**
     * Checks if two direction vectors are collinear (same direction).
     * Uses cross product — if zero, the directions are collinear.
     */
    private boolean isCollinear(float dx1, float dz1, float dx2, float dz2) {
        float cross = dx1 * dz2 - dz1 * dx2;
        return Math.abs(cross) < 1e-6f;
    }

    // ------------------------------------------------------------------ //
    //  Internal data structures
    // ------------------------------------------------------------------ //

    /**
     * Generates a unique key for a grid position for use in hash maps.
     */
    private long nodeKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    /**
     * Internal node representation for A* search. Stores grid position,
     * cost values, and parent pointer for path reconstruction.
     */
    private static class AStarNode implements Comparable<AStarNode> {
        final int x;
        final int z;
        float gCost = Float.MAX_VALUE;
        float hCost;
        float fCost = Float.MAX_VALUE;
        AStarNode parent;
        boolean closed;

        AStarNode(int x, int z) {
            this.x = x;
            this.z = z;
        }

        @Override
        public int compareTo(AStarNode other) {
            return Float.compare(this.fCost, other.fCost);
        }
    }
}
