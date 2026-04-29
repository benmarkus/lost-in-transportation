package com.lostintransportation.services.mapgeneration;

import com.lostintransportation.config.GameSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Places economy sites (cities, mines, factories, etc.) onto an existing
 * terrain map.
 *
 * Sites are placed in the order supplied by {@code requiredSiteCodes}.
 * Each site must land on a buildable land block, satisfy minimum distance
 * constraints from other sites, and — for non-city sites — be within
 * the configured proximity radius of at least one city.
 */
final class ProceduralSitePlacer {

    private ProceduralSitePlacer() {
        throw new IllegalStateException();
    }

    /**
     * Attempts to place all required economy sites onto {@code map}.
     *
     * @param map               tile map to modify in place
     * @param seed              RNG seed used for candidate position selection
     * @param requiredSiteCodes ordered list of tile codes to place
     * @return a list of {@link SitePlacement} records if all sites were placed
     *         successfully, or {@code null} if any site could not be placed
     *         within the configured attempt limit
     */
    static List<SitePlacement> placeEconomySites(int[][] map, long seed, int[] requiredSiteCodes) {
        Random random = new Random(seed ^ 0x94D049BB133111EBL);
        List<SitePlacement> placements = new ArrayList<>();

        for (int siteCode : requiredSiteCodes) {
            int siteSize = ProceduralMapUtils.getSiteSize(siteCode);

            if (!tryPlaceSite(map, siteCode, siteSize, placements, random)) {
                return null;
            }
        }

        return placements;
    }

    private static boolean tryPlaceSite(int[][] map, int siteCode, int siteSize,
        List<SitePlacement> placements, Random random) {
        for (int attempt = 0; attempt < GameSettings.PROCEDURAL_SITE_PLACEMENT_ATTEMPTS; attempt++) {
            int row = 2 + random.nextInt(map.length - siteSize - 3);
            int col = 2 + random.nextInt(map[0].length - siteSize - 3);

            if (!isLandBlock(map, row, col, siteSize)) continue;
            if (!isPlacementDistanceValid(placements, siteCode, row, col, siteSize)) continue;
            if (siteCode != GameSettings.TILE_CODE_CITY
                && !isNearAnyCity(placements, row, col, siteSize, GameSettings.PROCEDURAL_SITE_CITY_PROXIMITY)) {
                continue;
            }

            ProceduralMapUtils.fillBlock(map, row, col, siteSize, siteCode);
            carveLocalAccessRing(map, row, col, siteSize);
            placements.add(new SitePlacement(siteCode, row, col, siteSize));
            return true;
        }
        return false;
    }

    private static boolean isLandBlock(int[][] map, int topRow, int leftCol, int size) {
        for (int row = topRow; row < topRow + size; row++) {
            for (int col = leftCol; col < leftCol + size; col++) {
                if (!ProceduralMapUtils.inBounds(map, row, col)) return false;
                int tile = map[row][col];
                if (tile == GameSettings.TILE_CODE_WATER
                    || tile == GameSettings.TILE_CODE_MOUNTAIN
                    || ProceduralMapUtils.isSiteCode(tile)) {
                    return false;
                }
            }
        }
        return hasBuildableAdjacent(map, topRow, leftCol, size);
    }

    private static boolean hasBuildableAdjacent(int[][] map, int topRow, int leftCol, int size) {
        for (int row = topRow - 1; row <= topRow + size; row++) {
            for (int col = leftCol - 1; col <= leftCol + size; col++) {
                if (!ProceduralMapUtils.inBounds(map, row, col)) continue;
                if (row >= topRow && row < topRow + size && col >= leftCol && col < leftCol + size) continue;
                if (ProceduralMapUtils.isBuildable(map[row][col])) return true;
            }
        }
        return false;
    }

    /**
     * Replaces water and mountain tiles immediately surrounding a newly placed
     * site block with barren land so the site has at least a one-tile
     * accessible ring around it.
     *
     * @param map     tile map to modify
     * @param topRow  top row of the site block
     * @param leftCol left column of the site block
     * @param size    side length of the site block
     */
    private static void carveLocalAccessRing(int[][] map, int topRow, int leftCol, int size) {
        for (int row = topRow - 1; row <= topRow + size; row++) {
            for (int col = leftCol - 1; col <= leftCol + size; col++) {
                if (!ProceduralMapUtils.inBounds(map, row, col)) continue;
                if (row >= topRow && row < topRow + size && col >= leftCol && col < leftCol + size) continue;
                int tile = map[row][col];
                if (tile == GameSettings.TILE_CODE_WATER || tile == GameSettings.TILE_CODE_MOUNTAIN) {
                    map[row][col] = GameSettings.TILE_CODE_BARREN;
                }
            }
        }
    }

    private static boolean isPlacementDistanceValid(List<SitePlacement> placements, int siteCode,
                                                    int row, int col, int size) {
        int centerRow = row + size / 2;
        int centerCol = col + size / 2;

        for (SitePlacement placement : placements) {
            int minDist = placement.tileCode() == GameSettings.TILE_CODE_CITY || siteCode == GameSettings.TILE_CODE_CITY
                ? GameSettings.PROCEDURAL_MIN_DISTANCE_WITH_CITY
                : GameSettings.PROCEDURAL_MIN_DISTANCE_NON_CITY;

            if (ProceduralMapUtils.manhattan(centerRow, centerCol, placement.centerRow(), placement.centerCol()) < minDist) {
                return false;
            }
        }
        return true;
    }

    private static boolean isNearAnyCity(List<SitePlacement> placements, int row, int col, int size, int maxDist) {
        int centerRow = row + size / 2;
        int centerCol = col + size / 2;

        for (SitePlacement placement : placements) {
            if (placement.tileCode() != GameSettings.TILE_CODE_CITY) continue;
            if (ProceduralMapUtils.manhattan(centerRow, centerCol, placement.centerRow(), placement.centerCol()) <= maxDist) {
                return true;
            }
        }
        return false;
    }
}
