package com.lostintransportation.utils;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.vehicles.Vehicle;

import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

/**
 * Utility class for pathfinding algorithms on the game grid.
 * Provides A* pathfinding algorithm implementation with Manhattan distance heuristic
 * to find optimal paths between tiles. Only traverses through roads and tiles with stations.
 *
 * All methods are static and require a Grid reference for operations.
 */
public class PathFinder
{
    private static final int[][] DIRECTIONS = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    /**
     * Inner class representing a node in the A* search algorithm.
     * Tracks the cost values (g, h, f) for each tile during pathfinding.
     */
    private static class TileNode {
        Tile tile;
        int g; // Cost from start tile to this tile.
        int h; // Heuristic estimate from this tile to the end tile.
        int f; // Estimated total cost for this tile (g + h).

        TileNode(Tile tile, int g, int h) {
            this.tile = tile;
            this.g = g;
            this.h = h;
            this.f = g + h;
        }
    }

    /**
     * Finds an optimal path from start tile to end tile using A* algorithm.
     * Uses Manhattan distance as the heuristic function for efficient pathfinding.
     *
     * @param grid the game grid to search in
     * @param start the starting tile
     * @param end the destination tile
     * @return ArrayList of tiles representing the optimal path from start to end,
     *         or empty ArrayList if no path exists
     */
    public static List<Tile> findPath(Grid grid, Tile start, Tile end) {
        if (start == null || end == null || grid == null) {
            return new ArrayList<>();
        }
        Map<Tile, int[]> tileCoordinates = buildTileCoordinateIndex(grid);
        int[] startCoords = tileCoordinates.get(start);
        int[] endCoords = tileCoordinates.get(end);

        if (startCoords == null || endCoords == null) {
            return new ArrayList<>();
        }
        PriorityQueue<TileNode> openSet = new PriorityQueue<>(
            Comparator.comparingInt((TileNode node) -> node.f)
                .thenComparingInt(node -> node.h)
        );

        Map<Tile, Integer> bestKnownCost = new HashMap<>();
        Map<Tile, Tile> previousTile = new HashMap<>();
        int startH = manhattanDistance(startCoords, endCoords);
        TileNode startNode = new TileNode(start, 0, startH);
        openSet.add(startNode);
        bestKnownCost.put(start, 0);

        while (!openSet.isEmpty()) {
            TileNode current = openSet.poll();

            Integer currentBestKnown = bestKnownCost.get(current.tile);
            if (currentBestKnown == null || current.g != currentBestKnown) {
                continue;
            }

            if (current.tile.equals(end)) {
                return reconstructPath(previousTile, end);
            }

            List<Tile> neighbors = getAdjacentTiles(grid, current.tile, tileCoordinates);
            for (Tile neighbor : neighbors) {
                if (!neighbor.isTraversableForPathfinding()) {
                    continue;
                }

                int[] neighborCoords = tileCoordinates.get(neighbor);
                if (neighborCoords == null) {
                    continue;
                }

                int newG = current.g + 1;
                int bestNeighborCost = bestKnownCost.getOrDefault(neighbor, Integer.MAX_VALUE);
                if (newG >= bestNeighborCost) {
                    continue;
                }

                int h = manhattanDistance(neighborCoords, endCoords);

                bestKnownCost.put(neighbor, newG);
                previousTile.put(neighbor, current.tile);
                openSet.add(new TileNode(neighbor, newG, h));
            }
        }

        return new ArrayList<>();
    }

    /**
     * Finds an optimal path from start tile to end tile using A* algorithm,
     * restricted to tiles the given vehicle can traverse.
     *
     * @param grid the game grid to search in
     * @param start the starting tile
     * @param end the destination tile
     * @param vehicle the vehicle whose traversal rules apply
     * @return ArrayList of tiles representing the optimal path, or empty list if no path exists
     */
    public static List<Tile> findPath(Grid grid, Tile start, Tile end, Vehicle vehicle) {
        if (start == null || end == null || grid == null || vehicle == null) {
            return new ArrayList<>();
        }

        Map<Tile, int[]> tileCoordinates = buildTileCoordinateIndex(grid);
        int[] startCoords = tileCoordinates.get(start);
        int[] endCoords = tileCoordinates.get(end);

        if (startCoords == null || endCoords == null) {
            return new ArrayList<>();
        }

        PriorityQueue<TileNode> openSet = new PriorityQueue<>(
            Comparator.comparingInt((TileNode node) -> node.f)
                .thenComparingInt(node -> node.h)
        );

        Map<Tile, Integer> bestKnownCost = new HashMap<>();
        Map<Tile, Tile> previousTile = new HashMap<>();
        int startH = manhattanDistance(startCoords, endCoords);
        TileNode startNode = new TileNode(start, 0, startH);
        openSet.add(startNode);
        bestKnownCost.put(start, 0);

        while (!openSet.isEmpty()) {
            TileNode current = openSet.poll();

            Integer currentBestKnown = bestKnownCost.get(current.tile);
            if (currentBestKnown == null || current.g != currentBestKnown) {
                continue;
            }

            if (current.tile.equals(end)) {
                return reconstructPath(previousTile, end);
            }

            List<Tile> neighbors = getAdjacentTiles(grid, current.tile, tileCoordinates);
            for (Tile neighbor : neighbors) {
                if (!vehicle.canTraverse(neighbor)) {
                    continue;
                }

                int[] neighborCoords = tileCoordinates.get(neighbor);
                if (neighborCoords == null) {
                    continue;
                }

                int newG = current.g + 1;
                int bestNeighborCost = bestKnownCost.getOrDefault(neighbor, Integer.MAX_VALUE);
                if (newG >= bestNeighborCost) {
                    continue;
                }

                int h = manhattanDistance(neighborCoords, endCoords);
                bestKnownCost.put(neighbor, newG);
                previousTile.put(neighbor, current.tile);
                openSet.add(new TileNode(neighbor, newG, h));
            }
        }

        return new ArrayList<>();
    }

    /**
     * Gets all adjacent tiles (4-directional: up, down, left, right) for a given tile.
     * Only returns tiles that are within the grid bounds.
     *
     * @param grid the game grid
     * @param tile the tile to find neighbors for
     * @return ArrayList of adjacent tiles within grid bounds, or empty list if tile is on edge
     */
    public static List<Tile> getAdjacentTiles(Grid grid, Tile tile) {
        if (grid == null || tile == null) {
            return new ArrayList<>();
        }
        int[] coords = findTileCoordinatesLinear(grid, tile);
        if (coords == null) {
            return new ArrayList<>();
        }
        return getAdjacentTilesByCoordinates(grid, coords[0], coords[1]);
    }

    /**
     * Locates the grid coordinates of a given tile.
     * Performs linear search through the grid to find the tile's position.
     *
     * @param grid the game grid
     * @param tile the tile to locate
     * @return int array [x, y] representing grid coordinates, or null if tile not found
     */
    public static int[] findTileCoordinates(Grid grid, Tile tile) {
        if (tile == null || grid == null) {
            return null;
        }
        return findTileCoordinatesLinear(grid, tile);
    }

    /**
     * Checks if two tiles are adjacent to each other (Manhattan distance = 1).
     * Two tiles are adjacent if they are directly next to each other horizontally or vertically.
     *
     * @param grid the game grid
     * @param tile1 the first tile
     * @param tile2 the second tile
     * @return true if tiles are adjacent, false otherwise
     */
    public static boolean isAdjacent(Grid grid, Tile tile1, Tile tile2) {
        if (grid == null || tile1 == null || tile2 == null) {
            return false;
        }
        int[] coords1 = findTileCoordinatesLinear(grid, tile1);
        int[] coords2 = findTileCoordinatesLinear(grid, tile2);
        if (coords1 == null || coords2 == null) {
            return false;
        }

        int dx = Math.abs(coords1[0] - coords2[0]);
        int dy = Math.abs(coords1[1] - coords2[1]);
        return (dx + dy) == 1;
    }

    private static List<Tile> getAdjacentTiles(Grid grid, Tile tile, Map<Tile, int[]> tileCoordinates) {
        int[] coords = tileCoordinates.get(tile);
        if (coords == null) {
            return new ArrayList<>();
        }
        return getAdjacentTilesByCoordinates(grid, coords[0], coords[1]);
    }

    private static Map<Tile, int[]> buildTileCoordinateIndex(Grid grid) {
        int width = grid.getWidth();
        int height = grid.getHeight();
        HashMap<Tile, int[]> tileCoordinates = new HashMap<>(Math.max(16, width * height * 2));
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Tile candidate = grid.getTileAt(x, y);
                if (candidate != null) {
                    tileCoordinates.put(candidate, new int[]{x, y});
                }
            }
        }
        return tileCoordinates;
    }

    private static int[] findTileCoordinatesLinear(Grid grid, Tile tile) {
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile candidate = grid.getTileAt(x, y);
                if (candidate == tile || (candidate != null && candidate.equals(tile))) {
                    return new int[]{x, y};
                }
            }
        }
        return null;
    }

    private static List<Tile> getAdjacentTilesByCoordinates(Grid grid, int x, int y) {
        List<Tile> adjacent = new ArrayList<>();
        for (int[] dir : DIRECTIONS) {
            int newX = x + dir[0];
            int newY = y + dir[1];

            if (newX >= 0 && newX < grid.getWidth() && newY >= 0 && newY < grid.getHeight()) {
                Tile candidate = grid.getTileAt(newX, newY);
                if (candidate != null) {
                    adjacent.add(candidate);
                }
            }
        }
        return adjacent;
    }

    private static int manhattanDistance(int[] from, int[] to) {
        return Math.abs(from[0] - to[0]) + Math.abs(from[1] - to[1]);
    }

    private static List<Tile> reconstructPath(Map<Tile, Tile> previousTile, Tile end) {
        List<Tile> path = new ArrayList<>();
        Tile node = end;
        while (node != null) {
            path.add(node);
            node = previousTile.get(node);
        }
        Collections.reverse(path);
        return path;
    }
}
