package com.lostintransportation.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.City;

/**
 * Renders the road layer for each tile using a 4-bit neighbour bitmask.
 * <p>
 * The bitmask encodes which of the four cardinal isometric neighbours also carry
 * a road, and selects the matching sprite variant:
 * <pre>
 *   bit 0 (1) = NW neighbour  (row,   col-1)   cx-, cy+
 *   bit 1 (2) = NE neighbour  (row-1, col  )   cx+, cy+
 *   bit 2 (4) = SE neighbour  (row,   col+1)   cx+, cy-
 *   bit 3 (8) = SW neighbour  (row+1, col  )   cx-, cy-
 * </pre>
 * This yields 16 possible values (0–15), each mapped to a dedicated sprite via
 * {@link AssetPaths#ROAD_ISO_SPRITES}.
 * </p>
 * <p>
 * Does not own the {@link SpriteBatch}; the batch must already be open when
 * {@link #render} is called.
 * </p>
 */
public class RoadRenderer implements Disposable
{
    private final Texture[]       roadTextures = new Texture[16];
    private final TextureRegion[] roadSprites  = new TextureRegion[16];

    public RoadRenderer() {
        String[] sprites = AssetPaths.getRoadIsoSprites();
        for (int i = 0; i < 16; i++) {
            roadTextures[i] = new Texture(Gdx.files.internal(sprites[i]));
            roadSprites[i]  = new TextureRegion(roadTextures[i]);
        }
    }

    /**
     * Draws the road sprite for the given tile if it carries a road.
     *
     * @param batch the open {@link SpriteBatch} to draw into
     * @param tile  the tile to check for a road structure
     * @param row   grid row of the tile, used for neighbour lookup
     * @param col   grid column of the tile, used for neighbour lookup
     * @param grid  the grid, used to inspect neighbouring tiles
     * @param cx    screen x of the tile's isometric centre
     * @param cy    screen y of the tile's isometric centre
     */
    public void render(SpriteBatch batch, Tile tile, int row, int col, Grid grid, float cx, float cy) {
        if (!tile.hasRoad()) return;
        int mask = computeMask(row, col, grid);
        drawSprite(batch, roadSprites[mask], cx, cy);
    }

    @Override
    public void dispose() {
        for (Texture t : roadTextures) {
            if (t != null) t.dispose();
        }
    }

    /**
     * Computes the 4-bit neighbour bitmask for the road tile at (row, col).
     * A bit is set when the corresponding neighbour tile also has a road.
     */
    private int computeMask(int row, int col, Grid grid) {
        int mask = 0;
        if (isRoad(grid, row,     col - 1)) mask |= 1; // NW
        if (isRoad(grid, row - 1, col    )) mask |= 2; // NE
        if (isRoad(grid, row,     col + 1)) mask |= 4; // SE
        if (isRoad(grid, row + 1, col    )) mask |= 8; // SW
        return mask;
    }

    private boolean isRoad(Grid grid, int row, int col) {
        Tile t = grid.getTileAt(row, col);
        return t != null && (t.hasRoad() || t.getStructure() instanceof City);
    }

    private void drawSprite(SpriteBatch batch, TextureRegion sprite, float cx, float cy) {
        int sw = sprite.getRegionWidth();
        int sh = sprite.getRegionHeight();
        // Centre the road sprite on the tile's visual centre (cy + 1 matches terrain anchoring).
        batch.draw(sprite, cx - sw / 2f, cy + 1 - sh / 2f, sw, sh);
    }
}
