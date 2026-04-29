package com.lostintransportation.services;

import com.lostintransportation.config.GameSettings;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/**
 * Generates procedural tile maps using two Perlin noise fields:
 * one for water layout and one for forests.
 */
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
            long attemptSeed = seed + i * 7919L;
            int[][] map = createBaseTerrain(height, width, attemptSeed);
            List<SitePlacement> placements = placeEconomySites(map, attemptSeed);

            if (placements == null) {
                continue;
            }

            connectSitesWithLandCorridors(map, placements, attemptSeed);
            if (isPlayableMap(map, placements)) {
                return map;
            }
        }

        return createFallbackMap(height, width, seed);
    }

    private static int[][] createBaseTerrain(int height, int width, long seed) {
        int[][] map = new int[height][width];

        Perlin waterNoise    = new Perlin(seed ^ 0x9E3779B97F4A7C15L);
        Perlin forestNoise   = new Perlin(seed ^ 0xBF58476D1CE4E5B9L);
        Perlin mountainNoise = new Perlin(seed ^ 0xD2A98B26625EEE7BL);

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                double nx = (double) row / height;
                double ny = (double) col / width;

                double water    = fbm(waterNoise,    nx * 5.3,        ny * 5.3,        4, 2.0, 0.5);
                double forest   = fbm(forestNoise,   nx * 7.6 + 11.2, ny * 7.6 + 17.4, 4, 2.0, 0.55);
                double mountain = fbm(mountainNoise, nx * 4.1 + 5.7,  ny * 4.1 + 23.3, 5, 2.0, 0.60);

                double cx = nx - 0.5;
                double cy = ny - 0.5;
                double dist = Math.sqrt(cx * cx + cy * cy) * 1.3;
                water += dist * GameSettings.PROCEDURAL_WATER_EDGE_BIAS;

                if (water > GameSettings.PROCEDURAL_WATER_THRESHOLD) {
                    map[row][col] = GameSettings.TILE_CODE_WATER;
                } else if (mountain > GameSettings.PROCEDURAL_MOUNTAIN_THRESHOLD) {
                    map[row][col] = GameSettings.TILE_CODE_MOUNTAIN;
                } else if (forest > 0.80) {
                    map[row][col] = GameSettings.TILE_CODE_FOREST_LEVEL4;
                } else if (forest > 0.70) {
                    map[row][col] = GameSettings.TILE_CODE_FOREST_LEVEL3;
                } else if (forest > 0.60) {
                    map[row][col] = GameSettings.TILE_CODE_FOREST_LEVEL2;
                } else if (forest > 0.52) {
                    map[row][col] = GameSettings.TILE_CODE_FOREST_LEVEL1;
                } else {
                    map[row][col] = GameSettings.TILE_CODE_BARREN;
                }
            }
        }

        return map;
    }

    private static List<SitePlacement> placeEconomySites(int[][] map, long seed) {
        Random random = new Random(seed ^ 0x94D049BB133111EBL);
        List<SitePlacement> placements = new ArrayList<>();

        for (int siteCode : REQUIRED_SITE_CODES) {
            int siteSize = getSiteSize(siteCode);
            boolean placed = false;

            for (int attempt = 0; attempt < GameSettings.PROCEDURAL_SITE_PLACEMENT_ATTEMPTS; attempt++) {
                int row = 2 + random.nextInt(map.length - siteSize - 3);
                int col = 2 + random.nextInt(map[0].length - siteSize - 3);

                if (!isLandBlock(map, row, col, siteSize)) {
                    continue;
                }

                if (!isPlacementDistanceValid(placements, siteCode, row, col, siteSize)) {
                    continue;
                }

                if (siteCode != GameSettings.TILE_CODE_CITY
                    && !isNearAnyCity(placements, row, col, siteSize, GameSettings.PROCEDURAL_SITE_CITY_PROXIMITY)) {
                    continue;
                }

                fillBlock(map, row, col, siteSize, siteCode);
                carveLocalAccessRing(map, row, col, siteSize);
                placements.add(new SitePlacement(siteCode, row, col, siteSize));
                placed = true;
                break;
            }

            if (!placed) {
                return null;
            }
        }

        return placements;
    }

    private static void connectSitesWithLandCorridors(int[][] map, List<SitePlacement> placements, long seed) {
        Random random = new Random(seed ^ 0x2545F4914F6CDD1DL);
        List<SitePlacement> cities = placements.stream()
            .filter(site -> site.tileCode == GameSettings.TILE_CODE_CITY)
            .toList();

        if (cities.isEmpty()) {
            return;
        }

        SitePlacement hub = cities.get(0);

        for (SitePlacement city : cities) {
            if (city != hub) {
                carveCorridor(map, hub.centerRow(), hub.centerCol(), city.centerRow(), city.centerCol(), random);
            }
        }

        for (SitePlacement site : placements) {
            if (site.tileCode == GameSettings.TILE_CODE_CITY) {
                continue;
            }

            SitePlacement nearestCity = nearestCity(cities, site);
            carveCorridor(
                map,
                nearestCity.centerRow(),
                nearestCity.centerCol(),
                site.centerRow(),
                site.centerCol(),
                random
            );
        }
    }

    private static SitePlacement nearestCity(List<SitePlacement> cities, SitePlacement site) {
        SitePlacement best = cities.get(0);
        int bestDistance = manhattan(best.centerRow(), best.centerCol(), site.centerRow(), site.centerCol());

        for (int i = 1; i < cities.size(); i++) {
            SitePlacement candidate = cities.get(i);
            int candidateDistance = manhattan(candidate.centerRow(), candidate.centerCol(), site.centerRow(), site.centerCol());
            if (candidateDistance < bestDistance) {
                best = candidate;
                bestDistance = candidateDistance;
            }
        }

        return best;
    }

    private static void carveCorridor(int[][] map, int fromRow, int fromCol, int toRow, int toCol, Random random) {
        List<int[]> path = findLandPath(map, fromRow, fromCol, toRow, toCol);
        if (path != null) {
            for (int[] cell : path) {
                carveBuildable(map, cell[0], cell[1]);
            }
            return;
        }
        int row = fromRow;
        int col = fromCol;
        while (row != toRow || col != toCol) {
            carveBuildable(map, row, col);
            if (random.nextBoolean() && col != toCol || row == toRow) {
                col += Integer.compare(toCol, col);
            } else {
                row += Integer.compare(toRow, row);
            }
        }
        carveBuildable(map, toRow, toCol);
    }

    private static List<int[]> findLandPath(int[][] map, int fromRow, int fromCol, int toRow, int toCol) {
        int height = map.length;
        int width  = map[0].length;
        int[] parent = new int[height * width];
        Arrays.fill(parent, -1);

        int startIdx = fromRow * width + fromCol;
        int endIdx   = toRow   * width + toCol;
        parent[startIdx] = startIdx;

        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(startIdx);

        int[] dRow = {-1, 1, 0, 0};
        int[] dCol = {0, 0, -1, 1};

        outer:
        while (!queue.isEmpty()) {
            int cur = queue.poll();
            if (cur == endIdx) break;
            int r = cur / width;
            int c = cur % width;
            for (int d = 0; d < 4; d++) {
                int nr = r + dRow[d];
                int nc = c + dCol[d];
                if (nr < 0 || nr >= height || nc < 0 || nc >= width) continue;
                if (map[nr][nc] == GameSettings.TILE_CODE_WATER || map[nr][nc] == GameSettings.TILE_CODE_MOUNTAIN) continue;
                int nIdx = nr * width + nc;
                if (parent[nIdx] != -1) continue;
                parent[nIdx] = cur;
                if (nIdx == endIdx) break outer;
                queue.add(nIdx);
            }
        }

        if (parent[endIdx] == -1) return null;

        List<int[]> path = new ArrayList<>();
        int cur = endIdx;
        while (cur != startIdx) {
            path.add(new int[]{cur / width, cur % width});
            cur = parent[cur];
        }
        path.add(new int[]{fromRow, fromCol});
        Collections.reverse(path);
        return path;
    }

    private static void carveBuildable(int[][] map, int row, int col) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int rr = row + dr;
                int cc = col + dc;
                if (!inBounds(map, rr, cc)) {
                    continue;
                }

                if (isSiteCode(map[rr][cc])) {
                    continue;
                }

                if (map[rr][cc] == GameSettings.TILE_CODE_WATER || map[rr][cc] == GameSettings.TILE_CODE_MOUNTAIN) {
                    map[rr][cc] = GameSettings.TILE_CODE_BARREN;
                }
            }
        }
    }

    private static boolean isPlayableMap(int[][] map, List<SitePlacement> placements) {
        if (countByCode(placements, GameSettings.TILE_CODE_CITY) < GameSettings.PROCEDURAL_CITY_COUNT) {
            return false;
        }

        int[] requiredUnique = {
            GameSettings.TILE_CODE_MINE,
            GameSettings.TILE_CODE_FACTORY,
            GameSettings.TILE_CODE_FARM,
            GameSettings.TILE_CODE_BAKERY,
            GameSettings.TILE_CODE_BUTCHERY
        };

        for (int code : requiredUnique) {
            if (countByCode(placements, code) < 1) {
                return false;
            }
        }

        for (SitePlacement site : placements) {
            if (site.tileCode != GameSettings.TILE_CODE_CITY) {
                SitePlacement city = nearestCity(
                    placements.stream().filter(s -> s.tileCode == GameSettings.TILE_CODE_CITY).toList(),
                    site
                );
                if (manhattan(city.centerRow(), city.centerCol(), site.centerRow(), site.centerCol())
                    > GameSettings.PROCEDURAL_MAX_SITE_DISTANCE_FROM_CITY) {
                    return false;
                }
            }
        }

        int[][] component = buildBuildableComponents(map);
        int expectedComponent = -1;

        for (SitePlacement site : placements) {
            List<int[]> entries = collectBuildableEntries(map, site);
            if (entries.isEmpty()) {
                return false;
            }

            int[] entry = entries.get(0);
            int componentId = component[entry[0]][entry[1]];
            if (componentId <= 0) {
                return false;
            }

            if (expectedComponent < 0) {
                expectedComponent = componentId;
            } else if (expectedComponent != componentId) {
                return false;
            }
        }

        return true;
    }

    private static int[][] buildBuildableComponents(int[][] map) {
        int[][] component = new int[map.length][map[0].length];
        int nextId = 1;

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[0].length; col++) {
                if (!isBuildable(map[row][col]) || component[row][col] != 0) {
                    continue;
                }

                floodFillBuildable(map, component, row, col, nextId);
                nextId++;
            }
        }

        return component;
    }

    private static void floodFillBuildable(int[][] map, int[][] component, int startRow, int startCol, int componentId) {
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] { startRow, startCol });
        component[startRow][startCol] = componentId;

        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};

        while (!queue.isEmpty()) {
            int[] current = queue.removeFirst();
            for (int[] dir : dirs) {
                int rr = current[0] + dir[0];
                int cc = current[1] + dir[1];
                if (!inBounds(map, rr, cc)) {
                    continue;
                }
                if (!isBuildable(map[rr][cc]) || component[rr][cc] != 0) {
                    continue;
                }
                component[rr][cc] = componentId;
                queue.addLast(new int[] { rr, cc });
            }
        }
    }

    private static List<int[]> collectBuildableEntries(int[][] map, SitePlacement site) {
        List<int[]> entries = new ArrayList<>();
        int startRow = site.topRow - 1;
        int endRow = site.topRow + site.size;
        int startCol = site.leftCol - 1;
        int endCol = site.leftCol + site.size;

        for (int row = startRow; row <= endRow; row++) {
            for (int col = startCol; col <= endCol; col++) {
                if (!inBounds(map, row, col)) {
                    continue;
                }

                boolean borderRow = row == startRow || row == endRow;
                boolean borderCol = col == startCol || col == endCol;
                if (!borderRow && !borderCol) {
                    continue;
                }

                if (isBuildable(map[row][col])) {
                    entries.add(new int[] { row, col });
                }
            }
        }

        return entries;
    }

    private static boolean isLandBlock(int[][] map, int topRow, int leftCol, int size) {
        for (int row = topRow; row < topRow + size; row++) {
            for (int col = leftCol; col < leftCol + size; col++) {
                if (!inBounds(map, row, col)) {
                    return false;
                }

                int tile = map[row][col];
                if (tile == GameSettings.TILE_CODE_WATER || tile == GameSettings.TILE_CODE_MOUNTAIN || isSiteCode(tile)) {
                    return false;
                }
            }
        }

        return hasBuildableAdjacent(map, topRow, leftCol, size);
    }

    private static boolean hasBuildableAdjacent(int[][] map, int topRow, int leftCol, int size) {
        for (int row = topRow - 1; row <= topRow + size; row++) {
            for (int col = leftCol - 1; col <= leftCol + size; col++) {
                if (!inBounds(map, row, col)) {
                    continue;
                }

                if (row >= topRow && row < topRow + size && col >= leftCol && col < leftCol + size) {
                    continue;
                }

                if (isBuildable(map[row][col])) {
                    return true;
                }
            }
        }

        return false;
    }

    private static void carveLocalAccessRing(int[][] map, int topRow, int leftCol, int size) {
        for (int row = topRow - 1; row <= topRow + size; row++) {
            for (int col = leftCol - 1; col <= leftCol + size; col++) {
                if (!inBounds(map, row, col)) {
                    continue;
                }

                if (row >= topRow && row < topRow + size && col >= leftCol && col < leftCol + size) {
                    continue;
                }

                if (map[row][col] == GameSettings.TILE_CODE_WATER || map[row][col] == GameSettings.TILE_CODE_MOUNTAIN) {
                    map[row][col] = GameSettings.TILE_CODE_BARREN;
                }
            }
        }
    }

    private static boolean isPlacementDistanceValid(List<SitePlacement> placements, int siteCode, int row, int col, int size) {
        int centerRow = row + size / 2;
        int centerCol = col + size / 2;

        for (SitePlacement placement : placements) {
            int minDistance = placement.tileCode == GameSettings.TILE_CODE_CITY || siteCode == GameSettings.TILE_CODE_CITY
                ? GameSettings.PROCEDURAL_MIN_DISTANCE_WITH_CITY
                : GameSettings.PROCEDURAL_MIN_DISTANCE_NON_CITY;

            int distance = manhattan(centerRow, centerCol, placement.centerRow(), placement.centerCol());
            if (distance < minDistance) {
                return false;
            }
        }

        return true;
    }

    private static boolean isNearAnyCity(List<SitePlacement> placements, int row, int col, int size, int maxDistance) {
        int centerRow = row + size / 2;
        int centerCol = col + size / 2;

        for (SitePlacement placement : placements) {
            if (placement.tileCode != GameSettings.TILE_CODE_CITY) {
                continue;
            }

            int distance = manhattan(centerRow, centerCol, placement.centerRow(), placement.centerCol());
            if (distance <= maxDistance) {
                return true;
            }
        }

        return false;
    }

    private static int countByCode(List<SitePlacement> placements, int tileCode) {
        int count = 0;
        for (SitePlacement site : placements) {
            if (site.tileCode == tileCode) {
                count++;
            }
        }
        return count;
    }

    private static void fillBlock(int[][] map, int topRow, int leftCol, int size, int tileCode) {
        for (int row = topRow; row < topRow + size; row++) {
            for (int col = leftCol; col < leftCol + size; col++) {
                map[row][col] = tileCode;
            }
        }
    }

    private static int getSiteSize(int siteCode) {
        return siteCode == GameSettings.TILE_CODE_CITY ? 3 : 2;
    }

    private static boolean inBounds(int[][] map, int row, int col) {
        return row >= 0 && row < map.length && col >= 0 && col < map[0].length;
    }

    private static boolean isBuildable(int tileCode) {
        return tileCode == GameSettings.TILE_CODE_BARREN
            || tileCode == GameSettings.TILE_CODE_FOREST_LEVEL1
            || tileCode == GameSettings.TILE_CODE_FOREST_LEVEL2
            || tileCode == GameSettings.TILE_CODE_FOREST_LEVEL3
            || tileCode == GameSettings.TILE_CODE_FOREST_LEVEL4;
    }

    private static boolean isSiteCode(int tileCode) {
        return tileCode == GameSettings.TILE_CODE_CITY
            || tileCode == GameSettings.TILE_CODE_MINE
            || tileCode == GameSettings.TILE_CODE_FACTORY
            || tileCode == GameSettings.TILE_CODE_FARM
            || tileCode == GameSettings.TILE_CODE_BAKERY
            || tileCode == GameSettings.TILE_CODE_BUTCHERY;
    }

    private static int manhattan(int rowA, int colA, int rowB, int colB) {
        return Math.abs(rowA - rowB) + Math.abs(colA - colB);
    }

    private static double fbm(Perlin perlin, double x, double y, int octaves, double lacunarity, double gain) {
        double sum = 0.0;
        double amp = 1.0;
        double freq = 1.0;
        double ampSum = 0.0;

        for (int i = 0; i < octaves; i++) {
            sum += amp * perlin.noise(x * freq, y * freq, 0.5 + i * 0.11);
            ampSum += amp;
            amp *= gain;
            freq *= lacunarity;
        }

        return sum / ampSum;
    }

    private static int[][] createFallbackMap(int height, int width, long seed) {
        int[][] map = new int[height][width];

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                map[row][col] = GameSettings.TILE_CODE_BARREN;
            }
        }

        Random random = new Random(seed);

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (row == 0 || col == 0 || row == height - 1 || col == width - 1) {
                    map[row][col] = GameSettings.TILE_CODE_WATER;
                } else if (random.nextDouble() < GameSettings.PROCEDURAL_FALLBACK_FOREST_CHANCE) {
                    map[row][col] = GameSettings.TILE_CODE_FOREST_LEVEL1
                        + random.nextInt(GameSettings.PROCEDURAL_FALLBACK_FOREST_LEVEL_COUNT);
                }
            }
        }

        List<SitePlacement> placements = placeEconomySites(map, seed ^ 0x1234ABCDL);
        if (placements != null) {
            connectSitesWithLandCorridors(map, placements, seed ^ 0xABCDEF12L);
        }

        return map;
    }

    private static int[] buildRequiredSiteCodes() {
        List<Integer> siteCodes = new ArrayList<>();
        addSiteCodes(siteCodes, GameSettings.TILE_CODE_CITY, GameSettings.PROCEDURAL_CITY_COUNT);
        addSiteCodes(siteCodes, GameSettings.TILE_CODE_MINE, GameSettings.PROCEDURAL_MINE_COUNT);
        addSiteCodes(siteCodes, GameSettings.TILE_CODE_FACTORY, GameSettings.PROCEDURAL_FACTORY_COUNT);
        addSiteCodes(siteCodes, GameSettings.TILE_CODE_FARM, GameSettings.PROCEDURAL_FARM_COUNT);
        addSiteCodes(siteCodes, GameSettings.TILE_CODE_BAKERY, GameSettings.PROCEDURAL_BAKERY_COUNT);
        addSiteCodes(siteCodes, GameSettings.TILE_CODE_BUTCHERY, GameSettings.PROCEDURAL_BUTCHERY_COUNT);

        int[] result = new int[siteCodes.size()];
        for (int i = 0; i < siteCodes.size(); i++) {
            result[i] = siteCodes.get(i);
        }

        return result;
    }

    private static void addSiteCodes(List<Integer> target, int tileCode, int count) {
        for (int i = 0; i < count; i++) {
            target.add(tileCode);
        }
    }

    private record SitePlacement(int tileCode, int topRow, int leftCol, int size) {
        int centerRow() {
            return topRow + size / 2;
        }

        int centerCol() {
            return leftCol + size / 2;
        }
    }

    private static final class Perlin {
        private final int[] p = new int[512];

        private Perlin(long seed) {
            int[] permutation = new int[256];
            for (int i = 0; i < 256; i++) {
                permutation[i] = i;
            }

            Random random = new Random(seed);
            for (int i = 255; i > 0; i--) {
                int j = random.nextInt(i + 1);
                int tmp = permutation[i];
                permutation[i] = permutation[j];
                permutation[j] = tmp;
            }

            for (int i = 0; i < 256; i++) {
                p[i] = permutation[i];
                p[256 + i] = permutation[i];
            }
        }

        private double noise(double x, double y, double z) {
            int xInt = (int) Math.floor(x) & 255;
            int yInt = (int) Math.floor(y) & 255;
            int zInt = (int) Math.floor(z) & 255;

            x -= Math.floor(x);
            y -= Math.floor(y);
            z -= Math.floor(z);

            double u = fade(x);
            double v = fade(y);
            double w = fade(z);

            int a = p[xInt] + yInt;
            int aa = p[a] + zInt;
            int ab = p[a + 1] + zInt;
            int b = p[xInt + 1] + yInt;
            int ba = p[b] + zInt;
            int bb = p[b + 1] + zInt;

            double result = lerp(w,
                lerp(v,
                    lerp(u, grad(p[aa], x, y, z), grad(p[ba], x - 1, y, z)),
                    lerp(u, grad(p[ab], x, y - 1, z), grad(p[bb], x - 1, y - 1, z))
                ),
                lerp(v,
                    lerp(u, grad(p[aa + 1], x, y, z - 1), grad(p[ba + 1], x - 1, y, z - 1)),
                    lerp(u, grad(p[ab + 1], x, y - 1, z - 1), grad(p[bb + 1], x - 1, y - 1, z - 1))
                )
            );

            return (result + 1.0) / 2.0;
        }

        private double fade(double t) {
            return t * t * t * (t * (t * 6 - 15) + 10);
        }

        private double lerp(double t, double a, double b) {
            return a + t * (b - a);
        }

        private double grad(int hash, double x, double y, double z) {
            int h = hash & 15;
            double u = h < 8 ? x : y;
            double v = h < 4 ? y : (h == 12 || h == 14 ? x : z);
            return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
        }
    }
}
