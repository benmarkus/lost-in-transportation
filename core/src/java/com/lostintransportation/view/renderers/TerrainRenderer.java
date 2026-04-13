package com.lostintransportation.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Water;

/**
 * Renders the terrain layer (grass, water, mountain) for each tile.
 * <p>
 * One sprite is drawn per tile, chosen solely by the tile's {@link com.lostintransportation.model.structures.Structure}.
 * Does not own the {@link SpriteBatch}; the batch must already be open when {@link #render} is called.
 * </p>
 */
public class TerrainRenderer implements Disposable
{
    private final Texture       grassTexture;
    private final TextureRegion grassTile;
    private final Texture       waterTexture;
    private final TextureRegion waterTile;
    private final Texture       mountainTexture;
    private final TextureRegion mountainTile;

    public TerrainRenderer() {
        grassTexture = new Texture(Gdx.files.internal(AssetPaths.GRASS_ISO_SPRITE));
        grassTile    = new TextureRegion(grassTexture);

        waterTexture = new Texture(Gdx.files.internal(AssetPaths.WATER_ISO_SPRITE));
        waterTile    = new TextureRegion(waterTexture);

        mountainTexture = new Texture(Gdx.files.internal(AssetPaths.MOUNTAIN_ISO_SPRITE));
        mountainTile    = new TextureRegion(mountainTexture);
    }

    /**
     * Draws the terrain sprite for the given tile at the supplied isometric screen coordinates.
     *
     * @param batch the open {@link SpriteBatch} to draw into
     * @param tile  the tile whose surface type determines the sprite
     * @param cx    screen x of the tile's isometric centre
     * @param cy    screen y of the tile's isometric centre
     */
    public void render(SpriteBatch batch, Tile tile, float cx, float cy) {
        drawSprite(batch, spriteFor(tile), cx, cy);
    }

    @Override
    public void dispose() {
        grassTexture.dispose();
        waterTexture.dispose();
        mountainTexture.dispose();
    }

    private TextureRegion spriteFor(Tile tile) {
        return switch (tile.getStructure()) {
            case Water w    -> waterTile;
            case Mountain m -> mountainTile;
            default         -> grassTile;
        };
    }

    private void drawSprite(SpriteBatch batch, TextureRegion sprite, float cx, float cy) {
        int sw    = sprite.getRegionWidth();
        int sh    = sprite.getRegionHeight();
        int halfH = ViewSettings.ISO_TILE_H / 2;
        batch.draw(sprite, cx - sw / 2f, cy - halfH + ViewSettings.TILE_SPRITE_OFFSET_Y, sw, sh);
    }
}
