package com.lostintransportation.controller;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.vehicles.Bus;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.Water;
import com.lostintransportation.model.structures.EconomySite;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GridControllerTest {

    @Test
    void addRoad_placesRoadOnBarrenTile() {
        GridController controller = new GridController(new Grid(new int[][]{
            {0, 0},
            {0, 0}
        }));

        Tile target = controller.getGrid().getTileAt(0, 0);
        CommandResult result = controller.addRoad(target, new Road());

        assertInstanceOf(CommandResult.Success.class, result);
        assertTrue(target.hasRoad());
        assertEquals(1, controller.getRoadTiles().size());
    }

    @Test
    void addRoad_failsOnWaterMountainAndOccupiedTiles() {
        GridController controller = new GridController(new Grid(new int[][]{
            {-1, 1},
            {8, 0}
        }));

        Tile waterTile = controller.getGrid().getTileAt(0, 0);
        Tile mountainTile = controller.getGrid().getTileAt(0, 1);
        Tile occupiedRoadTile = controller.getGrid().getTileAt(1, 0);

        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(waterTile, new Road()));
        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(mountainTile, new Road()));
        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(occupiedRoadTile, new Road()));
    }

    @Test
    void placeAndRemoveStation_updatesStationTracking() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, 0},
            {0, 0}
        }));

        Tile roadTile = controller.getGrid().getTileAt(0, 0);
        Station station = new Station();

        CommandResult placeResult = controller.placeStation(station, roadTile);
        assertInstanceOf(CommandResult.Success.class, placeResult);
        assertEquals(1, controller.getStations().size());
        assertTrue(roadTile.hasStation());

        boolean removed = controller.removeStation(roadTile);
        assertTrue(removed);
        assertEquals(0, controller.getStations().size());
        assertFalse(roadTile.hasStation());
    }

    @Test
    void adjacentEconomySite_queriesReturnExpectedSite() {
        GridController controller = new GridController(new Grid(new int[][]{
            {2, 2, 2, 0},
            {2, 2, 2, 0},
            {2, 2, 2, 0},
            {0, 0, 0, 0}
        }));

        Tile adjacentTile = controller.getGrid().getTileAt(3, 1);
        Tile farTile = controller.getGrid().getTileAt(3, 3);

        assertTrue(controller.isAdjacentToEconomySite(adjacentTile));
        EconomySite site = controller.getAdjacentEconomySite(adjacentTile);
        assertNotNull(site);
        assertFalse(controller.isAdjacentToEconomySite(farTile));
        assertNull(controller.getAdjacentEconomySite(farTile));

        assertEquals(9, controller.getTilesForSite(site).size());
        assertSame(site, controller.getGrid().getTileAt(2, 1).getStructure());
    }

    @Test
    void addAndRemoveForest_changesTileStructure() {
        GridController controller = new GridController(new Grid(new int[][]{{0}}));
        Tile tile = controller.getGrid().getTileAt(0, 0);

        assertTrue(controller.addForest(tile));
        assertInstanceOf(Forest.class, tile.getStructure());
        assertTrue(controller.removeForest(tile));
        assertInstanceOf(Barren.class, tile.getStructure());
    }

    @Test
    void utilityQueries_returnExpectedValues() {
        GridController controller = new GridController(new Grid(new int[][]{
            {8, 0},
            {9, 0}
        }));

        Tile roadTile = controller.getGrid().getTileAt(0, 0);
        Tile barrenTile = controller.getGrid().getTileAt(0, 1);

        assertEquals(2, controller.getGridWidth());
        assertEquals(2, controller.getGridHeight());
        assertTrue(controller.isOccupied(roadTile));
        assertFalse(controller.isOccupied(barrenTile));
        assertEquals(1, controller.getRoadTiles().size());
        assertSame(controller.getGrid(), controller.getGrid());
    }

    @Test
    void stationPlacementAndReachabilityCoversFailureAndSuccessBranches() {
        GridController connected = new GridController(new Grid(new int[][]{
            {8, 8, 8},
            {8, 8, 8},
            {8, 8, 8}
        }));
        Station a = new Station();
        Station b = new Station();
        Tile aTile = connected.getGrid().getTileAt(0, 0);
        Tile bTile = connected.getGrid().getTileAt(0, 2);
        assertInstanceOf(CommandResult.Success.class, connected.placeStation(a, aTile));
        assertInstanceOf(CommandResult.Success.class, connected.placeStation(b, bTile));

        assertTrue(connected.areStationsReachableBy(new Bus(), List.of(a, b)));
        assertTrue(connected.areStationsReachableBy(new Bus(), List.of(a)));
        assertThrows(NullPointerException.class, () -> connected.areStationsReachableBy(null, List.of(a, b)));
        assertThrows(NullPointerException.class, () -> connected.areStationsReachableBy(new Bus(), null));

        GridController disconnected = new GridController(new Grid(new int[][]{
            {8, -1, 8},
            {8, -1, 8},
            {8, -1, 8}
        }));
        Station c = new Station();
        Station d = new Station();
        assertInstanceOf(CommandResult.Success.class, disconnected.placeStation(c, disconnected.getGrid().getTileAt(0, 0)));
        assertInstanceOf(CommandResult.Success.class, disconnected.placeStation(d, disconnected.getGrid().getTileAt(0, 2)));
        assertFalse(disconnected.areStationsReachableBy(new Bus(), List.of(c, d)));

        Station unplaced = new Station();
        assertFalse(connected.areStationsReachableBy(new Bus(), List.of(a, unplaced)));
    }

    @Test
    void stationAndForestFailurePaths_returnFalseOrFailure() {
        GridController controller = new GridController(new Grid(new int[][]{{0}}));
        Tile tile = controller.getGrid().getTileAt(0, 0);

        assertInstanceOf(CommandResult.Failure.class, controller.placeStation(new Station(), tile));
        assertInstanceOf(CommandResult.Failure.class, controller.placeStation(null, tile));
        assertFalse(controller.removeStation(tile));
        assertFalse(controller.addForest(null));
        assertFalse(controller.removeForest(null));
        assertFalse(controller.removeForest(tile));

        Tile mountainTile = new Tile(0, 0, new Mountain());
        Tile waterTile = new Tile(0, 0, new Water());
        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(mountainTile, new Road()));
        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(waterTile, new Road()));
        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(null, new Road()));
        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(tile, null));
    }
}
