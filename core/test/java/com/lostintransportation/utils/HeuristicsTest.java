package com.lostintransportation.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.utils.pathfinder.Heuristics;

class HeuristicsTest {

    private Tile tile(int x, int y) {
        return new Tile(x, y, new Barren());
    }

    @Test
    void manhattanSameTile() {
        assertEquals(0, Heuristics.manhattan(tile(3, 3), tile(3, 3)));
    }

    @Test
    void manhattanHorizontal() {
        assertEquals(4, Heuristics.manhattan(tile(0, 0), tile(4, 0)));
    }

    @Test
    void manhattanDiagonal() {
        assertEquals(6, Heuristics.manhattan(tile(1, 1), tile(4, 4)));
    }

    @Test
    void chebyshevSameTile() {
        assertEquals(0, Heuristics.chebyshev(tile(2, 2), tile(2, 2)));
    }

    @Test
    void chebyshevDominatedByLargerAxis() {
        assertEquals(5, Heuristics.chebyshev(tile(0, 0), tile(3, 5)));
    }

    @Test
    void chebyshevDiagonal() {
        assertEquals(3, Heuristics.chebyshev(tile(1, 1), tile(4, 4)));
    }

    @Test
    void euclideanSameTile() {
        assertEquals(0, Heuristics.euclidean(tile(0, 0), tile(0, 0)));
    }

    @Test
    void euclidean345Triangle() {
        assertEquals(5, Heuristics.euclidean(tile(0, 0), tile(3, 4)));
    }

    @Test
    void euclideanHorizontal() {
        assertEquals(6, Heuristics.euclidean(tile(0, 0), tile(6, 0)));
    }
}
