package com.lostintransportation.controller;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.interfaces.Structure;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpreadableTest {

    @Test
    void forestSpreadsOnSuccess() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, 8},
            {8, 8}
        }), new Random(0));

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
        }), new Random(0));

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
        }), new Random(0));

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
        }), new Random(0));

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
        GridController controller = new GridController(new Grid(new int[][]{{0}}), new Random(0));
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

        @Override
        public boolean isAtMaxLevel() {
            return true;
        }
    }

    private static final class NeverSpreadingForest extends Forest {
        @Override
        public boolean spread() {
            return false;
        }

        @Override
        public boolean isAtMaxLevel() {
            return true;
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
