package com.lostintransportation.utils.pathfinder;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.vehicles.Vehicle;

import java.util.*;

/**
 * Utility class for pathfinding algorithms on the game grid.
 * Provides A* pathfinding algorithm implementation with Manhattan distance heuristic
 * to find optimal paths between tiles. Only traverses through roads and tiles with stations.
 *
 * All methods are static and require a Grid reference for operations.
 */
public class PathFinder 
{
    private static final int[][] DIRECTIONS = {
        {0, 1}, {0, -1}, {1, 0}, {-1, 0}
    };

    @FunctionalInterface
    private interface TraversalRule {
        boolean canTraverse(Tile tile);
    }

    private static class TileNode {
        Tile tile;
        int g, h, f;

        TileNode(Tile tile, int g, int h) {
            this.tile = tile;
            this.g = g;
            this.h = h;
            this.f = g + h;
        }
    }

    public static List<Tile> findPath(Grid grid, Tile start, Tile end) {
        return findPath(grid, start, end, Tile::isTraversableForPathfinding);
    }

    public static List<Tile> findPath(Grid grid, Tile start, Tile end, Vehicle vehicle) {
        if (vehicle == null) return Collections.emptyList();
        return findPath(grid, start, end, vehicle::canTraverse);
    }

    public static boolean isAdjacent(Tile a, Tile b) {
        if (a == null || b == null) return false;
        return Heuristics.manhattan(a, b) == 1;
    }

    public static List<Tile> getAdjacentTiles(Grid grid, Tile tile) {
        if (grid == null || tile == null) return Collections.emptyList();
        return getNeighbors(grid, tile);
    }

    private static List<Tile> findPath(
        Grid grid,
        Tile start,
        Tile end,
        TraversalRule rule
    ) {
        if (grid == null || start == null || end == null) {
            return Collections.emptyList();
        }

        PriorityQueue<TileNode> openSet = new PriorityQueue<>(
            Comparator.comparingInt((TileNode n) -> n.f)
                      .thenComparingInt(n -> n.h)
        );

        Map<Tile, Integer> gScore = new HashMap<>();
        Map<Tile, Tile> cameFrom = new HashMap<>();

        openSet.add(new TileNode(start, 0, Heuristics.manhattan(start, end)));
        gScore.put(start, 0);

        while (!openSet.isEmpty()) {
            TileNode current = openSet.poll();

            if (current.g != gScore.getOrDefault(current.tile, Integer.MAX_VALUE)) {
                continue;
            }

            if (current.tile.equals(end)) {
                return reconstructPath(cameFrom, end);
            }

            for (Tile neighbor : getNeighbors(grid, current.tile)) {
                if (!rule.canTraverse(neighbor)) continue;

                int tentativeG = current.g + 1;

                if (tentativeG >= gScore.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    continue;
                }

                cameFrom.put(neighbor, current.tile);
                gScore.put(neighbor, tentativeG);

                int h = Heuristics.manhattan(neighbor, end);
                openSet.add(new TileNode(neighbor, tentativeG, h));
            }
        }

        return Collections.emptyList();
    }

    private static List<Tile> getNeighbors(Grid grid, Tile tile) {
        List<Tile> neighbors = new ArrayList<>(4);

        int x = tile.getX();
        int y = tile.getY();

        for (int[] d : DIRECTIONS) {
            int nx = x + d[0];
            int ny = y + d[1];

            if (nx >= 0 && nx < grid.getHeight() &&
                ny >= 0 && ny < grid.getWidth()) {

                Tile neighbor = grid.getTileAt(nx, ny);
                if (neighbor != null) {
                    neighbors.add(neighbor);
                }
            }
        }

        return neighbors;
    }

    private static List<Tile> reconstructPath(Map<Tile, Tile> cameFrom, Tile end) {
        List<Tile> path = new ArrayList<>();

        Tile current = end;
        while (current != null) {
            path.add(current);
            current = cameFrom.get(current);
        }

        Collections.reverse(path);
        return path;
    }
}