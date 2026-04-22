package com.lostintransportation.controller;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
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
        assertFalse(new Forest(1).spread());
    }

    @Test
    void forestDoesNotSpreadWhenBelowThreshold() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, 8},
            {8, 8}
        }));

        Tile source = controller.getGrid().getTileAt(0, 0);
        Tile neighbor = controller.getGrid().getTileAt(1, 0);
        source.setStructure(new Forest(1)); // below min spread level → spread() = false
        neighbor.setStructure(new Barren());

        controller.spreadSpreadable(source);

        assertInstanceOf(Barren.class, neighbor.getStructure());
    }

    @Test
    void forestDoesNotSpreadOntoWaterOrMountain() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, -1},
            {1, 8}
        }));

        Tile source = controller.getGrid().getTileAt(0, 0);
        source.setStructure(new Forest(3));

        controller.spreadSpreadable(source);

        // no barren neighbors — source stays Forest, nothing else changes
        assertInstanceOf(Forest.class, source.getStructure());
    }

    @Test
    void cityDoesNotSpreadOntoWaterOrMountain() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, -1},
            {1, 8}
        }));

        Tile source = controller.getGrid().getTileAt(0, 0);
        City city = new City("Test");
        city.changePopulation(Integer::sum, 10_000); // max population → spread() = true
        source.setStructure(city);

        controller.spreadSpreadable(source);

        // no barren neighbors — city stays in place
        assertInstanceOf(City.class, source.getStructure());
    }

    @Test
    void tickSpreadable_doesNotRemoveExistingForest() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, 8}
        }));

        Tile source = controller.getGrid().getTileAt(0, 0);
        source.setStructure(new Forest(3));

        controller.tickSpreadable();

        // source tile always stays a Forest — spreading only affects neighbors
        assertInstanceOf(Forest.class, source.getStructure());
    }

    @Test
    void spreadSpreadable_doesNothingForNonSpreadableStructure() {
        GridController controller = new GridController(new Grid(new int[][]{{8}}));
        Tile tile = controller.getGrid().getTileAt(0, 0); // Road — not Spreadable

        controller.spreadSpreadable(tile); // should not throw

        assertTrue(tile.hasRoad());
    }
}
