package com.lostintransportation.controller;

import com.lostintransportation.config.GameSettings;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.Forest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class SpreadableTest {

    @Test
    void forestThresholdDependsOnLevel() {
        Forest forest = new Forest();
        assertFalse(forest.reachedGrowthThreshold());
        while (forest.getLevel() < GameSettings.FOREST_MIN_SPREAD_LEVEL.getCurrent()) {
            forest.upgrade();
        }
        assertTrue(forest.reachedGrowthThreshold());
    }

    @Test
    void forestUpgradeStopsAtMax() {
        Forest forest = new Forest(GameSettings.FOREST_MAX_LEVEL);
        forest.upgrade();
        assertEquals(GameSettings.FOREST_MAX_LEVEL, forest.getLevel());
    }

    @Test
    void forestSpreadFalseBelowThreshold() {
        assertFalse(new Forest(1).reachedSpreadThreshold());
    }

    @Test
    void forestHasBarrenNeighborWhenEligible() {
        Grid grid = new Grid(new int[][]{
            {8, 8},
            {8, 8}
        });
        GridController controller = new GridController();

        Tile source = grid.getTileAt(0, 0);
        Forest forest = new Forest(3);
        source.setStructure(forest);
        grid.getTileAt(1, 0).setStructure(new Barren());

        assertFalse(controller.getBarrenNeighbors(grid, source).isEmpty());
    }

    @Test
    void noBarrenNeighborOnWaterOrMountainBorder() {
        Grid grid = new Grid(new int[][]{
            {8, -1},
            {1, 8}
        });
        GridController controller = new GridController();

        Tile source = grid.getTileAt(0, 0);
        source.setStructure(new Forest(3));

        assertTrue(controller.getBarrenNeighbors(grid, source).isEmpty());
    }

    @Test
    void cityHasNoBarrenNeighborOnWaterOrMountainBorder() {
        Grid grid = new Grid(new int[][]{
            {8, -1},
            {1, 8}
        });
        GridController controller = new GridController();

        Tile source = grid.getTileAt(0, 0);
        source.setStructure(new City("Test"));

        assertTrue(controller.getBarrenNeighbors(grid, source).isEmpty());
    }

    @Test
    void spreadLoop_doesNotRemoveExistingForest() {
        Grid grid = new Grid(new int[][]{
            {8, 8}
        });
        GridController controller = new GridController();

        Tile source = grid.getTileAt(0, 0);
        source.setStructure(new Forest(3));

        for (Spreadable spreadable : grid.getSpreadables()) {
            spreadable.grow();
            if (!spreadable.reachedSpreadThreshold()) continue;
            List<Tile> candidates = controller.getBarrenNeighbors(grid, grid.getTileForSpreadable(spreadable));
            if (candidates.isEmpty()) continue;
            Tile target = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
            if (ThreadLocalRandom.current().nextDouble() < spreadable.spreadChance()) {
                controller.spread(target, spreadable);
            }
        }

        assertInstanceOf(Forest.class, source.getStructure());
    }
}
