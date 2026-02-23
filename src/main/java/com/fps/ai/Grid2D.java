package com.fps.ai;

import com.jme3.bounding.BoundingBox;
import com.jme3.bounding.BoundingVolume;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

/**
 * A 2D navigation grid over the XZ plane where each cell is either walkable
 * or blocked. The grid is used by pathfinding algorithms to compute
 * obstacle-free routes.
 *
 * <p>The grid covers a rectangular area in world space. Each cell is a square
 * of configurable size (default 0.5 world units). Cells are indexed by
 * integer coordinates (gridX, gridZ) where (0,0) corresponds to the
 * minimum corner of the covered area.
 *
 * <p>Grid construction from scene-graph inspection (REQ-013-21): the grid
 * can be built by traversing a {@link Node} hierarchy, finding
 * {@link Geometry} bounding boxes, and marking cells that intersect
 * obstacle geometry as blocked. An entity radius buffer is applied around
 * blocked cells to prevent NPCs from clipping through obstacles.
 *
 * <p>The map is flat (XZ plane, Y ignored). Ground plane is 60x60 centered
 * at origin (from -30 to +30 on both X and Z).
 *
 * <p>Requirements addressed:
 * <ul>
 *   <li>REQ-013-02: 2D navigation grid with walkable/blocked cells</li>
 *   <li>REQ-013-03: Configurable cell size (default 0.5 units)</li>
 *   <li>REQ-013-21: Grid built from scene-graph inspection</li>
 *   <li>REQ-013-04: NPC radius buffer around blocked cells</li>
 * </ul>
 */
public class Grid2D {

    /** Default cell size in world units. */
    public static final float DEFAULT_CELL_SIZE = 0.5f;

    /** Default entity radius buffer in world units. */
    public static final float DEFAULT_ENTITY_RADIUS = 0.4f;

    /** Default ground half-extent — map spans from -30 to +30. */
    private static final float DEFAULT_GROUND_HALF_EXTENT = 30f;

    private final int width;
    private final int height;
    private final float cellSize;
    private final float originX;
    private final float originZ;

    /**
     * Walkability grid. {@code true} means blocked, {@code false} means
     * walkable. Indexed as {@code blocked[x][z]}.
     */
    private final boolean[][] blocked;

    // ------------------------------------------------------------------ //
    //  Constructors
    // ------------------------------------------------------------------ //

    /**
     * Creates a grid with the specified dimensions and cell size. All cells
     * are initially walkable. The grid origin is set so that (0,0) in world
     * space maps to the center of the grid.
     *
     * <p>This constructor is intended for testing — callers can manually
     * mark cells as blocked after construction.
     *
     * @param width    number of cells along the X axis
     * @param height   number of cells along the Z axis
     * @param cellSize size of each cell in world units
     */
    public Grid2D(int width, int height, float cellSize) {
        this.width = width;
        this.height = height;
        this.cellSize = cellSize;
        this.originX = -(width * cellSize) / 2f;
        this.originZ = -(height * cellSize) / 2f;
        this.blocked = new boolean[width][height];
    }

    /**
     * Creates a grid by inspecting the scene graph rooted at the given
     * {@link Node}. The grid covers the standard 60x60 ground plane
     * (from -30 to +30 on both X and Z) with the given cell size.
     *
     * <p>Construction process:
     * <ol>
     *   <li>Traverse the node hierarchy using depth-first traversal</li>
     *   <li>For each {@link Geometry}, get its world bound as a
     *       {@link BoundingBox}</li>
     *   <li>Convert the bounding box to grid coordinates and mark
     *       intersecting cells as blocked</li>
     *   <li>Apply the entity radius buffer — cells within the buffer
     *       distance of any blocked cell are also marked blocked</li>
     * </ol>
     *
     * <p>The ground plane itself is excluded from blocking: only geometry
     * whose bounding box extends above Y = 0.2 is considered an obstacle.
     * This prevents the ground and building floors from blocking the grid.
     *
     * @param sceneRoot    the root node of the scene to inspect
     * @param cellSize     size of each cell in world units
     * @param entityRadius buffer distance around obstacles in world units
     */
    public Grid2D(Node sceneRoot, float cellSize, float entityRadius) {
        float groundHalfExtent = DEFAULT_GROUND_HALF_EXTENT;
        this.cellSize = cellSize;
        this.originX = -groundHalfExtent;
        this.originZ = -groundHalfExtent;
        this.width = (int) Math.ceil((2 * groundHalfExtent) / cellSize);
        this.height = (int) Math.ceil((2 * groundHalfExtent) / cellSize);
        this.blocked = new boolean[width][height];

        // Step 1: Mark cells blocked by geometry bounding boxes
        sceneRoot.depthFirstTraversal(spatial -> {
            if (spatial instanceof Geometry) {
                markGeometryBlocked((Geometry) spatial);
            }
        });

        // Step 2: Apply entity radius buffer — expand blocked regions
        applyEntityRadiusBuffer(entityRadius);
    }

    // ------------------------------------------------------------------ //
    //  Scene-graph inspection helpers
    // ------------------------------------------------------------------ //

    /**
     * Marks grid cells as blocked based on a geometry's world bounding box.
     * Only geometry whose bounding box extends above Y = 0.2 is considered
     * an obstacle (this excludes ground planes and building floors).
     */
    private void markGeometryBlocked(Geometry geometry) {
        BoundingVolume worldBound = geometry.getWorldBound();
        if (worldBound == null || worldBound.getType() != BoundingVolume.Type.AABB) {
            return;
        }

        BoundingBox bbox = (BoundingBox) worldBound;

        // Skip geometry that is essentially flat on the ground (ground plane,
        // building floors) — only geometry with meaningful vertical extent is
        // an obstacle for XZ-plane navigation.
        float topY = bbox.getCenter().y + bbox.getYExtent();
        if (topY < 0.2f) {
            return;
        }

        // Skip geometry that is entirely above ground level (roofs, lintels
        // high above doorway height). Only geometry whose bottom edge is
        // below a walkable height threshold blocks ground navigation.
        float bottomY = bbox.getCenter().y - bbox.getYExtent();
        if (bottomY > 2.0f) {
            return;
        }

        // Convert bounding box XZ extents to grid coordinates
        float minX = bbox.getCenter().x - bbox.getXExtent();
        float maxX = bbox.getCenter().x + bbox.getXExtent();
        float minZ = bbox.getCenter().z - bbox.getZExtent();
        float maxZ = bbox.getCenter().z + bbox.getZExtent();

        int gridMinX = worldToGridX(minX);
        int gridMaxX = worldToGridX(maxX);
        int gridMinZ = worldToGridZ(minZ);
        int gridMaxZ = worldToGridZ(maxZ);

        // Clamp to grid bounds
        gridMinX = Math.max(0, gridMinX);
        gridMaxX = Math.min(width - 1, gridMaxX);
        gridMinZ = Math.max(0, gridMinZ);
        gridMaxZ = Math.min(height - 1, gridMaxZ);

        for (int x = gridMinX; x <= gridMaxX; x++) {
            for (int z = gridMinZ; z <= gridMaxZ; z++) {
                blocked[x][z] = true;
            }
        }
    }

    /**
     * Expands blocked regions by the entity radius buffer. Any walkable cell
     * within the buffer distance of a blocked cell is also marked blocked.
     * This prevents NPCs from clipping through obstacles.
     */
    private void applyEntityRadiusBuffer(float entityRadius) {
        if (entityRadius <= 0f) {
            return;
        }

        int bufferCells = (int) Math.ceil(entityRadius / cellSize);

        // Copy the current blocked state — we expand from the original
        boolean[][] original = new boolean[width][height];
        for (int x = 0; x < width; x++) {
            System.arraycopy(blocked[x], 0, original[x], 0, height);
        }

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < height; z++) {
                if (original[x][z]) {
                    // Mark surrounding cells as blocked
                    for (int dx = -bufferCells; dx <= bufferCells; dx++) {
                        for (int dz = -bufferCells; dz <= bufferCells; dz++) {
                            int nx = x + dx;
                            int nz = z + dz;
                            if (nx >= 0 && nx < width && nz >= 0 && nz < height) {
                                blocked[nx][nz] = true;
                            }
                        }
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  Public API
    // ------------------------------------------------------------------ //

    /**
     * Returns whether the cell at the given grid coordinates is walkable.
     *
     * @param gridX X index in the grid
     * @param gridZ Z index in the grid
     * @return {@code true} if the cell is walkable, {@code false} if blocked
     *         or out of bounds
     */
    public boolean isWalkable(int gridX, int gridZ) {
        if (gridX < 0 || gridX >= width || gridZ < 0 || gridZ >= height) {
            return false;
        }
        return !blocked[gridX][gridZ];
    }

    /**
     * Sets a cell as blocked or walkable. Intended for testing and manual
     * grid construction.
     *
     * @param gridX   X index in the grid
     * @param gridZ   Z index in the grid
     * @param isBlocked {@code true} to mark the cell as blocked
     */
    public void setBlocked(int gridX, int gridZ, boolean isBlocked) {
        if (gridX >= 0 && gridX < width && gridZ >= 0 && gridZ < height) {
            blocked[gridX][gridZ] = isBlocked;
        }
    }

    /**
     * Converts a world-space position to grid coordinates.
     *
     * @param worldPos the world-space position (only X and Z are used)
     * @return an array of two integers: [gridX, gridZ]
     */
    public int[] worldToGrid(Vector3f worldPos) {
        int gx = worldToGridX(worldPos.x);
        int gz = worldToGridZ(worldPos.z);
        return new int[]{gx, gz};
    }

    /**
     * Converts grid coordinates to a world-space position. The returned
     * position is at the center of the cell, at Y = 0.
     *
     * @param gridX X index in the grid
     * @param gridZ Z index in the grid
     * @return the world-space position at the center of the cell
     */
    public Vector3f gridToWorld(int gridX, int gridZ) {
        float wx = originX + (gridX + 0.5f) * cellSize;
        float wz = originZ + (gridZ + 0.5f) * cellSize;
        return new Vector3f(wx, 0f, wz);
    }

    /**
     * Returns the number of cells along the X axis.
     *
     * @return the grid width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the number of cells along the Z axis.
     *
     * @return the grid height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * Returns the cell size in world units.
     *
     * @return the cell size
     */
    public float getCellSize() {
        return cellSize;
    }

    // ------------------------------------------------------------------ //
    //  Internal coordinate conversion
    // ------------------------------------------------------------------ //

    private int worldToGridX(float worldX) {
        return (int) Math.floor((worldX - originX) / cellSize);
    }

    private int worldToGridZ(float worldZ) {
        return (int) Math.floor((worldZ - originZ) / cellSize);
    }
}
