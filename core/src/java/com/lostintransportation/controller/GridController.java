package com.lostintransportation.controller;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.interfaces.TickingEntity;
import com.lostintransportation.utils.PathFinder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * Controller class for managing the game grid and its operations.
 * Handles placement/removal of structures (roads, forests, stations),
 * pathfinding, and grid state queries.
 *
 *
 * Works with a Grid instance to manage tiles and their structures.
 * Maintains a list of all stations placed on the grid.
 */
public class GridController
{
    private Grid grid;
    private List<Station> stations;
    private Map<Station, Tile> stationTiles;
    private final Random random;

    /**
     * Constructs a GridController for the given grid.
     * Initializes the station list and prepares the controller for grid operations.
     *
     *
     * @param grid the game grid to manage
     */
    public GridController(Grid grid) {
        this(grid, new Random());
    }

    /**
     * Constructs a GridController with an explicit random source.
     *
     * @param grid the game grid to manage
     * @param random random source used for probabilistic simulation steps
     */
    public GridController(Grid grid, Random random) {
        this.grid = grid;
        this.stations = new ArrayList<>();
        this.stationTiles = new HashMap<>();
        this.random = random;
        scanStationsFromGrid();
    }

    private void scanStationsFromGrid() {
        for (int i = 0; i < grid.getHeight(); i++) {
            for (int j = 0; j < grid.getWidth(); j++) {
                Tile tile = grid.getTileAt(i, j);
                if (tile != null && tile.hasStation()) {
                    Station station = ((Road) tile.getStructure()).getStation();
                    stationTiles.put(station, tile);
                    stations.add(station);
                }
            }
        }
    }

    /**
     * Translates grid coordinates to a tile object.
     *
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @return the Tile at (x, y) or null if out of bounds
     */
    public Tile translatePositionToTile(int x, int y) {
        return grid.getTileAt(x, y);
    }

    /**
     * Places a station on a tile.
     * The tile must contain a road and not already have a station.
     *
     *
     * @param station the Station to place
     * @param tile the target Tile
     * @return true if placement was successful, false otherwise
     */
    public CommandResult placeStation(Station station, Tile tile) {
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
        stations.add(station);
        stationTiles.put(station, tile);

        return new CommandResult.Success();
    }

    /**
     * Removes the station from a tile.
     * The tile must contain a road with a station.
     *
     *
     * @param tile the target Tile containing the station
     * @return true if removal was successful, false otherwise
     */
    public boolean removeStation(Tile tile) {
        if (tile == null || !tile.hasStation()) {
            return false;
        }
        Road road = (Road) tile.getStructure();
        Station station = road.getStation();
        road.removeStation();
        stations.remove(station);
        stationTiles.remove(station);
        return true;
    }

    /**
     * Checks if a tile is occupied by any structure (not barren).
     *
     *
     * @param tile the Tile to check
     * @return true if tile has a structure, false if barren
     */
    public boolean isOccupied(Tile tile) {
        return !(tile.getStructure() instanceof Barren);
    }

    /**
     * Adds a road to a tile.
     * The tile must be barren (unoccupied).
     *
     * @param tile the target Tile
     * @param road the Road to place
     * @return true if the road was added, false otherwise
     */
    public CommandResult addRoad(Tile tile, Road road) {
        if (tile == null || road == null) {
            return new CommandResult.Failure("Cannot place road here");
        }

        boolean isBarren = tile.getStructure() instanceof Barren;
        boolean isForest = tile.getStructure() instanceof Forest;
        if (!isBarren && !isForest) {
            return new CommandResult.Failure("Tile is already occupied");
        }
        if (tile.getSurfaceType() == SurfaceType.MOUNTAIN) {
            return new CommandResult.Failure("Cannot build a road on a mountain");
        }
        if (tile.getSurfaceType() == SurfaceType.WATER) {
            return new CommandResult.Failure("Cannot build a road on water");
        }
        tile.setStructure(road);
        return new CommandResult.Success();
    }

    /**
     * Finds an optimal path from start tile to end tile using A* pathfinding.
     * Delegates to PathFinder utility class.
     *
     * @param start the starting tile
     * @param end the destination tile
     * @return ArrayList of tiles representing the path, or empty list if no path exists
     */
    public List<Tile> findPath(Tile start, Tile end) {
        return PathFinder.findPath(grid, start, end);
    }

    /**
     * Returns a boolean based on if a neighbouring tile is an economysite or not
     *
     * @param tile the tile to check
     * @return true if its adjacent to economysite, false if not
     */
    public boolean isAdjacentToEconomySite(Tile tile){
        List<Tile> neighbours = PathFinder.getAdjacentTiles(grid, tile);
        for (Tile neighbour : neighbours){
            if(neighbour.getStructure() instanceof EconomySite){
                return true;
            }
        }
        return false;
    }

    public EconomySite getAdjacentEconomySite(Tile tile){
        List<Tile> neighbours = PathFinder.getAdjacentTiles(grid, tile);
        for (Tile neighbour : neighbours){
            if(neighbour.getStructure() instanceof EconomySite site){
                return site;
            }
        }
        return null;
    }

    /**
     * Gets the grid coordinates of a tile.
     *
     * @param tile the Tile to locate
     * @return int array [x, y] with grid coordinates, or null if not found
     */
    public int[] getTileCoordinates(Tile tile) {
        return PathFinder.findTileCoordinates(grid, tile);
    }

    /**
     * Gets the tile at specified grid coordinates.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @return the Tile at (x, y) or null if out of bounds
     */
    public Tile getTileByCoordinates(int x, int y) {
        return grid.getTileAt(x, y);
    }

    /**
     * Gets the width of the grid.
     *
     * @return the grid width
     */
    public int getGridWidth() {
        return grid.getWidth();
    }

    /**
     * Gets the height of the grid.
     *
     * @return the grid height
     */
    public int getGridHeight() {
        return grid.getHeight();
    }

    /**
     * Tries to spread the spreadable structure on the given tile.
     * For forests this follows the constrained spread rules.
     *
     * @param tile source tile
     */
    public void spreadSpreadable(Tile tile) {
        if (!(tile.getStructure() instanceof Spreadable spreadable)) {
            return;
        }

        if (tile.getStructure() instanceof Forest) {
            List<Tile> barrenNeighbors = getAdjacentBarrenTiles(tile);
            if (barrenNeighbors.isEmpty()) {
                return;
            }

            Tile chosenNeighbor = barrenNeighbors.get(random.nextInt(barrenNeighbors.size()));
            if (spreadable.spread()) {
                chosenNeighbor.setStructure(new Forest());
            }
            return;
        }

        if (tile.getStructure() instanceof City city) {
            List<Tile> barrenNeighbors = getAdjacentBarrenTiles(tile);
            if (barrenNeighbors.isEmpty()) {
                return;
            }

            Tile chosenNeighbor = barrenNeighbors.get(random.nextInt(barrenNeighbors.size()));
            if (city.spread()) {
                chosenNeighbor.setStructure(city);
            }
            return;
        }

        // Default behavior for other spreadable structures.
        spreadable.spread();
    }

    /**
     * Ticks all spreadable structures on the grid.
     * If a structure is also ticking, its tick behavior runs first.
     */
    public void tickSpreadable() {
        List<Tile> spreadableTiles = getSpreadableTiles();
        for (Tile tile : spreadableTiles) {
            if (tile.getStructure() instanceof TickingEntity tickingEntity
                && !(tile.getStructure() instanceof EconomySite)) {
                tickingEntity.tick();
            }
            spreadSpreadable(tile);
        }
    }

    private List<Tile> getSpreadableTiles() {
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

    private List<Tile> getAdjacentBarrenTiles(Tile tile) {
        List<Tile> barrenNeighbors = new ArrayList<>();
        List<Tile> neighbors = PathFinder.getAdjacentTiles(grid, tile);
        for (Tile neighbor : neighbors) {
            if (neighbor.getStructure() instanceof Barren
                && neighbor.getSurfaceType() == SurfaceType.FIELD) {
                barrenNeighbors.add(neighbor);
            }
        }
        return barrenNeighbors;
    }

    /**
     * Gets all stations placed on the grid.
     *
     * @return ArrayList of all Station objects
     */
    public List<Station> getStations() {
        return stations;
    }

    /**
     * Gets all tiles containing stations.
     *
     * @return List of all tiles with Station structures
     */
    private List<Tile> collectTilesByStructure(Class<?> structureClass) {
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

    /**
     * Gets all tiles containing economy sites.
     *
     * @return List of all tiles with EconomySite structures
     */
    public List<Tile> getAllEconomySite(){
        return collectTilesByStructure(EconomySite.class);
    }

    public List<Tile> getTilesForSite(EconomySite site) {
        List<Tile> result = new ArrayList<>();
        for (Tile tile : getAllEconomySite()) {
            if (tile.getStructure() == site) {
                result.add(tile);
            }
        }
        return result;
    }


    /**
     * Gets all tiles containing roads.
     *
     * @return List of all tiles with Road structures
     */
    public List<Tile> getRoadTiles() {
        return collectTilesByStructure(Road.class);
    }

    /**
     * Gets all tiles containing forests.
     *
     * @return List of all tiles with Forest structures
     */
    public List<Tile> getForestTiles() {
        return collectTilesByStructure(Forest.class);
    }

    /**
     * Gets all barren (unoccupied) tiles.
     *
     * @return List of all tiles with Barren structures
     */
    public List<Tile> getBarrenTiles() {
        return collectTilesByStructure(Barren.class);
    }

    /**
     * Gets all tiles containing roads.
     *
     * @deprecated use getRoadTiles()
     */
    @Deprecated
    public List<Tile> getAllRoads() {
        return getRoadTiles();
    }

    /**
     * Gets all tiles containing forests.
     *
     * @deprecated use getForestTiles()
     */
    @Deprecated
    public List<Tile> getAllForests() {
        return getForestTiles();
    }

    /**
     * Gets all barren (unoccupied) tiles.
     *
     * @deprecated use getBarrenTiles()
     */
    @Deprecated
    public List<Tile> getAllBarren() {
        return getBarrenTiles();
    }

    /**
     * Gets the total number of roads on the grid.
     *
     * @return the count of all road tiles
     */
    public long getTotalRoadCount() {
        return getRoadTiles().size();
    }

    /**
     * Gets the total number of stations on the grid.
     *
     * @return the count of all stations
     */
    public long getTotalStationCount() {
        return stations.size();
    }

    /**
     * Gets the total number of forests on the grid.
     *
     * @return the count of all forest tiles
     */
    public long getTotalForestCount() {
        return getForestTiles().size();
    }

    /**
     * Checks if two tiles are connected via a path of roads.
     * Uses A* pathfinding to determine connectivity.
     *
     * @param tile1 the first tile
     * @param tile2 the second tile
     * @return true if a path exists between the tiles, false otherwise
     */
    public boolean isConnected(Tile tile1, Tile tile2) {
        List<Tile> path = findPath(tile1, tile2);
        return !path.isEmpty();
    }

    /**
     * Adds a forest to a tile.
     * The tile must be barren (unoccupied).
     *
     * @param tile the target Tile
     * @return true if the forest was added, false otherwise
     */
    public boolean addForest(Tile tile) {
        if (tile == null || !(tile.getStructure() instanceof Barren)) {
            return false;
        }
        tile.setStructure(new Forest());
        return true;
    }

    /**
     * Removes a forest from a tile, leaving it barren.
     * The tile must contain a forest.
     *
     * @param tile the target Tile containing the forest
     * @return true if the forest was removed, false otherwise
     */
    public boolean removeForest(Tile tile) {
        if (tile == null || !(tile.getStructure() instanceof Forest)) {
            return false;
        }
        tile.setStructure(new Barren());
        return true;
    }

    /**
     * Gets the underlying Grid instance managed by this controller.
     *
     * @return the Grid object
     */
    public Grid getGrid() {
        return grid;
    }

    /**
     * Checks whether all consecutive station pairs in the list are reachable
     * by the given vehicle via connected roads.
     *
     * @param vehicle  the vehicle that will travel the route
     * @param stations ordered list of stations on the route
     * @return true if every adjacent pair of stations is connected for this vehicle
     */
    public boolean areStationsReachableBy(Vehicle vehicle, List<Station> stations) {
        Objects.requireNonNull(vehicle);
        Objects.requireNonNull(stations);

        if (stations.size() < 2) {
            return true;
        }

        for (int i = 0; i < stations.size() - 1; i++) {
            Tile from = getTileForStation(stations.get(i));
            Tile to   = getTileForStation(stations.get(i + 1));

            if (from == null || to == null) {
                return false;
            }

            if (PathFinder.findPath(grid, from, to, vehicle).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public Tile getTileForStation(Station station) {
        return stationTiles.get(station);
    }

    public List<Tile> findPathFor(Vehicle vehicle, Tile start, Tile end) {
        return PathFinder.findPath(grid, start, end, vehicle);
    }
}
