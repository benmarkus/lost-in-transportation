package com.lostintransportation.utils;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Road;
import com.lostintransportation.model.interfaces.Structure;
import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * Utility class for pathfinding algorithms on the game grid.
 * Provides A* pathfinding algorithm implementation with Manhattan distance heuristic
 * to find optimal paths between tiles. Only traverses through roads and tiles with stations.
 * 
 * All methods are static and require a Grid reference for operations.
 */
public class PathFinder {
    /**
     * Inner class representing a node in the A* search algorithm.
     * Tracks the cost values (g, h, f) for each tile during pathfinding.
     */
    private static class TileNode {
        Tile tile;
        int g;
        int h;
        int f; 
        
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
    public static ArrayList<Tile> findPath(Grid grid, Tile start, Tile end) {
        if (start == null || end == null || grid == null) {
            return new ArrayList<>();
        }
        int[] startCoords = findTileCoordinates(grid, start);
        int[] endCoords = findTileCoordinates(grid, end);
        
        if (startCoords == null || endCoords == null) {
            return new ArrayList<>();
        }
        PriorityQueue<TileNode> openSet = new PriorityQueue<>(
            Comparator.comparingInt(node -> node.f)
        );
        
        Set<Tile> closedSet = new HashSet<>();
        HashMap<Tile, TileNode> openSetMap = new HashMap<>();
        HashMap<Tile, Tile> previousTile = new HashMap<>();
        int startH = Math.abs(startCoords[0] - endCoords[0]) + Math.abs(startCoords[1] - endCoords[1]);
        TileNode startNode = new TileNode(start, 0, startH);
        openSet.add(startNode);
        openSetMap.put(start, startNode);
        previousTile.put(start, null);

        while (!openSet.isEmpty()) {
            TileNode current = openSet.poll();
            
            if (current.tile.equals(end)) {
                ArrayList<Tile> path = new ArrayList<>();
                Tile node = end;
                while (node != null) {
                    path.add(0, node);
                    node = previousTile.get(node);
                }
                return path;
            }
            closedSet.add(current.tile);
            openSetMap.remove(current.tile);

            ArrayList<Tile> neighbors = getAdjacentTiles(grid, current.tile);
            for (Tile neighbor : neighbors) {
                if (closedSet.contains(neighbor) || !isTraversable(neighbor)) {
                    continue;
                }

                int[] neighborCoords = findTileCoordinates(grid, neighbor);
                if (neighborCoords == null) {
                    continue;
                }

                int newG = current.g + 1;
                int h = Math.abs(neighborCoords[0] - endCoords[0]) + Math.abs(neighborCoords[1] - endCoords[1]);
                
                if (openSetMap.containsKey(neighbor)) {
                    TileNode neighborNode = openSetMap.get(neighbor);
                    if (newG < neighborNode.g) {
                        neighborNode.g = newG;
                        neighborNode.f = newG + h;
                        previousTile.put(neighbor, current.tile);
                        openSet.remove(neighborNode);
                        openSet.add(neighborNode);
                    }
                } else {
                    TileNode neighborNode = new TileNode(neighbor, newG, h);
                    openSet.add(neighborNode);
                    openSetMap.put(neighbor, neighborNode);
                    previousTile.put(neighbor, current.tile);
                }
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
    public static ArrayList<Tile> getAdjacentTiles(Grid grid, Tile tile) {
        ArrayList<Tile> adjacent = new ArrayList<>();
        int[] coords = findTileCoordinates(grid, tile);
        if (coords == null) {
            return adjacent;
        }

        int x = coords[0];
        int y = coords[1];
        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

        for (int[] dir : directions) {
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
        int[] coords1 = findTileCoordinates(grid, tile1);
        int[] coords2 = findTileCoordinates(grid, tile2);
        if (coords1 == null || coords2 == null) {
            return false;
        }
        
        int dx = Math.abs(coords1[0] - coords2[0]);
        int dy = Math.abs(coords1[1] - coords2[1]);
        return (dx + dy) == 1;
    }

    private static boolean isTraversable(Tile tile) {
        if (tile == null) {
            return false;
        }
        Structure structure = tile.getStructure();
        return structure instanceof Road || tile.hasStation();
    }
}
