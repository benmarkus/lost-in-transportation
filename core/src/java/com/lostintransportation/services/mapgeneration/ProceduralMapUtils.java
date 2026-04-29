package com.lostintransportation.services.mapgeneration;

import com.lostintransportation.config.GameSettings;

import java.util.List;

final class ProceduralMapUtils {

    private ProceduralMapUtils() {
        throw new IllegalStateException();
    }

    static boolean inBounds(int[][] map, int row, int col) {
        return row >= 0 && row < map.length && col >= 0 && col < map[0].length;
    }

    static boolean isBuildable(int tile) {
        return tile == GameSettings.TILE_CODE_BARREN
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL1
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL2
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL3
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL4;
    }

    static boolean isSiteCode(int tile) {
        return tile == GameSettings.TILE_CODE_CITY
            || tile == GameSettings.TILE_CODE_MINE
            || tile == GameSettings.TILE_CODE_FACTORY
            || tile == GameSettings.TILE_CODE_FARM
            || tile == GameSettings.TILE_CODE_BAKERY
            || tile == GameSettings.TILE_CODE_BUTCHERY;
    }

    static int manhattan(int rowA, int colA, int rowB, int colB) {
        return Math.abs(rowA - rowB) + Math.abs(colA - colB);
    }

    static int getSiteSize(int siteCode) {
        return siteCode == GameSettings.TILE_CODE_CITY ? 3 : 2;
    }

    static void fillBlock(int[][] map, int topRow, int leftCol, int size, int tileCode) {
        for (int row = topRow; row < topRow + size; row++) {
            for (int col = leftCol; col < leftCol + size; col++) {
                map[row][col] = tileCode;
            }
        }
    }

    static int countByCode(List<SitePlacement> placements, int tileCode) {
        int count = 0;
        for (SitePlacement site : placements) {
            if (site.tileCode() == tileCode) count++;
        }
        return count;
    }
}
