package com.lostintransportation.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.SurfaceType;

/**
 * Renders the isometric tile map for a {@link Grid}.
 * <p>
 * Tiles are drawn in painter's order (back-to-front along the diagonal depth axis)
 * so that overlapping sprites appear correctly. Each {@link SurfaceType} maps to a
 * dedicated {@link TextureRegion} loaded from the paths defined in
 * {@link com.lostintransportation.config.AssetPaths}.
 * </p>
 * <p>
 * Must be {@link #dispose() disposed} to release the {@link SpriteBatch} and all
 * loaded textures.
 * </p>
 */
public class MapRenderer implements Disposable
{
    private final SpriteBatch   batch;
    private final Texture       grassTexture;
    private final TextureRegion grassTile;
    private final Texture       waterTexture;
    private final TextureRegion waterTile;
    private final Texture       mountainTexture;
    private final TextureRegion mountainTile;

    public MapRenderer() {
        batch = new SpriteBatch();

        grassTexture = new Texture(Gdx.files.internal(AssetPaths.GRASS_ISO_SPRITE));
        grassTile    = new TextureRegion(grassTexture);

        waterTexture = new Texture(Gdx.files.internal(AssetPaths.WATER_ISO_SPRITE));
        waterTile    = new TextureRegion(waterTexture);

        mountainTexture = new Texture(Gdx.files.internal(AssetPaths.MOUNTAIN_ISO_SPRITE));
        mountainTile    = new TextureRegion(mountainTexture);
    }

    /**
     * Draws every tile in the grid using isometric projection.
     * <p>
     * Tiles are iterated in diagonal-depth order so that tiles closer to the
     * viewer are drawn on top of tiles further away. Screen coordinates are
     * derived from the supplied {@code originX}/{@code originY}, which should
     * match the values produced by {@link com.lostintransportation.view.GameCamera#getGridOriginX()}
     * and {@link com.lostintransportation.view.GameCamera#getGridOriginY()}.
     * </p>
     *
     * @param grid    the grid whose tiles should be rendered; if {@code null} the
     *                method returns immediately without drawing anything
     * @param originX x-coordinate of the top-most isometric vertex in screen pixels
     * @param originY y-coordinate of the top-most isometric vertex in screen pixels
     * @param camera  the camera whose combined projection matrix is applied to the batch
     * @throws IllegalStateException if a tile returned by the grid is {@code null}
     */
    public void renderGrid(Grid grid, float originX, float originY, OrthographicCamera camera) {
        if (grid == null) {
            return;
        }

        int rows  = grid.getHeight();
        int cols  = grid.getWidth();
        int halfW = ViewSettings.ISO_TILE_WIDTH / 2;
        int halfH = ViewSettings.ISO_TILE_H / 2;

        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        for (int depth = 0; depth < rows + cols - 1; depth++) {
            for (int col = Math.max(0, depth - rows + 1); col <= Math.min(depth, cols - 1); col++) {
                int  row  = depth - col;
                Tile tile = grid.getTileAt(row, col);
                
                if (tile == null) throw new IllegalStateException(ErrorMessages.TILE_CANNOT_BE_NULL); // not the prettiest solution, but tile should never be null anyways

                float cx = originX + (col - row) * halfW;
                float cy = originY - (col + row) * halfH;

                TextureRegion sprite = spriteFor(tile.getSurfaceType());
                int sw = sprite.getRegionWidth();
                int sh = sprite.getRegionHeight();
                batch.draw(sprite, cx - sw / 2f, cy - sh / 2f + ViewSettings.TILE_SPRITE_OFFSET_Y, sw, sh);
            }
        }
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        grassTexture.dispose();
        waterTexture.dispose();
        mountainTexture.dispose();
    }

    private TextureRegion spriteFor(SurfaceType surface) {
        return switch (surface) {
        case WATER -> waterTile;
        case MOUNTAIN -> mountainTile;
        default -> grassTile;
        };
    }
}
