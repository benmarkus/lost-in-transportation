package com.lostintransportation.controller;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Station;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Barren;
import com.lostintransportation.model.Road;
import com.lostintransportation.model.Forest;
import com.lostintransportation.model.interfaces.Structure;
import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.utils.PathFinder;
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Map;
import java.util.HashMap;

/**
 * Controller class for managing the game grid and its operations.
 * Handles placement/removal of structures (roads, forests, stations),
 * pathfinding, and grid state queries.
 * 
 * Works with a Grid instance to manage tiles and their structures.
 * Maintains a list of all stations placed on the grid.
 */
public class GridController {
    private Grid grid;
    private ArrayList<Station> stations;

    /**
     * Constructs a GridController for the given grid.
     * Initializes the station list and prepares the controller for grid operations.
     * 
     * @param grid the game grid to manage
     */
    public GridController(Grid grid) {
        this.grid = grid;
        this.stations = new ArrayList<Station>();
    }

    /**
     * Translates grid coordinates to a tile object.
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
     * @param station the Station to place
     * @param tile the target Tile
     * @throws IllegalArgumentException if tile has no road or already has a station
     */
    public void placeStation(Station station, Tile tile) {
        if (!tile.hasStation()) {            
            ((Road)tile.getStructure()).addStation(station);
            stations.add(station);
        } else {
            throw new IllegalArgumentException("Tile must have a road and no existing station to place a new station.");
        }
    }

    /**
     * Removes the station from a tile.
     * The tile must contain a road with a station.
     * 
     * @param tile the target Tile containing the station
     * @throws IllegalArgumentException if tile has no station
     */
    public void removeStation(Tile tile) {
        if (tile.hasStation()) {
            Station station = tile.getStructure().getStation();
            tile.getStructure().removeStation();
            stations.remove(station);
        } else {
            throw new IllegalArgumentException("Tile does not have a station to remove.");
        }
    }

    /**
     * Checks if a tile is occupied by any structure (not barren).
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
     * @throws IllegalArgumentException if tile is not barren
     */
    public void addRoad(Tile tile) {
        if (tile.getStructure() instanceof Barren) {
            tile.setStructure(new Road());
        } else {
            throw new IllegalArgumentException("Tile must be barren to add a road.");
        }
    }

    /**
     * Removes a road from a tile, leaving it barren.
     * The tile must contain a road.
     * 
     * @param tile the target Tile containing the road
     * @throws IllegalArgumentException if tile has no road
     */
    public void removeRoad(Tile tile) {
        if (tile.getStructure() instanceof Road) {
            tile.setStructure(new Barren());
        } else {
            throw new IllegalArgumentException("Tile does not have a road to remove.");
        }
    }

    /**
     * Finds an optimal path from start tile to end tile using A* pathfinding.
     * Delegates to PathFinder utility class.
     * 
     * @param start the starting tile
     * @param end the destination tile
     * @return ArrayList of tiles representing the path, or empty list if no path exists
     */
    public ArrayList<Tile> findPath(Tile start, Tile end) {
        return PathFinder.findPath(grid, start, end);
    }
    
    private boolean isAdjacent(Tile tile1, Tile tile2) {
        return PathFinder.isAdjacent(grid, tile1, tile2);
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
     * Spreads forest to all adjacent barren tiles.
     * Only spreads if the tile contains a Spreadable structure (like Forest).
     * 
     * @param tile the source tile containing the spreadable structure
     */
    public void spreadForest(Tile tile) {
        if (tile.getStructure() instanceof Spreadable) {
            ArrayList<Tile> neighbors = PathFinder.getAdjacentTiles(grid, tile);
            for (Tile neighbor : neighbors) {
                if (neighbor.getStructure() instanceof Barren) {
                    neighbor.setStructure(new Forest());
                }
            }
        }
    }

    /**
     * Gets all stations placed on the grid.
     * 
     * @return ArrayList of all Station objects
     */
    public ArrayList<Station> getStations() {
        return stations;
    }

    /**
     * Gets all tiles containing roads.
     * 
     * @return ArrayList of all tiles with Road structures
     */
    public ArrayList<Tile> getAllRoads() {
        ArrayList<Tile> roads = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTileAt(x, y);
                if (tile != null && tile.getStructure() instanceof Road) {
                    roads.add(tile);
                }
            }
        }
        return roads;
    }

    /**
     * Gets all tiles containing forests.
     * 
     * @return ArrayList of all tiles with Forest structures
     */
    public ArrayList<Tile> getAllForests() {
        ArrayList<Tile> forests = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTileAt(x, y);
                if (tile != null && tile.getStructure() instanceof Forest) {
                    forests.add(tile);
                }
            }
        }
        return forests;
    }

    /**
     * Gets all barren (unoccupied) tiles.
     * 
     * @return ArrayList of all tiles with Barren structures
     */
    public ArrayList<Tile> getAllBarren() {
        ArrayList<Tile> barren = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTileAt(x, y);
                if (tile != null && tile.getStructure() instanceof Barren) {
                    barren.add(tile);
                }
            }
        }
        return barren;
    }

    /**
     * Gets the total number of roads on the grid.
     * 
     * @return the count of all road tiles
     */
    public long getTotalRoadCount() {
        return getAllRoads().size();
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
        return getAllForests().size();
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
        ArrayList<Tile> path = findPath(tile1, tile2);
        return !path.isEmpty();
    }

    /**
     * Adds a forest to a tile.
     * The tile must be barren (unoccupied).
     * 
     * @param tile the target Tile
     * @throws IllegalArgumentException if tile is not barren
     */
    public void addForest(Tile tile) {
        if (tile.getStructure() instanceof Barren) {
            tile.setStructure(new Forest());
        } else {
            throw new IllegalArgumentException("Tile must be barren to add a forest.");
        }
    }

    /**
     * Removes a forest from a tile, leaving it barren.
     * The tile must contain a forest.
     * 
     * @param tile the target Tile containing the forest
     * @throws IllegalArgumentException if tile has no forest
     */
    public void removeForest(Tile tile) {
        if (tile.getStructure() instanceof Forest) {
            tile.setStructure(new Barren());
        } else {
            throw new IllegalArgumentException("Tile does not have a forest to remove.");
        }
    }

    /**
     * Gets the underlying Grid instance managed by this controller.
     * 
     * @return the Grid object
     */
    public Grid getGrid() {
        return grid;
    }
}
