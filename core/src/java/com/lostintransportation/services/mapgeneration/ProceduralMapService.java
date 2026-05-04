package com.lostintransportation.services.mapgeneration;

import com.lostintransportation.config.AssetPaths;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.services.MapLoaderService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Entry point for procedural map generation.
 *
 * Orchestrates terrain generation, economy-site placement, and playability
 * validation. The same {@code seed} always produces the same tile map.
 * If no valid map is found after the configured number of attempts a
 * deterministic fallback map is returned instead.
 */
public final class ProceduralMapService {

    private static final int[] REQUIRED_SITE_CODES = buildRequiredSiteCodes();

    private ProceduralMapService() {
        throw new IllegalStateException();
    }

    /**
     * Generates a square map using the default size configured in
     * {@link com.lostintransportation.config.GameSettings#PROCEDURAL_DEFAULT_MAP_SIZE}
     * and the current system time as the seed.
     *
     * @return a new tile map array
     */
    public static int[][] generateDefaultMap() {
        return generate(
            GameSettings.PROCEDURAL_DEFAULT_MAP_SIZE,
            GameSettings.PROCEDURAL_DEFAULT_MAP_SIZE,
            System.currentTimeMillis()
        );
    }

    /**
     * Generates a procedural tile map of the given dimensions.
     *
     * Attempts up to
     * {@link com.lostintransportation.config.GameSettings#PROCEDURAL_GENERATION_MAX_ATTEMPTS}
     * times to produce a playable map. Each attempt uses a derived seed so the
     * final result still depends deterministically on {@code seed}.
     * Falls back to a simple barren/forest map if all attempts fail.
     *
     * @param height number of rows; must be &ge; 20
     * @param width  number of columns; must be &ge; 20
     * @param seed   RNG seed; equal seeds always produce equal maps
     * @return a 2-D array of tile codes ({@code map[row][col]})
     * @throws IllegalArgumentException if {@code height} or {@code width} is less than 20
     */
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

    /**
     * Produces an always-available fallback map when normal generation fails.
     *
     * The primary fallback is the baked-in default map asset which already
     * contains economy elements. If loading fails for any reason, a simple
     * deterministic terrain fallback is generated as a last resort.
     *
     * @param height number of rows
     * @param width  number of columns
     * @param seed   RNG seed
     * @return a simple tile map
     */
    private static int[][] createFallbackMap(int height, int width, long seed) {
        try {
            int[][] bakedInMap = MapLoaderService.toTileMap(AssetPaths.DEFAULT_MAP);
            return fitMapToRequestedSize(bakedInMap, height, width);
        } catch (Exception ignored) {
            // Keep map generation resilient even if asset loading fails.
        }

        return createLegacyTerrainFallback(height, width, seed);
    }

    private static int[][] fitMapToRequestedSize(int[][] sourceMap, int targetHeight, int targetWidth) {
        if (sourceMap.length == targetHeight && sourceMap[0].length == targetWidth) {
            return sourceMap;
        }

        int[][] result = new int[targetHeight][targetWidth];
        int sourceHeight = sourceMap.length;
        int sourceWidth = sourceMap[0].length;

        for (int row = 0; row < targetHeight; row++) {
            for (int col = 0; col < targetWidth; col++) {
                result[row][col] = sourceMap[row % sourceHeight][col % sourceWidth];
            }
        }

        return result;
    }

    private static int[][] createLegacyTerrainFallback(int height, int width, long seed) {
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
