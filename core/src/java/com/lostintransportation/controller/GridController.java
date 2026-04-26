package com.lostintransportation.controller;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Water;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.utils.pathfinder.PathFinder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class GridController
{
    public CommandResult placeStation(Grid grid, Station station, Tile tile) {
        if (tile == null || station == null) {
            return new CommandResult.Failure("Cannot place station here");
        }
        if (!tile.hasRoad()) {
            return new CommandResult.Failure("Station must be placed on a road");
        }
        if (tile.hasStation()) {
            return new CommandResult.Failure("Tile already has a station");
        }
        Road road = (Road) tile.getStructure();
        road.addStation(station);
        grid.addStation(station, tile);
        return new CommandResult.Success();
    }

    public boolean removeStation(Grid grid, Tile tile) {
        if (tile == null || !tile.hasStation()) {
            return false;
        }
        Road road = (Road) tile.getStructure();
        Station station = road.getStation();
        road.removeStation();
        grid.removeStation(station);
        return true;
    }

    public boolean isOccupied(Tile tile) {
        return !(tile.getStructure() instanceof Barren);
    }

    public CommandResult addRoad(Tile tile, Road road) {
        if (tile == null || road == null) {
            return new CommandResult.Failure("Cannot place road here");
        }
        boolean isBarren = tile.getStructure() instanceof Barren;
        boolean isForest = tile.getStructure() instanceof Forest;
        if (!isBarren && !isForest) {
            return new CommandResult.Failure("Tile is already occupied");
        }
        if (tile.getStructure() instanceof Mountain) {
            return new CommandResult.Failure("Cannot build a road on a mountain");
        }
        if (tile.getStructure() instanceof Water) {
            return new CommandResult.Failure("Cannot build a road on water");
        }
        tile.setStructure(road);
        return new CommandResult.Success();
    }

    public List<Tile> findPath(Grid grid, Tile start, Tile end) {
        return PathFinder.findPath(grid, start, end);
    }

    public boolean isAdjacentToEconomySite(Grid grid, Tile tile) {
        for (Tile neighbour : PathFinder.getAdjacentTiles(grid, tile)) {
            if (neighbour.getStructure() instanceof EconomySite) {
                return true;
            }
        }
        return false;
    }

    public EconomySite getAdjacentEconomySite(Grid grid, Tile tile) {
        for (Tile neighbour : PathFinder.getAdjacentTiles(grid, tile)) {
            if (neighbour.getStructure() instanceof EconomySite site) {
                return site;
            }
        }
        return null;
    }

    public void tickSpreadable(Grid grid) {
        for (Tile tile : getSpreadableTiles(grid)) {
            if (tile.getStructure() instanceof TickingEntity tickingEntity
                && !(tile.getStructure() instanceof EconomySite)) {
                tickingEntity.tick();
            }
            spreadSpreadable(grid, tile);
        }
    }

    public void spreadSpreadable(Grid grid, Tile tile) {
        if (!(tile.getStructure() instanceof Spreadable spreadable)) {
            return;
        }
        List<Tile> barrenNeighbors = getAdjacentBarrenTiles(grid, tile);
        if (barrenNeighbors.isEmpty()) {
            return;
        }
        Tile chosenNeighbor = barrenNeighbors.get(ThreadLocalRandom.current().nextInt(barrenNeighbors.size()));
        if (spreadable.spread() && ThreadLocalRandom.current().nextDouble() < spreadable.spreadChance()) {
            chosenNeighbor.setStructure(spreadable.spreadResult());
        }
    }

    public List<Station> getStations(Grid grid) {
        return grid.getStations();
    }

    public List<Tile> getTilesForSite(Grid grid, EconomySite site) {
        List<Tile> result = new ArrayList<>();
        for (Tile tile : collectTilesByStructure(grid, EconomySite.class)) {
            if (tile.getStructure() == site) {
                result.add(tile);
            }
        }
        return result;
    }

    public boolean isConnected(Grid grid, Tile tile1, Tile tile2) {
        return !findPath(grid, tile1, tile2).isEmpty();
    }

    public boolean addForest(Tile tile) {
        if (tile == null || !(tile.getStructure() instanceof Barren)) {
            return false;
        }
        tile.setStructure(new Forest());
        return true;
    }

    public boolean removeForest(Tile tile) {
        if (tile == null || !(tile.getStructure() instanceof Forest)) {
            return false;
        }
        tile.setStructure(new Barren());
        return true;
    }

    public boolean areStationsReachableBy(Grid grid, Vehicle vehicle, List<Station> stations) {
        Objects.requireNonNull(vehicle);
        Objects.requireNonNull(stations);
        if (stations.size() < 2) {
            return true;
        }
        for (int i = 0; i < stations.size() - 1; i++) {
            Tile from = getTileForStation(grid, stations.get(i));
            Tile to   = getTileForStation(grid, stations.get(i + 1));
            if (from == null || to == null) {
                return false;
            }
            if (PathFinder.findPath(grid, from, to, vehicle).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public Tile getTileForStation(Grid grid, Station station) {
        return grid.getTileForStation(station);
    }

    public List<Tile> findPathFor(Grid grid, Vehicle vehicle, Tile start, Tile end) {
        return PathFinder.findPath(grid, start, end, vehicle);
    }

    private List<Tile> getSpreadableTiles(Grid grid) {
        List<Tile> result = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTileAt(x, y);
                if (tile != null && tile.getStructure() instanceof Spreadable) {
                    result.add(tile);
                }
            }
        }
        return result;
    }

    private List<Tile> getAdjacentBarrenTiles(Grid grid, Tile tile) {
        List<Tile> barrenNeighbors = new ArrayList<>();
        for (Tile neighbor : PathFinder.getAdjacentTiles(grid, tile)) {
            if (neighbor.getStructure() instanceof Barren) {
                barrenNeighbors.add(neighbor);
            }
        }
        return barrenNeighbors;
    }

    private List<Tile> collectTilesByStructure(Grid grid, Class<?> structureClass) {
        List<Tile> result = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTileAt(x, y);
                if (tile != null && structureClass.isInstance(tile.getStructure())) {
                    result.add(tile);
                }
            }
        }
        return result;
    }
}
