package com.lostintransportation.services;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.lostintransportation.config.GameSettings;

public class MapLoaderService
{
    public static int[][] toTileMap(String pngPath) {
        Pixmap pixmap = new Pixmap(Gdx.files.internal(pngPath));
        int[][] tileMap = new int[pixmap.getHeight()][pixmap.getWidth()];

        for (int y = 0; y < pixmap.getHeight(); y++) {
            for (int x = 0; x < pixmap.getWidth(); x++) {
                int rgbaHex = pixmap.getPixel(x, y);
                tileMap[y][x] = colorToTileInt(rgbaHex);
            }
        }

        pixmap.dispose();
        return tileMap;
    }

    private static int colorToTileInt(int rgbaHex) {
        return switch (rgbaHex) {
            case GameSettings.PIXELMAP_COLOR_WATER    -> GameSettings.TILE_CODE_WATER;
            case GameSettings.PIXELMAP_COLOR_MOUNTAIN -> GameSettings.TILE_CODE_MOUNTAIN;
            case GameSettings.PIXELMAP_COLOR_CITY     -> GameSettings.TILE_CODE_CITY;
            case GameSettings.PIXELMAP_COLOR_MINE     -> GameSettings.TILE_CODE_MINE;
            case GameSettings.PIXELMAP_COLOR_FACTORY  -> GameSettings.TILE_CODE_FACTORY;
            case GameSettings.PIXELMAP_COLOR_FARM     -> GameSettings.TILE_CODE_FARM;
            case GameSettings.PIXELMAP_COLOR_BAKERY   -> GameSettings.TILE_CODE_BAKERY;
            case GameSettings.PIXELMAP_COLOR_BUTCHERY -> GameSettings.TILE_CODE_BUTCHERY;
            case GameSettings.PIXELMAP_COLOR_ROAD          -> GameSettings.TILE_CODE_ROAD;
            case GameSettings.PIXELMAP_COLOR_FOREST_LEVEL1 -> GameSettings.TILE_CODE_FOREST_LEVEL1;
            case GameSettings.PIXELMAP_COLOR_FOREST_LEVEL2 -> GameSettings.TILE_CODE_FOREST_LEVEL2;
            case GameSettings.PIXELMAP_COLOR_FOREST_LEVEL3 -> GameSettings.TILE_CODE_FOREST_LEVEL3;
            case GameSettings.PIXELMAP_COLOR_FOREST_LEVEL4 -> GameSettings.TILE_CODE_FOREST_LEVEL4;
            default                                        -> GameSettings.TILE_CODE_BARREN;
        };
    }
}
