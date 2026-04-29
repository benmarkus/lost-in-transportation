package com.lostintransportation.services.mapgeneration;

import com.lostintransportation.config.GameSettings;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates whether a generated tile map and its site placements constitute
 * a playable game state.
 */
final class ProceduralMapValidator {
    private static final int[] REQUIRED_UNIQUE_CODES = {
        GameSettings.TILE_CODE_MINE,
        GameSettings.TILE_CODE_FACTORY,
        GameSettings.TILE_CODE_FARM,
        GameSettings.TILE_CODE_BAKERY,
        GameSettings.TILE_CODE_BUTCHERY
    };

    private ProceduralMapValidator() {
        throw new IllegalStateException();
    }

    /**
     * Returns {@code true} when the map and placements satisfy all playability
     * constraints.
     *
     * @param map        tile map to inspect
     * @param placements economy-site placements to validate
     * @return {@code true} if the map is playable, {@code false} otherwise
     */
    static boolean isPlayable(int[][] map, List<SitePlacement> placements) {
        if (ProceduralMapUtils.countByCode(placements, GameSettings.TILE_CODE_CITY) < GameSettings.PROCEDURAL_CITY_COUNT) {
            return false;
        }

        for (int code : REQUIRED_UNIQUE_CODES) {
            if (ProceduralMapUtils.countByCode(placements, code) == 0) return false;
        }

        List<SitePlacement> cities = placements.stream()
            .filter(s -> s.tileCode() == GameSettings.TILE_CODE_CITY)
            .toList();

        for (SitePlacement site : placements) {
            if (site.tileCode() == GameSettings.TILE_CODE_CITY) continue;
            SitePlacement city = nearestCity(cities, site);
            if (ProceduralMapUtils.manhattan(city.centerRow(), city.centerCol(), site.centerRow(), site.centerCol())
                > GameSettings.PROCEDURAL_MAX_SITE_DISTANCE_FROM_CITY) {
                return false;
            }
        }

        return allSitesConnected(map, placements);
    }

    private static boolean allSitesConnected(int[][] map, List<SitePlacement> placements) {
        int[][] component     = buildBuildableComponents(map);
        int     expectedComp  = -1;

        for (SitePlacement site : placements) {
            List<int[]> entries = collectBuildableEntries(map, site);
            if (entries.isEmpty()) return false;

            int compId = component[entries.get(0)[0]][entries.get(0)[1]];
            if (compId <= 0) return false;

            if (expectedComp < 0) {
                expectedComp = compId;
            } else if (expectedComp != compId) {
                return false;
            }
        }
        return true;
    }

    private static SitePlacement nearestCity(List<SitePlacement> cities, SitePlacement site) {
        SitePlacement best     = cities.get(0);
        int           bestDist = ProceduralMapUtils.manhattan(best.centerRow(), best.centerCol(), site.centerRow(), site.centerCol());

        for (int i = 1; i < cities.size(); i++) {
            SitePlacement c = cities.get(i);
            int d = ProceduralMapUtils.manhattan(c.centerRow(), c.centerCol(), site.centerRow(), site.centerCol());
            if (d < bestDist) {
                best     = c;
                bestDist = d;
            }
        }
        return best;
    }

    private static int[][] buildBuildableComponents(int[][] map) {
        int[][] component = new int[map.length][map[0].length];
        int     nextId    = 1;

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[0].length; col++) {
                if (!ProceduralMapUtils.isBuildable(map[row][col]) || component[row][col] != 0) continue;
                floodFill(map, component, row, col, nextId++);
            }
        }
        return component;
    }

    private static void floodFill(int[][] map, int[][] component, int startRow, int startCol, int id) {
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startRow, startCol});
        component[startRow][startCol] = id;

        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        while (!queue.isEmpty()) {
            int[] cur = queue.removeFirst();
            for (int[] dir : dirs) {
                int rr = cur[0] + dir[0];
                int cc = cur[1] + dir[1];
                if (!ProceduralMapUtils.inBounds(map, rr, cc)) continue;
                if (!ProceduralMapUtils.isBuildable(map[rr][cc]) || component[rr][cc] != 0) continue;
                component[rr][cc] = id;
                queue.addLast(new int[]{rr, cc});
            }
        }
    }

    private static List<int[]> collectBuildableEntries(int[][] map, SitePlacement site) {
        List<int[]> entries  = new ArrayList<>();
        int         startRow = site.topRow() - 1;
        int         endRow   = site.topRow() + site.size();
        int         startCol = site.leftCol() - 1;
        int         endCol   = site.leftCol() + site.size();

        for (int row = startRow; row <= endRow; row++) {
            for (int col = startCol; col <= endCol; col++) {
                if (!ProceduralMapUtils.inBounds(map, row, col)) continue;
                boolean border = row == startRow || row == endRow || col == startCol || col == endCol;
                if (!border) continue;
                if (ProceduralMapUtils.isBuildable(map[row][col])) entries.add(new int[]{row, col});
            }
        }
        return entries;
    }
}
