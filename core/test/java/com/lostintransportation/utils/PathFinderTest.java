package com.lostintransportation.utils;

import com.lostintransportation.model.Barren;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Road;
import com.lostintransportation.model.Station;
import com.lostintransportation.model.Tile;

import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class PathFinderTest {
    private static class DummyGrid extends Grid {
        private final Tile[][] tiles;

        DummyGrid(Tile[][] tiles) {
            super(new int[tiles.length][tiles[0].length]); // ignored by subclass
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
    void findTileCoordinates_returnsCorrectCoordinates() {
        Tile a = roadTile();
        Tile b = barrenTile();
        Tile[][] map = {
                {a, b},
                {b, roadTile()}
        };
        DummyGrid grid = new DummyGrid(map);

        assertArrayEquals(new int[]{0, 0}, PathFinder.findTileCoordinates(grid, a));
        assertArrayEquals(new int[]{1, 1}, PathFinder.findTileCoordinates(grid, map[1][1]));
        assertNull(PathFinder.findTileCoordinates(grid, new Tile(new Road()))); // not in grid
        assertNull(PathFinder.findTileCoordinates(null, a));
        assertNull(PathFinder.findTileCoordinates(grid, null));
    }

    @Test
    void getAdjacentTiles_edgesAndCorners() {
        Tile[][] map = new Tile[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                map[i][j] = roadTile();
            }
        }
        DummyGrid grid = new DummyGrid(map);

        ArrayList<Tile> centre = PathFinder.getAdjacentTiles(grid, map[1][1]);
        assertEquals(4, centre.size());
        assertTrue(centre.contains(map[0][1]));
        assertTrue(centre.contains(map[2][1]));
        assertTrue(centre.contains(map[1][0]));
        assertTrue(centre.contains(map[1][2]));

        ArrayList<Tile> corner = PathFinder.getAdjacentTiles(grid, map[0][0]);
        assertEquals(2, corner.size());
        assertTrue(corner.contains(map[1][0]));
        assertTrue(corner.contains(map[0][1]));
        assertTrue(PathFinder.getAdjacentTiles(grid, new Tile(new Road())).isEmpty());
    }

    @Test
    void isAdjacent_behaviour() {
        Tile[][] map = {
                {roadTile(), roadTile()},
                {roadTile(), roadTile()}
        };
        DummyGrid grid = new DummyGrid(map);

        assertTrue(PathFinder.isAdjacent(grid, map[0][0], map[0][1]));
        assertTrue(PathFinder.isAdjacent(grid, map[1][0], map[0][0]));
        assertFalse(PathFinder.isAdjacent(grid, map[0][0], map[1][1]));
        assertFalse(PathFinder.isAdjacent(grid, map[0][0], new Tile(new Road())));
        assertFalse(PathFinder.isAdjacent(null, map[0][0], map[0][1]));
    }

    @Test
    void findPath_basicStraightLine() {
        Tile start = roadTile();
        Tile middle = roadTile();
        Tile end = roadTile();
        Tile[][] map = {
                {start, middle, end}
        };
        DummyGrid grid = new DummyGrid(map);

        ArrayList<Tile> path = PathFinder.findPath(grid, start, end);
        assertEquals(3, path.size());
        assertEquals(start, path.get(0));
        assertEquals(middle, path.get(1));
        assertEquals(end, path.get(2));
    }

    @Test
    void findPath_blocksAndNoPath() {
        Tile start = roadTile();
        Tile blocked = barrenTile();
        Tile end = roadTile();
        Tile[][] map = {
                {start, blocked, end}
        };
        DummyGrid grid = new DummyGrid(map);

        assertTrue(PathFinder.findPath(grid, start, end).isEmpty());
        assertEquals(1, PathFinder.findPath(grid, start, start).size());
        assertTrue(PathFinder.findPath(null, start, end).isEmpty());
        assertTrue(PathFinder.findPath(grid, null, end).isEmpty());
        assertTrue(PathFinder.findPath(grid, start, null).isEmpty());
    }

    @Test
    void findPath_prefersStationTilesOverRoad() {
        Tile start = roadTile();
        Tile withStation = roadWithStation();
        Tile end = roadTile();
        Tile[] row = {start, withStation, end};
        DummyGrid grid = new DummyGrid(new Tile[][]{row});

        ArrayList<Tile> path = PathFinder.findPath(grid, start, end);
        assertEquals(3, path.size());
        assertSame(withStation, path.get(1));
    }
}

