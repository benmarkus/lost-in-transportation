package com.lostintransportation.view.components;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;

/**
 * Converts a screen-space mouse click into the grid {@link Tile} that was
 * visually selected.
 */
public class Raycaster
{
    /**
     * Returns the grid tile that the player clicked on.
     *
     * @param screenX  raw screen X from libGDX input
     * @param screenY  raw screen Y from libGDX input
     * @param camera   the game's orthographic camera
     * @param grid     the current tile grid
     * @param originX  isometric grid origin X
     * @param originY  isometric grid origin Y
     * @return the picked {@link Tile}, or {@code null} if the click is outside the grid
     */
    public static Tile pickTile(int screenX, int screenY, OrthographicCamera camera, Grid grid, float originX, float originY) {
        Vector3 wp = camera.unproject(new Vector3(screenX, screenY, 0));
        float wx = wp.x;
        float wy = wp.y;

        int halfW = ViewSettings.ISO_TILE_WIDTH / 2;
        int halfH = ViewSettings.ISO_TILE_H     / 2;

        float u = (wx - originX) / halfW;
        float v = (originY - wy) / halfH;

        int baseRow = Math.round((v - u) * 0.5f);
        int baseCol = Math.round((v + u) * 0.5f);

        int rows = grid.getHeight();
        int cols = grid.getWidth();

        for (int delta = ViewSettings.MAX_DEPTH_LOOKAHEAD; delta >= 0; delta--) {
            for (int dr = 0; dr <= delta; dr++) {
                int r = baseRow + delta - dr;
                int c = baseCol + dr;

                if (r < 0 || r >= rows || c < 0 || c >= cols) continue;

                Tile tile = grid.getTileAt(r, c);
                if (tile == null) continue;

                float cx     = originX + (c - r) * halfW;
                float cy     = originY - (c + r) * halfH;
                if (hitsTile(wx, wy, cx, cy, halfW, halfH)) {
                    return tile;
                }
            }
        }

        if (baseRow >= 0 && baseRow < rows && baseCol >= 0 && baseCol < cols) {
            return grid.getTileAt(baseRow, baseCol);
        }
        return null;
    }

    private static boolean hitsTile(float wx, float wy, float cx, float cy, int halfW, int halfH) {
        float localX = wx - cx;
        float localY = wy - cy;
        return isInsideDiamond(localX, localY, halfW, halfH);
    }

    private static boolean isInsideDiamond(float localX, float localY, int halfW, int halfH) {
        return Math.abs(localX) / halfW + Math.abs(localY) / halfH <= 1f;
    }
}

