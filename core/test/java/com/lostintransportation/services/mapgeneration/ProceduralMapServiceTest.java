package com.lostintransportation.services.mapgeneration;

import com.lostintransportation.config.GameSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProceduralMapServiceTest {

    @Test
    void generate_sameSeed_returnsSameMap() {
        int[][] mapA = ProceduralMapService.generate(64, 64, 123456789L);
        int[][] mapB = ProceduralMapService.generate(64, 64, 123456789L);

        assertEquals(mapA.length, mapB.length);
        assertEquals(mapA[0].length, mapB[0].length);
        for (int row = 0; row < mapA.length; row++) {
            assertArrayEquals(mapA[row], mapB[row]);
        }
    }

    @Test
    void generateDefaultMap_returnsConfiguredSize() {
        int[][] map = ProceduralMapService.generateDefaultMap();

        assertEquals(GameSettings.PROCEDURAL_DEFAULT_MAP_SIZE, map.length);
        assertEquals(GameSettings.PROCEDURAL_DEFAULT_MAP_SIZE, map[0].length);
    }

    @Test
    void generate_smallSize_throws() {
        assertThrows(IllegalArgumentException.class, () -> ProceduralMapService.generate(19, 20, 1L));
        assertThrows(IllegalArgumentException.class, () -> ProceduralMapService.generate(20, 19, 1L));
    }

    @Test
    void generate_containsOnlyKnownTileCodes() {
        int[][] map = ProceduralMapService.generate(64, 64, 20260429L);

        for (int[] row : map) {
            for (int tile : row) {
                assertTrue(isKnownTileCode(tile));
            }
        }
    }

    @Test
    void generate_multipleSeeds_alwaysProducesKnownTileCodesAndExpectedSize() {
        int height = 48;
        int width = 72;

        for (long seed = 1; seed <= 25; seed++) {
            int[][] map = ProceduralMapService.generate(height, width, seed);
            assertEquals(height, map.length);
            assertEquals(width, map[0].length);
            for (int[] row : map) {
                for (int tile : row) {
                    assertTrue(isKnownTileCode(tile));
                }
            }
        }
    }

    @Test
    void generate_rectangularMap_respectsRequestedDimensions() {
        int[][] map = ProceduralMapService.generate(20, 31, 424242L);

        assertEquals(20, map.length);
        assertEquals(31, map[0].length);
    }

    @Test
    void generate_differentSeeds_producesDifferentLayouts() {
        int[][] mapA = ProceduralMapService.generate(64, 64, 1111L);
        int[][] mapB = ProceduralMapService.generate(64, 64, 2222L);

        assertNotEquals(mapFingerprint(mapA), mapFingerprint(mapB));
    }

    @Test
    void generate_initialMapContainsNoRoadTiles() {
        int[][] map = ProceduralMapService.generate(64, 64, 9001L);

        assertEquals(0, countTiles(map, GameSettings.TILE_CODE_ROAD));
    }

    @Test
    void generate_mapContainsTerrainVariation() {
        int[][] map = ProceduralMapService.generate(64, 64, 7777L);

        int distinctTileCodes = countDistinctTileCodes(map);
        assertTrue(distinctTileCodes >= 2);
    }

    private static long mapFingerprint(int[][] map) {
        long hash = 1469598103934665603L;
        for (int[] row : map) {
            for (int tile : row) {
                hash ^= tile;
                hash *= 1099511628211L;
            }
        }
        return hash;
    }

    private static int countTiles(int[][] map, int tileCode) {
        int count = 0;
        for (int[] row : map) {
            for (int tile : row) {
                if (tile == tileCode) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int countDistinctTileCodes(int[][] map) {
        boolean[] seen = new boolean[13];
        int distinct = 0;

        for (int[] row : map) {
            for (int tile : row) {
                int idx = tileToIndex(tile);
                if (idx >= 0 && !seen[idx]) {
                    seen[idx] = true;
                    distinct++;
                }
            }
        }

        return distinct;
    }

    private static int tileToIndex(int tile) {
        return switch (tile) {
            case GameSettings.TILE_CODE_WATER -> 0;
            case GameSettings.TILE_CODE_BARREN -> 1;
            case GameSettings.TILE_CODE_MOUNTAIN -> 2;
            case GameSettings.TILE_CODE_CITY -> 3;
            case GameSettings.TILE_CODE_MINE -> 4;
            case GameSettings.TILE_CODE_FACTORY -> 5;
            case GameSettings.TILE_CODE_FARM -> 6;
            case GameSettings.TILE_CODE_BAKERY -> 7;
            case GameSettings.TILE_CODE_BUTCHERY -> 8;
            case GameSettings.TILE_CODE_ROAD -> 9;
            case GameSettings.TILE_CODE_FOREST_LEVEL1 -> 10;
            case GameSettings.TILE_CODE_FOREST_LEVEL2 -> 11;
            case GameSettings.TILE_CODE_FOREST_LEVEL3, GameSettings.TILE_CODE_FOREST_LEVEL4 -> 12;
            default -> -1;
        };
    }

    private static boolean isKnownTileCode(int tile) {
        return tile == GameSettings.TILE_CODE_WATER
            || tile == GameSettings.TILE_CODE_BARREN
            || tile == GameSettings.TILE_CODE_MOUNTAIN
            || tile == GameSettings.TILE_CODE_CITY
            || tile == GameSettings.TILE_CODE_MINE
            || tile == GameSettings.TILE_CODE_FACTORY
            || tile == GameSettings.TILE_CODE_FARM
            || tile == GameSettings.TILE_CODE_BAKERY
            || tile == GameSettings.TILE_CODE_BUTCHERY
            || tile == GameSettings.TILE_CODE_ROAD
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL1
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL2
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL3
            || tile == GameSettings.TILE_CODE_FOREST_LEVEL4;
    }
}
