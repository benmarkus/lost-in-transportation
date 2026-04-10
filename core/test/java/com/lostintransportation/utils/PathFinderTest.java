package com.lostintransportation.utils;

import com.lostintransportation.model.*;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class PathFinderTest {
    private static class TileGrid extends Grid {
        private final Tile[][] tiles;
        TileGrid(Tile[][] tiles) {
            super(new int[tiles.length][tiles[0].length]);
            this.tiles = tiles;
        }
        @Override
        public Tile getTileAt(int i, int j) {
            if (i < 0 || i >= tiles.length || j < 0 || j >= tiles[0].length) {
                return null;
            }
            return tiles[i][j];
        }
        @Override
        public int getWidth() {
            return tiles.length;
        }
        @Override
        public int getHeight() {
            return tiles[0].length;
        }
    }

    private Tile roadTile() {
        return new Tile(new Road());
    }

    private Tile barrenTile() {
        return new Tile(new Barren());
    }

    private Tile roadWithStation() {
        Road r = new Road();
        r.addStation(new Station());
        return new Tile(r);
    }

    @Test
    void findTileCoordinates_returnsCoordinatesForExistingTile() {
        Tile a = roadTile();
        Tile b = barrenTile();
        Tile[][] map = {
                {a, b},
                {b, roadTile()}
        };
        TileGrid grid = new TileGrid(map);

        assertArrayEquals(new int[]{0, 0}, PathFinder.findTileCoordinates(grid, a));
        assertArrayEquals(new int[]{1, 1}, PathFinder.findTileCoordinates(grid, map[1][1]));
    }

    @Test
    void findTileCoordinates_returnsNullForTileOutsideGrid() {
        Tile[][] map = {
                {roadTile(), barrenTile()},
                {barrenTile(), roadTile()}
        };
        TileGrid grid = new TileGrid(map);

        assertNull(PathFinder.findTileCoordinates(grid, new Tile(new Road())));
    }

    @Test
    void findTileCoordinates_returnsNullForNullArguments() {
        Tile a = roadTile();
        Tile[][] map = {
                {a}
        };
        TileGrid grid = new TileGrid(map);

        assertNull(PathFinder.findTileCoordinates(null, a));
        assertNull(PathFinder.findTileCoordinates(grid, null));
    }

    @Test
    void getAdjacentTiles_returnsFourNeighborsForCenter() {
        Tile[][] map = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                map[i][j] = roadTile();
            }
        }
        TileGrid grid = new TileGrid(map);

        List<Tile> centre = PathFinder.getAdjacentTiles(grid, map[1][1]);
        assertEquals(4, centre.size());
        assertTrue(centre.contains(map[0][1]));
        assertTrue(centre.contains(map[2][1]));
        assertTrue(centre.contains(map[1][0]));
        assertTrue(centre.contains(map[1][2]));
    }

    @Test
    void getAdjacentTiles_returnsTwoNeighborsForCorner() {
        Tile[][] map = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                map[i][j] = roadTile();
            }
        }
        TileGrid grid = new TileGrid(map);

        List<Tile> corner = PathFinder.getAdjacentTiles(grid, map[0][0]);
        assertEquals(2, corner.size());
        assertTrue(corner.contains(map[1][0]));
        assertTrue(corner.contains(map[0][1]));
    }

    @Test
    void getAdjacentTiles_returnsEmptyForTileOutsideGrid() {
        Tile[][] map = {
                {roadTile(), roadTile()},
                {roadTile(), roadTile()}
        };
        TileGrid grid = new TileGrid(map);

        assertTrue(PathFinder.getAdjacentTiles(grid, new Tile(new Road())).isEmpty());
    }

    @Test
    void isAdjacent_returnsTrueForOrthogonalTiles() {
        Tile[][] map = {
                {roadTile(), roadTile()},
                {roadTile(), roadTile()}
        };
        TileGrid grid = new TileGrid(map);

        assertTrue(PathFinder.isAdjacent(grid, map[0][0], map[0][1]));
        assertTrue(PathFinder.isAdjacent(grid, map[1][0], map[0][0]));
    }

    @Test
    void isAdjacent_returnsFalseForDiagonalTiles() {
        Tile[][] map = {
                {roadTile(), roadTile()},
                {roadTile(), roadTile()}
        };
        TileGrid grid = new TileGrid(map);

        assertFalse(PathFinder.isAdjacent(grid, map[0][0], map[1][1]));
    }

    @Test
    void isAdjacent_returnsFalseForTileOutsideGrid() {
        Tile[][] map = {
                {roadTile(), roadTile()},
                {roadTile(), roadTile()}
        };
        TileGrid grid = new TileGrid(map);

        assertFalse(PathFinder.isAdjacent(grid, map[0][0], new Tile(new Road())));
    }

    @Test
    void isAdjacent_returnsFalseForNullArguments() {
        Tile[][] map = {
                {roadTile(), roadTile()}
        };
        TileGrid grid = new TileGrid(map);

        assertFalse(PathFinder.isAdjacent(null, map[0][0], map[0][1]));
        assertFalse(PathFinder.isAdjacent(grid, null, map[0][1]));
        assertFalse(PathFinder.isAdjacent(grid, map[0][0], null));
    }

    @Test
    void findPath_basicStraightLine() {
        Tile start = roadTile();
        Tile middle = roadTile();
        Tile end = roadTile();
        Tile[][] map = {
                {start, middle, end}
        };
        TileGrid grid = new TileGrid(map);

        List<Tile> path = PathFinder.findPath(grid, start, end);
        assertEquals(3, path.size());
        assertEquals(start, path.get(0));
        assertEquals(middle, path.get(1));
        assertEquals(end, path.get(2));
    }

    @Test
    void findPath_returnsEmptyWhenBlocked() {
        Tile start = roadTile();
        Tile blocked = barrenTile();
        Tile end = roadTile();
        Tile[][] map = {
                {start, blocked, end}
        };
        TileGrid grid = new TileGrid(map);

        assertTrue(PathFinder.findPath(grid, start, end).isEmpty());
    }

    @Test
    void findPath_returnsSingleTileWhenStartEqualsEnd() {
        Tile start = roadTile();
        TileGrid grid = new TileGrid(new Tile[][]{{start}});

        assertEquals(1, PathFinder.findPath(grid, start, start).size());
    }

    @Test
    void findPath_returnsEmptyForNullArguments() {
        Tile start = roadTile();
        Tile end = roadTile();
        TileGrid grid = new TileGrid(new Tile[][]{{start, end}});

        assertTrue(PathFinder.findPath(null, start, end).isEmpty());
        assertTrue(PathFinder.findPath(grid, null, end).isEmpty());
        assertTrue(PathFinder.findPath(grid, start, null).isEmpty());
    }

    @Test
    void findPath_canTraverseRoadTileWithStation() {
        Tile start = roadTile();
        Tile withStation = roadWithStation();
        Tile end = roadTile();
        Tile[] row = {start, withStation, end};
        TileGrid grid = new TileGrid(new Tile[][]{row});

        List<Tile> path = PathFinder.findPath(grid, start, end);
        assertEquals(3, path.size());
        assertSame(withStation, path.get(1));
    }
}

