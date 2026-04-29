package com.lostintransportation.services.mapgeneration;

import com.lostintransportation.config.GameSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class ProceduralMapService {

    private static final int[] REQUIRED_SITE_CODES = buildRequiredSiteCodes();

    private ProceduralMapService() {
        throw new IllegalStateException();
    }

    public static int[][] generateDefaultMap() {
        return generate(
            GameSettings.PROCEDURAL_DEFAULT_MAP_SIZE,
            GameSettings.PROCEDURAL_DEFAULT_MAP_SIZE,
            System.currentTimeMillis()
        );
    }

    public static int[][] generate(int height, int width, long seed) {
        if (height < 20 || width < 20) {
            throw new IllegalArgumentException("Map size must be at least 20x20.");
        }

        for (int i = 0; i < GameSettings.PROCEDURAL_GENERATION_MAX_ATTEMPTS; i++) {
            long   attemptSeed = seed + i * 7919L;
            int[][] map        = ProceduralTerrainGenerator.createBaseTerrain(height, width, attemptSeed);
            List<SitePlacement> placements = ProceduralSitePlacer.placeEconomySites(map, attemptSeed, REQUIRED_SITE_CODES);

            if (placements == null) continue;

            if (ProceduralMapValidator.isPlayable(map, placements)) {
                return map;
            }
        }

        return createFallbackMap(height, width, seed);
    }

    private static int[][] createFallbackMap(int height, int width, long seed) {
        int[][] map    = new int[height][width];
        Random  random = new Random(seed);

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (row == 0 || col == 0 || row == height - 1 || col == width - 1) {
                    map[row][col] = GameSettings.TILE_CODE_WATER;
                } else if (random.nextDouble() < GameSettings.PROCEDURAL_FALLBACK_FOREST_CHANCE) {
                    map[row][col] = GameSettings.TILE_CODE_FOREST_LEVEL1
                        + random.nextInt(GameSettings.PROCEDURAL_FALLBACK_FOREST_LEVEL_COUNT);
                } else {
                    map[row][col] = GameSettings.TILE_CODE_BARREN;
                }
            }
        }

        return map;
    }

    private static int[] buildRequiredSiteCodes() {
        int total = GameSettings.PROCEDURAL_CITY_COUNT
            + GameSettings.PROCEDURAL_MINE_COUNT
            + GameSettings.PROCEDURAL_FACTORY_COUNT
            + GameSettings.PROCEDURAL_FARM_COUNT
            + GameSettings.PROCEDURAL_BAKERY_COUNT
            + GameSettings.PROCEDURAL_BUTCHERY_COUNT;
        List<Integer> codes = new ArrayList<>(total);
        addCodes(codes, GameSettings.TILE_CODE_CITY,     GameSettings.PROCEDURAL_CITY_COUNT);
        addCodes(codes, GameSettings.TILE_CODE_MINE,     GameSettings.PROCEDURAL_MINE_COUNT);
        addCodes(codes, GameSettings.TILE_CODE_FACTORY,  GameSettings.PROCEDURAL_FACTORY_COUNT);
        addCodes(codes, GameSettings.TILE_CODE_FARM,     GameSettings.PROCEDURAL_FARM_COUNT);
        addCodes(codes, GameSettings.TILE_CODE_BAKERY,   GameSettings.PROCEDURAL_BAKERY_COUNT);
        addCodes(codes, GameSettings.TILE_CODE_BUTCHERY, GameSettings.PROCEDURAL_BUTCHERY_COUNT);

        int[] result = new int[codes.size()];
        for (int i = 0; i < codes.size(); i++) result[i] = codes.get(i);
        return result;
    }

    private static void addCodes(List<Integer> target, int tileCode, int count) {
        for (int i = 0; i < count; i++) target.add(tileCode);
    }
}
