package com.lostintransportation.controller;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.interfaces.Structure;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertFalse(new Forest(1).spread());
    }

    @Test
    void forestSpreadsOnSuccess() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, 8},
            {8, 8}
        }));

        Tile source = controller.getTileByCoordinates(0, 0);
        Tile onlyBarrenNeighbor = controller.getTileByCoordinates(1, 0);
        source.setStructure(new AlwaysSpreadingForest());
        onlyBarrenNeighbor.setStructure(new Barren());

        controller.spreadSpreadable(source);

        assertTrue(onlyBarrenNeighbor.getStructure() instanceof Forest);
    }

    @Test
    void forestDoesNotSpreadOnFail() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, 8},
            {8, 8}
        }));

        Tile source = controller.getTileByCoordinates(0, 0);
        Tile onlyBarrenNeighbor = controller.getTileByCoordinates(1, 0);
        source.setStructure(new NeverSpreadingForest());
        onlyBarrenNeighbor.setStructure(new Barren());

        controller.spreadSpreadable(source);

        assertTrue(onlyBarrenNeighbor.getStructure() instanceof Barren);
    }

    @Test
    void forestDoesNotSpreadOntoWaterOrMountain() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, -1},
            {1, 8}
        }));

        Tile source = controller.getTileByCoordinates(0, 0);
        Tile waterNeighbor = controller.getTileByCoordinates(1, 0);
        Tile mountainNeighbor = controller.getTileByCoordinates(0, 1);
        source.setStructure(new AlwaysSpreadingForest());
        waterNeighbor.setStructure(new Barren());
        mountainNeighbor.setStructure(new Barren());

        controller.spreadSpreadable(source);

        assertTrue(waterNeighbor.getStructure() instanceof Barren);
        assertTrue(mountainNeighbor.getStructure() instanceof Barren);
    }

    @Test
    void cityDoesNotSpreadOntoWaterOrMountain() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, -1},
            {1, 8}
        }));

        Tile source = controller.getTileByCoordinates(0, 0);
        Tile waterNeighbor = controller.getTileByCoordinates(1, 0);
        Tile mountainNeighbor = controller.getTileByCoordinates(0, 1);
        source.setStructure(new AlwaysSpreadingCity());
        waterNeighbor.setStructure(new Barren());
        mountainNeighbor.setStructure(new Barren());

        controller.spreadSpreadable(source);

        assertTrue(waterNeighbor.getStructure() instanceof Barren);
        assertTrue(mountainNeighbor.getStructure() instanceof Barren);
    }

    @Test
    void tickSpreadableTicksAndSpreads() {
        GridController controller = new GridController(new Grid(new int[][]{{0}}));
        Tile tile = controller.getTileByCoordinates(0, 0);
        CountingSpreadableStructure structure = new CountingSpreadableStructure();
        tile.setStructure(structure);

        controller.tickSpreadable();

        assertEquals(1, structure.tickCount);
        assertEquals(1, structure.spreadCount);
    }

    private static final class AlwaysSpreadingForest extends Forest {
        @Override
        public boolean spread() {
            return true;
        }
    }

    private static final class NeverSpreadingForest extends Forest {
        @Override
        public boolean spread() {
            return false;
        }
    }

    private static final class AlwaysSpreadingCity extends City {
        private AlwaysSpreadingCity() {
            super("Test City");
        }

        @Override
        public boolean spread() {
            return true;
        }
    }

    private static final class CountingSpreadableStructure implements Structure, Spreadable, TickingEntity {
        private int spreadCount;
        private int tickCount;

        @Override
        public boolean spread() {
            spreadCount++;
            return true;
        }

        @Override
        public void tick() {
            tickCount++;
        }
    }
}
