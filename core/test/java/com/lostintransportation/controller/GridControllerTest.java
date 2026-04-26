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
        Grid grid = new Grid(new int[][]{
            {0, 0},
            {0, 0}
        });
        GridController controller = new GridController();

        Tile target = grid.getTileAt(0, 0);
        CommandResult result = controller.addRoad(target, new Road());

        assertInstanceOf(CommandResult.Success.class, result);
        assertTrue(target.hasRoad());
    }

    @Test
    void addRoad_failsOnWaterMountainAndOccupiedTiles() {
        Grid grid = new Grid(new int[][]{
            {-1, 1},
            {8, 0}
        });
        GridController controller = new GridController();

        Tile waterTile = grid.getTileAt(0, 0);
        Tile mountainTile = grid.getTileAt(0, 1);
        Tile occupiedRoadTile = grid.getTileAt(1, 0);

        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(waterTile, new Road()));
        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(mountainTile, new Road()));
        assertInstanceOf(CommandResult.Failure.class, controller.addRoad(occupiedRoadTile, new Road()));
    }

    @Test
    void placeAndRemoveStation_updatesStationTracking() {
        Grid grid = new Grid(new int[][]{
            {8, 0},
            {0, 0}
        });
        GridController controller = new GridController();

        Tile roadTile = grid.getTileAt(0, 0);
        Station station = new Station();

        CommandResult placeResult = controller.placeStation(grid, station, roadTile);
        assertInstanceOf(CommandResult.Success.class, placeResult);
        assertEquals(1, grid.getStations().size());
        assertTrue(roadTile.hasStation());

        boolean removed = controller.removeStation(grid, roadTile);
        assertTrue(removed);
        assertEquals(0, grid.getStations().size());
        assertFalse(roadTile.hasStation());
    }

    @Test
    void adjacentEconomySite_queriesReturnExpectedSite() {
        Grid grid = new Grid(new int[][]{
            {2, 2, 2, 0},
            {2, 2, 2, 0},
            {2, 2, 2, 0},
            {0, 0, 0, 0}
        });
        GridController controller = new GridController();

        Tile adjacentTile = grid.getTileAt(3, 1);
        Tile farTile = grid.getTileAt(3, 3);

        assertTrue(controller.isAdjacentToEconomySite(grid, adjacentTile));
        EconomySite site = controller.getAdjacentEconomySite(grid, adjacentTile);
        assertNotNull(site);
        assertFalse(controller.isAdjacentToEconomySite(grid, farTile));
        assertNull(controller.getAdjacentEconomySite(grid, farTile));

        assertEquals(9, controller.getTilesForSite(grid, site).size());
        assertSame(site, grid.getTileAt(2, 1).getStructure());
    }

    @Test
    void addAndRemoveForest_changesTileStructure() {
        Grid grid = new Grid(new int[][]{{0}});
        GridController controller = new GridController();
        Tile tile = grid.getTileAt(0, 0);

        assertTrue(controller.addForest(tile));
        assertInstanceOf(Forest.class, tile.getStructure());
        assertTrue(controller.removeForest(tile));
        assertInstanceOf(Barren.class, tile.getStructure());
    }

    @Test
    void utilityQueries_returnExpectedValues() {
        Grid grid = new Grid(new int[][]{
            {8, 0},
            {9, 0}
        });
        GridController controller = new GridController();

        Tile roadTile = grid.getTileAt(0, 0);
        Tile barrenTile = grid.getTileAt(0, 1);

        assertEquals(2, grid.getWidth());
        assertEquals(2, grid.getHeight());
        assertTrue(controller.isOccupied(roadTile));
        assertFalse(controller.isOccupied(barrenTile));
        assertSame(grid, grid);
    }

    @Test
    void stationPlacementAndReachabilityCoversFailureAndSuccessBranches() {
        Grid connectedGrid = new Grid(new int[][]{
            {8, 8, 8},
            {8, 8, 8},
            {8, 8, 8}
        });
        GridController connected = new GridController();
        Station a = new Station();
        Station b = new Station();
        Tile aTile = connectedGrid.getTileAt(0, 0);
        Tile bTile = connectedGrid.getTileAt(0, 2);
        assertInstanceOf(CommandResult.Success.class, connected.placeStation(connectedGrid, a, aTile));
        assertInstanceOf(CommandResult.Success.class, connected.placeStation(connectedGrid, b, bTile));

        assertTrue(connected.areStationsReachableBy(connectedGrid, new Bus(), List.of(a, b)));
        assertTrue(connected.areStationsReachableBy(connectedGrid, new Bus(), List.of(a)));
        assertThrows(NullPointerException.class, () -> connected.areStationsReachableBy(connectedGrid, null, List.of(a, b)));
        assertThrows(NullPointerException.class, () -> connected.areStationsReachableBy(connectedGrid, new Bus(), null));

        Grid disconnectedGrid = new Grid(new int[][]{
            {8, -1, 8},
            {8, -1, 8},
            {8, -1, 8}
        });
        GridController disconnected = new GridController();
        Station c = new Station();
        Station d = new Station();
        assertInstanceOf(CommandResult.Success.class, disconnected.placeStation(disconnectedGrid, c, disconnectedGrid.getTileAt(0, 0)));
        assertInstanceOf(CommandResult.Success.class, disconnected.placeStation(disconnectedGrid, d, disconnectedGrid.getTileAt(0, 2)));
        assertFalse(disconnected.areStationsReachableBy(disconnectedGrid, new Bus(), List.of(c, d)));

        Station unplaced = new Station();
        assertFalse(connected.areStationsReachableBy(connectedGrid, new Bus(), List.of(a, unplaced)));
    }

    @Test
    void stationAndForestFailurePaths_returnFalseOrFailure() {
        Grid grid = new Grid(new int[][]{{0}});
        GridController controller = new GridController();
        Tile tile = grid.getTileAt(0, 0);

        assertInstanceOf(CommandResult.Failure.class, controller.placeStation(grid, new Station(), tile));
        assertInstanceOf(CommandResult.Failure.class, controller.placeStation(grid, null, tile));
        assertFalse(controller.removeStation(grid, tile));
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
