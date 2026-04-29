package com.lostintransportation.services.mapgeneration;

import com.lostintransportation.config.GameSettings;

import java.util.List;

/**
 * Shared utility methods used across the procedural map-generation classes.
 */
final class ProceduralMapUtils {

    private ProceduralMapUtils() {
        throw new IllegalStateException();
    }

    /**
     * Returns {@code true} when {@code (row, col)} is within the map bounds.
     *
     * @param map the tile map
     * @param row row index to test
     * @param col column index to test
     * @return {@code true} if in bounds
     */
    static boolean inBounds(int[][] map, int row, int col) {
        return row >= 0 && row < map.length && col >= 0 && col < map[0].length;
    }

    /**
     * Returns {@code true} when {@code tile} is a buildable terrain type
     * (barren or any forest level) that may be paved over or built upon.
     *
     * @param tile tile code to test
     * @return {@code true} if buildable
     */
    static boolean isBuildable(int tile) {
        return tile == GameSettings.TILE_CODE_BARREN
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL1
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL2
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL3
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL4;
    }

    /**
     * Returns {@code true} when {@code tile} is an economy-site tile code
     * (city, mine, factory, farm, bakery or butchery).
     *
     * @param tile tile code to test
     * @return {@code true} if it is a site code
     */
    static boolean isSiteCode(int tile) {
        return tile == GameSettings.TILE_CODE_CITY
            || tile == GameSettings.TILE_CODE_MINE
            || tile == GameSettings.TILE_CODE_FACTORY
            || tile == GameSettings.TILE_CODE_FARM
            || tile == GameSettings.TILE_CODE_BAKERY
            || tile == GameSettings.TILE_CODE_BUTCHERY;
    }

    /**
     * Computes the Manhattan distance between two grid positions.
     *
     * @param rowA row of the first position
     * @param colA column of the first position
     * @param rowB row of the second position
     * @param colB column of the second position
     * @return {@code |rowA-rowB| + |colA-colB|}
     */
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
