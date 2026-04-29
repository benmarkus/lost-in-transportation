package com.lostintransportation.services.mapgeneration;

import com.lostintransportation.config.GameSettings;

final class ProceduralTerrainGenerator {

    private ProceduralTerrainGenerator() {
        throw new IllegalStateException();
    }

    static int[][] createBaseTerrain(int height, int width, long seed) {
        int[][] map = new int[height][width];

        PerlinNoise waterNoise    = new PerlinNoise(seed ^ 0x9E3779B97F4A7C15L);
        PerlinNoise forestNoise   = new PerlinNoise(seed ^ 0xBF58476D1CE4E5B9L);
        PerlinNoise mountainNoise = new PerlinNoise(seed ^ 0xD2A98B26625EEE7BL);

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                double nx = (double) row / height;
                double ny = (double) col / width;

                double water    = PerlinNoise.fbm(waterNoise,    nx * 5.3,        ny * 5.3,        4, 2.0, 0.50);
                double forest   = PerlinNoise.fbm(forestNoise,   nx * 7.6 + 11.2, ny * 7.6 + 17.4, 4, 2.0, 0.55);
                double mountain = PerlinNoise.fbm(mountainNoise, nx * 4.1 + 5.7,  ny * 4.1 + 23.3, 5, 2.0, 0.60);

                double cx = nx - 0.5;
                double cy = ny - 0.5;
                double dist = Math.sqrt(cx * cx + cy * cy) * 1.3;
                water += dist * GameSettings.PROCEDURAL_WATER_EDGE_BIAS;

                map[row][col] = classifyTile(water, forest, mountain);
            }
        }

        return map;
    }

    private static int classifyTile(double water, double forest, double mountain) {
        if (water > GameSettings.PROCEDURAL_WATER_THRESHOLD)          return GameSettings.TILE_CODE_WATER;
        if (mountain > GameSettings.PROCEDURAL_MOUNTAIN_THRESHOLD)    return GameSettings.TILE_CODE_MOUNTAIN;
        if (forest > 0.80)                                            return GameSettings.TILE_CODE_FOREST_LEVEL4;
        if (forest > 0.70)                                            return GameSettings.TILE_CODE_FOREST_LEVEL3;
        if (forest > 0.60)                                            return GameSettings.TILE_CODE_FOREST_LEVEL2;
        if (forest > 0.52)                                            return GameSettings.TILE_CODE_FOREST_LEVEL1;
        return GameSettings.TILE_CODE_BARREN;
    }
}
