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

public class PathFinder {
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
