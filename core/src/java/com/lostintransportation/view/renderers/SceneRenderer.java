package com.lostintransportation.view.renderers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Coordinates all per-tile rendering passes for a single frame.
 * <p>
 * Tiles are iterated in painter's order (back-to-front along the diagonal depth axis)
 * so that isometric overlaps are resolved correctly. For each tile, sub-renderers are
 * called in layer order:
 * <ol>
 *   <li>{@link TerrainRenderer} — ground surface (grass / water / mountain)</li>
 *   <li>{@link RoadRenderer}    — road tiles, sprite chosen by neighbour bitmask</li>
 *   <li>{@link BuildingRenderer}— cities and economy sites</li>
 * </ol>
 * A single {@link SpriteBatch} is shared across all layers to minimise GPU state changes.
 * </p>
 * <p>
 * Must be {@link #dispose() disposed} to release all owned resources.
 * </p>
 */
public class SceneRenderer implements Disposable
{
    private final SpriteBatch       batch;
    private final TerrainRenderer   terrainRenderer;
    private final RoadRenderer      roadRenderer;
    private final GridlineRenderer  gridlineRenderer;
    private final BuildingRenderer  buildingRenderer;
    private final VehicleRenderer   vehicleRenderer;

    public SceneRenderer() {
        batch            = new SpriteBatch();
        terrainRenderer  = new TerrainRenderer();
        roadRenderer     = new RoadRenderer();
        gridlineRenderer = new GridlineRenderer();
        buildingRenderer = new BuildingRenderer();
        vehicleRenderer  = new VehicleRenderer();
    }

    /**
     * Renders the full scene for one frame.
     *
     * @param grid    the grid to render; returns immediately if {@code null}
     * @param originX x-coordinate of the top-most isometric vertex in screen pixels
     * @param originY y-coordinate of the top-most isometric vertex in screen pixels
     * @param camera  the camera whose combined projection matrix is applied to the batch
     * @throws IllegalStateException if a tile returned by the grid is {@code null}
     */
    public void renderGrid(Grid grid, float originX, float originY, OrthographicCamera camera, Set<Tile> highlightedTiles, List<Vehicle> vehicles) {
        if (grid == null) return;

        Map<Tile, List<Vehicle>> vehiclePositions = new HashMap<>();
        for (Vehicle v : vehicles) {
            if (v.getCurrentTile() != null) {
                vehiclePositions.computeIfAbsent(v.getCurrentTile(), t -> new ArrayList<>()).add(v);
            }
        }

        int rows  = grid.getHeight();
        int cols  = grid.getWidth();
        int halfW = ViewSettings.ISO_TILE_WIDTH / 2;
        int halfH = ViewSettings.ISO_TILE_H / 2;

        // Pass 1 – terrain and roads
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (int depth = 0; depth < rows + cols - 1; depth++) {
            for (int col = Math.max(0, depth - rows + 1); col <= Math.min(depth, cols - 1); col++) {
                int  row  = depth - col;
                Tile tile = grid.getTileAt(row, col);
                if (tile == null) throw new IllegalStateException(ErrorMessages.TILE_CANNOT_BE_NULL);
                float cx = originX + (col - row) * halfW;
                float cy = originY - (col + row) * halfH;
                batch.setColor(highlightedTiles.contains(tile) ? ViewSettings.SELECTED_TILE_TINT : ViewSettings.DEFAULT_TILE_TINT);
                terrainRenderer.render(batch, tile, cx, cy);
                roadRenderer.render(batch, tile, row, col, grid, cx, cy);
            }
        }
        batch.setColor(ViewSettings.DEFAULT_TILE_TINT);
        batch.end();

        // Pass 2 – buildings and vehicles interleaved in painter's order
        batch.begin();
        for (int depth = 0; depth < rows + cols - 1; depth++) {
            for (int col = Math.max(0, depth - rows + 1); col <= Math.min(depth, cols - 1); col++) {
                int  row  = depth - col;
                Tile tile = grid.getTileAt(row, col);
                if (tile == null) throw new IllegalStateException(ErrorMessages.TILE_CANNOT_BE_NULL);
                float cx = originX + (col - row) * halfW;
                float cy = originY - (col + row) * halfH;

                batch.setColor(highlightedTiles.contains(tile) ? ViewSettings.SELECTED_TILE_TINT : ViewSettings.DEFAULT_TILE_TINT);
                buildingRenderer.render(batch, tile, row, col, grid, cx, cy);

                batch.setColor(ViewSettings.DEFAULT_TILE_TINT);
                if (vehiclePositions.containsKey(tile)) {
                    for (Vehicle v : vehiclePositions.get(tile)) {
                        int dir = headingFrame(v);
                        vehicleRenderer.render(batch, v, cx + laneOffsetX(dir, halfW), cy + laneOffsetY(dir, halfH), dir);
                    }
                }
            }
        }
        batch.setColor(ViewSettings.DEFAULT_TILE_TINT);
        batch.end();

        // Pass 3 – grid lines on top of everything (ShapeRenderer, smooth)
        gridlineRenderer.render(grid, originX, originY, camera);
    }

    private static float laneOffsetX(int dir, int halfW) {
        float f = halfW * ViewSettings.VEHICLE_LANE_OFFSET;
        if (dir == ViewSettings.VEHICLE_DIR_NE) return  f;
        if (dir == ViewSettings.VEHICLE_DIR_SW) return -f;
        if (dir == ViewSettings.VEHICLE_DIR_SE) return -f * 0.5f;
        return 0;
    }

    private static float laneOffsetY(int dir, int halfH) {
        float f = halfH * ViewSettings.VEHICLE_LANE_OFFSET;
        if (dir == ViewSettings.VEHICLE_DIR_NE) return  f;
        if (dir == ViewSettings.VEHICLE_DIR_NW) return  f;
        return 0;
    }

    private int headingFrame(Vehicle v) {
        List<Tile> path = v.getCurrentPath();
        int idx = v.getPathIndex();
        if (path == null || path.size() < 2) return ViewSettings.VEHICLE_DIR_NE;

        Tile from = path.get(idx > 0 ? idx - 1 : 0);
        Tile to   = path.get(idx > 0 ? idx     : 1);

        int dr = to.getX() - from.getX();
        int dc = to.getY() - from.getY();

        if (dr < 0) return ViewSettings.VEHICLE_DIR_NE;
        if (dr > 0) return ViewSettings.VEHICLE_DIR_SW;
        if (dc > 0) return ViewSettings.VEHICLE_DIR_SE;
        if (dc < 0) return ViewSettings.VEHICLE_DIR_NW;
        return ViewSettings.VEHICLE_DIR_NE;
    }

    @Override
    public void dispose() {
        batch.dispose();
        terrainRenderer.dispose();
        roadRenderer.dispose();
        gridlineRenderer.dispose();
        buildingRenderer.dispose();
        vehicleRenderer.dispose();
    }
}
