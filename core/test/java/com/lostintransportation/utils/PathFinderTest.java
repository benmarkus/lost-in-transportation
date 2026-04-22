package com.lostintransportation.utils;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.utils.pathfinder.PathFinder;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class PathFinderTest {

    private Grid roadGrid(int rows, int cols) {
        int[][] map = new int[rows][cols];
        for (int[] row : map) Arrays.fill(row, 8);
        return new Grid(map);
    }

    @Test
    void getAdjacentTiles_returnsFourNeighborsForCenter() {
        Grid grid = roadGrid(3, 3);
        List<Tile> neighbors = PathFinder.getAdjacentTiles(grid, grid.getTileAt(1, 1));
        assertEquals(4, neighbors.size());
        assertTrue(neighbors.contains(grid.getTileAt(0, 1)));
        assertTrue(neighbors.contains(grid.getTileAt(2, 1)));
        assertTrue(neighbors.contains(grid.getTileAt(1, 0)));
        assertTrue(neighbors.contains(grid.getTileAt(1, 2)));
    }

    @Test
    void getAdjacentTiles_returnsTwoNeighborsForCorner() {
        Grid grid = roadGrid(3, 3);
        List<Tile> neighbors = PathFinder.getAdjacentTiles(grid, grid.getTileAt(0, 0));
        assertEquals(2, neighbors.size());
        assertTrue(neighbors.contains(grid.getTileAt(1, 0)));
        assertTrue(neighbors.contains(grid.getTileAt(0, 1)));
    }

    @Test
    void getAdjacentTiles_returnsEmptyForNullArguments() {
        Grid grid = roadGrid(2, 2);
        assertTrue(PathFinder.getAdjacentTiles(null, grid.getTileAt(0, 0)).isEmpty());
        assertTrue(PathFinder.getAdjacentTiles(grid, null).isEmpty());
    }

    @Test
    void isAdjacent_returnsTrueForOrthogonalTiles() {
        Grid grid = roadGrid(2, 2);
        assertTrue(PathFinder.isAdjacent(grid.getTileAt(0, 0), grid.getTileAt(0, 1)));
        assertTrue(PathFinder.isAdjacent(grid.getTileAt(1, 0), grid.getTileAt(0, 0)));
    }

    @Test
    void isAdjacent_returnsFalseForDiagonalTiles() {
        Grid grid = roadGrid(2, 2);
        assertFalse(PathFinder.isAdjacent(grid.getTileAt(0, 0), grid.getTileAt(1, 1)));
    }

    @Test
    void isAdjacent_returnsFalseForNullArguments() {
        Grid grid = roadGrid(1, 2);
        assertFalse(PathFinder.isAdjacent(null, grid.getTileAt(0, 1)));
        assertFalse(PathFinder.isAdjacent(grid.getTileAt(0, 0), null));
    }

    @Test
    void findPath_basicStraightLine() {
        Grid grid = roadGrid(1, 3);
        Tile start  = grid.getTileAt(0, 0);
        Tile middle = grid.getTileAt(0, 1);
        Tile end    = grid.getTileAt(0, 2);

        List<Tile> path = PathFinder.findPath(grid, start, end);
        assertEquals(3, path.size());
        assertEquals(start,  path.get(0));
        assertEquals(middle, path.get(1));
        assertEquals(end,    path.get(2));
    }

    @Test
    void findPath_returnsEmptyWhenBlocked() {
        Grid grid = new Grid(new int[][]{{8, 0, 8}});

        assertTrue(PathFinder.findPath(grid, grid.getTileAt(0, 0), grid.getTileAt(0, 2)).isEmpty());
    }

    @Test
    void findPath_returnsSingleTileWhenStartEqualsEnd() {
        Grid grid = roadGrid(1, 1);
        Tile start = grid.getTileAt(0, 0);

        assertEquals(1, PathFinder.findPath(grid, start, start).size());
    }

    @Test
    void findPath_returnsEmptyForNullArguments() {
        Grid grid = roadGrid(1, 2);
        Tile start = grid.getTileAt(0, 0);
        Tile end   = grid.getTileAt(0, 1);

        assertTrue(PathFinder.findPath(null, start, end).isEmpty());
        assertTrue(PathFinder.findPath(grid, null, end).isEmpty());
        assertTrue(PathFinder.findPath(grid, start, null).isEmpty());
    }

    @Test
    void findPath_canTraverseRoadTileWithStation() {
        Grid grid = roadGrid(1, 3);
        Tile withStation = grid.getTileAt(0, 1);
        Road r = new Road();
        r.addStation(new Station());
        withStation.setStructure(r);

        List<Tile> path = PathFinder.findPath(grid, grid.getTileAt(0, 0), grid.getTileAt(0, 2));
        assertEquals(3, path.size());
        assertSame(withStation, path.get(1));
    }
}
