package com.lostintransportation.services;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;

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
import com.lostintransportation.model.structures.Water;

/**
 * Produces a {@link Pixmap} snapshot of a {@link Grid} using the same isometric
 * projection and colour palette as {@link com.lostintransportation.view.widgets.MinimapWidget}.
 *
 * The caller owns the returned {@link Pixmap} and must dispose it (and any
 * {@link com.badlogic.gdx.graphics.Texture} created from it) when no longer needed.
 */
public final class MinimapService {

    /**
     * Renders the grid into a new {@link Pixmap} of the given pixel dimensions.
     */
    public static Pixmap render(Grid grid, int width, int height) {
        if (grid == null) return new Pixmap(width, height, Pixmap.Format.RGBA8888);
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);

        int rows = grid.getHeight();
        int cols = grid.getWidth();
        if (rows <= 0 || cols <= 0) return pixmap;

        float isoScale = Math.max(1f, rows + cols);
        float halfW    = width  / isoScale;
        float halfH    = height / isoScale;
        float centerX  = width  * 0.5f;
        float centerY  = height * 0.5f;
        int   markerW  = Math.max(1, (int)(halfW * 2f + 1f));
        int   markerH  = Math.max(1, (int)(halfH * 2f + 1f));

        pixmap.setColor(ViewSettings.MINIMAP_BG_COLOR);
        pixmap.fill();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = grid.getTileAt(row, col);
                Color color = tile == null ? ViewSettings.MINIMAP_WATER_COLOR : colorFor(tile);

                int px = (int)(centerX + (col - row) * halfW) - markerW / 2;
                int py = (int)(centerY - (((rows + cols - 2f) * 0.5f) - (col + row)) * halfH) - markerH / 2;

                pixmap.setColor(color);
                pixmap.fillRectangle(px, py, markerW, markerH);
            }
        }

        return pixmap;
    }

    public static Color colorFor(Tile tile) {
        return switch (tile.getStructure()) {
            case City        e -> ViewSettings.MINIMAP_CITY_COLOR;
            case Mine        e -> ViewSettings.MINIMAP_MINE_COLOR;
            case Factory     e -> ViewSettings.MINIMAP_FACTORY_COLOR;
            case Farm        e -> ViewSettings.MINIMAP_FARM_COLOR;
            case Bakery      e -> ViewSettings.MINIMAP_BAKERY_COLOR;
            case Butchery    e -> ViewSettings.MINIMAP_BUTCHERY_COLOR;
            case EconomySite e -> ViewSettings.MINIMAP_SITE_COLOR;
            case Forest      f -> switch (f.getLevel()) {
                case 1 -> ViewSettings.MINIMAP_FOREST_COLOR_1;
                case 2 -> ViewSettings.MINIMAP_FOREST_COLOR_2;
                case 3 -> ViewSettings.MINIMAP_FOREST_COLOR_3;
                default -> ViewSettings.MINIMAP_FOREST_COLOR_4;
            };
            default            -> terrainColorFor(tile);
        };
    }

    private static Color terrainColorFor(Tile tile) {
        if (tile.hasRoad()) return ViewSettings.MINIMAP_ROAD_COLOR;
        return switch (tile.getStructure()) {
            case Water w    -> ViewSettings.MINIMAP_WATER_COLOR;
            case Mountain m -> ViewSettings.MINIMAP_MOUNTAIN_COLOR;
            default         -> ViewSettings.MINIMAP_FIELD_COLOR;
        };
    }

    private MinimapService() { throw new IllegalStateException(); }
}
