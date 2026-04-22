package com.lostintransportation.view.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Bakery;
import com.lostintransportation.model.structures.Butchery;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.structures.Factory;
import com.lostintransportation.model.structures.Farm;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Mine;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Structure;

/**
 * Renders the building layer (cities and economy sites) for each tile.
 * <p>
 * Draws nothing for tiles that carry no building. Does not own the {@link SpriteBatch};
 * the batch must already be open when {@link #render} is called.
 * </p>
 * <p>
 * Multi-tile structures ({@link Farm}, {@link Mine}) are drawn only once, anchored at the
 * SE-most tile of their footprint (the last tile in painter's order), so the sprite
 * naturally overlaps the tiles behind it.
 * </p>
 */
public class BuildingRenderer implements Disposable
{
    // PLACEHOLDER TEXTURES !!!
    private final Texture       cityTexture;
    private final TextureRegion cityTile;
    private final Texture         mountainTexture;
    private final TextureRegion   mountainTile;
    private final Texture[]       forestTextures;
    private final TextureRegion[] forestTiles;
    private final Texture       facilityTexture;
    private final TextureRegion facilityTile;
    private final Texture       stationTexture;
    private final TextureRegion stationTile;

    private final Texture       farmTexture;
    private final TextureRegion farmTile;
    private final Texture       mineTexture;
    private final TextureRegion mineTile;
    private final Texture       factoryTexture;
    private final TextureRegion factoryTile;
    private final Texture       bakeryTexture;
    private final TextureRegion bakeryTile;
    private final Texture       butcheryTexture;
    private final TextureRegion butcheryTile;

    public BuildingRenderer() {
        cityTexture = new Texture(Gdx.files.internal(AssetPaths.CITY_ISO_SPRITE));
        cityTile    = new TextureRegion(cityTexture);

        mountainTexture = new Texture(Gdx.files.internal(AssetPaths.MOUNTAIN_ISO_SPRITE));
        mountainTile    = new TextureRegion(mountainTexture);

        String[] forestPaths = {
            AssetPaths.FOREST1_ISO_SPRITE,
            AssetPaths.FOREST2_ISO_SPRITE,
            AssetPaths.FOREST3_ISO_SPRITE,
            AssetPaths.FOREST4_ISO_SPRITE,
        };
        forestTextures = new Texture[forestPaths.length];
        forestTiles    = new TextureRegion[forestPaths.length];
        for (int i = 0; i < forestPaths.length; i++) {
            forestTextures[i] = new Texture(Gdx.files.internal(forestPaths[i]));
            forestTiles[i]    = new TextureRegion(forestTextures[i]);
        }

        facilityTexture = new Texture(Gdx.files.internal(AssetPaths.FACILITY_ISO_SPRITE));
        facilityTile    = new TextureRegion(facilityTexture);

        farmTexture = new Texture(Gdx.files.internal(AssetPaths.FARM_ISO_SPRITE));
        farmTile    = new TextureRegion(farmTexture);

        mineTexture = new Texture(Gdx.files.internal(AssetPaths.MINE_ISO_SPRITE));
        mineTile    = new TextureRegion(mineTexture);

        factoryTexture = new Texture(Gdx.files.internal(AssetPaths.FACTORY_ISO_SPRITE));
        factoryTile    = new TextureRegion(factoryTexture);

        bakeryTexture = new Texture(Gdx.files.internal(AssetPaths.BAKERY_ISO_SPRITE));
        bakeryTile    = new TextureRegion(bakeryTexture);

        butcheryTexture = new Texture(Gdx.files.internal(AssetPaths.BUTCHERY_ISO_SPRITE));
        butcheryTile    = new TextureRegion(butcheryTexture);

        stationTexture = new Texture(Gdx.files.internal(AssetPaths.STATION_ISO_SPRITE));
        stationTile    = new TextureRegion(stationTexture);
    }

    /**
     * Draws the building sprite for the given tile, if one is present.
     * Multi-tile structures are drawn only when {@code (row, col)} is their anchor tile.
     *
     * @param batch the open {@link SpriteBatch} to draw into
     * @param tile  the tile to inspect for a building structure
     * @param row   grid row of this tile
     * @param col   grid column of this tile
     * @param grid  the full grid (used for neighbour look-ups)
     * @param cx    screen x of the tile's isometric centre
     * @param cy    screen y of the tile's isometric centre
     */
    public void render(SpriteBatch batch, Tile tile, int row, int col, Grid grid, float cx, float cy) {
        Structure s = tile.getStructure();
        if (s == null) return;

        if (s instanceof Farm) {
            if (isBottomAnchorTile(s, row, col, grid)) drawSprite(batch, farmTile, cx, cy);
            return;
        }
        if (s instanceof Mine) {
            if (isBottomAnchorTile(s, row, col, grid)) drawSprite(batch, mineTile, cx, cy);
            return;
        }
        if (s instanceof Factory) {
            if (isBottomAnchorTile(s, row, col, grid)) drawSprite(batch, factoryTile, cx, cy);
            return;
        }
        if (s instanceof Bakery) {
            if (isBottomAnchorTile(s, row, col, grid)) drawSprite(batch, bakeryTile, cx, cy);
            return;
        }
        if (s instanceof Butchery) {
            if (isBottomAnchorTile(s, row, col, grid)) drawSprite(batch, butcheryTile, cx, cy);
            return;
        }

        if (tile.hasStation()) {
            int sw = stationTile.getRegionWidth();
            int sh = stationTile.getRegionHeight();
            batch.draw(stationTile, cx - sw / 2f, cy + sh / 2f, sw, sh);
            return;
        }

        TextureRegion sprite = spriteFor(tile);
        if (sprite == null) return;
        drawSprite(batch, sprite, cx, cy);
    }

    @Override
    public void dispose() {
        cityTexture.dispose();
        mountainTexture.dispose();
        for (Texture t : forestTextures) t.dispose();
        facilityTexture.dispose();
        farmTexture.dispose();
        mineTexture.dispose();
        factoryTexture.dispose();
    }

    /**
     * Returns {@code true} when this tile is the SE-most (front-most in painter's order)
     * tile of a 2×2 structure — i.e. neither its SE neighbour (row, col+1) nor its
     * SW neighbour (row+1, col) belongs to the same structure instance.
     */
    private boolean isBottomAnchorTile(Structure s, int row, int col, Grid grid) {
        Tile se = grid.getTileAt(row,     col + 1);
        Tile sw = grid.getTileAt(row + 1, col    );
        return (se == null || se.getStructure() != s)
            && (sw == null || sw.getStructure() != s);
    }

    private TextureRegion spriteFor(Tile tile) {
        //these are for fallthrough placeholders (City, Bakery and BUtchery currently)
        if (tile.getStructure() instanceof Mountain)    return mountainTile;
        if (tile.getStructure() instanceof Forest f)    return forestTiles[Math.min(f.getLevel(), forestTiles.length) - 1];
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
