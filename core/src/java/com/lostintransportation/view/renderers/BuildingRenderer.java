package com.lostintransportation.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.economysites.EconomySite;

/**
 * Renders the building layer (cities and economy sites) for each tile.
 * <p>
 * Draws nothing for tiles that carry no building. Does not own the {@link SpriteBatch};
 * the batch must already be open when {@link #render} is called.
 * </p>
 */
public class BuildingRenderer implements Disposable
{
    // PLACEHOLDER TEXTURES !!!
    private final Texture       cityTexture;
    private final TextureRegion cityTile;
    private final Texture       facilityTexture;
    private final TextureRegion facilityTile;

    public BuildingRenderer() {
        cityTexture = new Texture(Gdx.files.internal(AssetPaths.CITY_ISO_SPRITE));
        cityTile    = new TextureRegion(cityTexture);

        facilityTexture = new Texture(Gdx.files.internal(AssetPaths.FACILITY_ISO_SPRITE));
        facilityTile    = new TextureRegion(facilityTexture);
    }

    /**
     * Draws the building sprite for the given tile, if one is present.
     *
     * @param batch the open {@link SpriteBatch} to draw into
     * @param tile  the tile to inspect for a building structure
     * @param cx    screen x of the tile's isometric centre
     * @param cy    screen y of the tile's isometric centre
     */
    public void render(SpriteBatch batch, Tile tile, float cx, float cy) {
        TextureRegion sprite = spriteFor(tile);
        if (sprite == null) return;
        drawSprite(batch, sprite, cx, cy);
    }

    @Override
    public void dispose() {
        cityTexture.dispose();
        facilityTexture.dispose();
    }

    private TextureRegion spriteFor(Tile tile) {
        if (tile.getStructure() instanceof City)        return cityTile;
        if (tile.getStructure() instanceof EconomySite) return facilityTile;
        return null;
    }

    private void drawSprite(SpriteBatch batch, TextureRegion sprite, float cx, float cy) {
        int sw    = sprite.getRegionWidth();
        int sh    = sprite.getRegionHeight();
        int halfH = ViewSettings.ISO_TILE_H / 2;
        batch.draw(sprite, cx - sw / 2f, cy - halfH + ViewSettings.TILE_SPRITE_OFFSET_Y, sw, sh);
    }
}
