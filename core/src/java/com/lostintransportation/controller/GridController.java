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
import java.util.ArrayList;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Map;
import java.util.HashMap;

public class GridController {
    private Grid grid;
    private ArrayList<Station> stations;

    public GridController(Grid grid) {
        this.grid = grid;
        this.stations = new ArrayList<Station>();
    }
    
    private int[] findTileCoordinates(Tile tile) {
        if (tile == null) {
            return null;
        }
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile candidate = grid.getTileAt(x, y);
                if (candidate == tile || (candidate != null && candidate.equals(tile))) {
                    return new int[]{x, y};
                }
            }
        }
        return null;
    }

    public Tile translatePositionToTile(int x, int y) {
        return grid.getTileAt(x, y);
    }

    public void placeStation(Station station, Tile tile) {
        if (!tile.hasStation()) {            
            ((Road)tile.getStructure()).addStation(station);
            stations.add(station);
        } else {
            throw new IllegalArgumentException("Tile must have a road and no existing station to place a new station.");
        }
    }

    public void removeStation(Tile tile) {
        if (tile.hasStation()) {
            Station station = tile.getStructure().getStation();
            tile.getStructure().removeStation();
            stations.remove(station);
        } else {
            throw new IllegalArgumentException("Tile does not have a station to remove.");
        }
    }

    public boolean isOccupied(Tile tile) {
        return !(tile.getStructure() instanceof Barren);
    }

    public void addRoad(Tile tile) {
        if (tile.getStructure() instanceof Barren) {
            tile.setStructure(new Road());
        } else {
            throw new IllegalArgumentException("Tile must be barren to add a road.");
        }
    }

    public void removeRoad(Tile tile) {
        if (tile.getStructure() instanceof Road) {
            tile.setStructure(new Barren());
        } else {
            throw new IllegalArgumentException("Tile does not have a road to remove.");
        }
    }

    public ArrayList<Tile> findPath(Tile start, Tile end) {
        if (start == null || end == null) {
            return new ArrayList<>();
        }
        //BFS 
        //TODO: A* and move to utils
        Queue<Tile> queue = new LinkedList<>();
        Map<Tile, Tile> previousTile = new HashMap<>();
        queue.add(start);
        previousTile.put(start, null);
        while (!queue.isEmpty()) {
            Tile current = queue.poll();    
            if (current.equals(end)) {
                ArrayList<Tile> path = new ArrayList<>();
                Tile node = end;
                while (node != null) {
                    path.add(0, node);
                    node = previousTile.get(node);
                }
                return path;
            }
            ArrayList<Tile> neighbors = getAdjacentTiles(current);
            for (Tile neighbor : neighbors) {
                if (!previousTile.containsKey(neighbor) && isTraversable(neighbor)) {
                    previousTile.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        return new ArrayList<>();
    }
    
    private boolean isTraversable(Tile tile) {
        if (tile == null) {
            return false;
        }
        Structure structure = tile.getStructure();
        return structure instanceof Road || tile.hasStation();
    }
    
    private ArrayList<Tile> getAdjacentTiles(Tile tile) {
        ArrayList<Tile> adjacent = new ArrayList<>();
        int[] coords = findTileCoordinates(tile);
        if (coords == null) {
            return adjacent;
        }
        int x = coords[0];
        int y = coords[1];
        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        
        for (int[] dir : directions) {
            int newX = x + dir[0];
            int newY = y + dir[1];
            
            if (newX >= 0 && newX < grid.getWidth() && newY >= 0 && newY < grid.getHeight()) {
                Tile candidate = grid.getTileAt(newX, newY);
                if (candidate != null) {
                    adjacent.add(candidate);
                }
            }
        }
        
        return adjacent;
    }
    
    private boolean isAdjacent(Tile tile1, Tile tile2) {
        int[] coords1 = findTileCoordinates(tile1);
        int[] coords2 = findTileCoordinates(tile2);
        if (coords1 == null || coords2 == null) {
            return false;
        }
        
        int dx = Math.abs(coords1[0] - coords2[0]);
        int dy = Math.abs(coords1[1] - coords2[1]);
        return (dx + dy) == 1;
    }
    
    public int[] getTileCoordinates(Tile tile) {
        return findTileCoordinates(tile);
    }
    
    public Tile getTileByCoordinates(int x, int y) {
        return grid.getTileAt(x, y);
    }
    
    public int getGridWidth() {
        return grid.getWidth();
    }
    
    public int getGridHeight() {
        return grid.getHeight();
    }
    
    public void spreadForest(Tile tile) {
        if (tile.getStructure() instanceof Spreadable) {
            ArrayList<Tile> neighbors = getAdjacentTiles(tile);
            for (Tile neighbor : neighbors) {
                if (neighbor.getStructure() instanceof Barren) {
                    neighbor.setStructure(new Forest());
                }
            }
        }
    }

    public ArrayList<Station> getStations() {
        return stations;
    }
    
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
    
    public long getTotalRoadCount() {
        return getAllRoads().size();
    }
    
    public long getTotalStationCount() {
        return stations.size();
    }
    
    public long getTotalForestCount() {
        return getAllForests().size();
    }
    
    public boolean isConnected(Tile tile1, Tile tile2) {
        ArrayList<Tile> path = findPath(tile1, tile2);
        return !path.isEmpty();
    }
    
    public void addForest(Tile tile) {
        if (tile.getStructure() instanceof Barren) {
            tile.setStructure(new Forest());
        } else {
            throw new IllegalArgumentException("Tile must be barren to add a forest.");
        }
    }
    
    public void removeForest(Tile tile) {
        if (tile.getStructure() instanceof Forest) {
            tile.setStructure(new Barren());
        } else {
            throw new IllegalArgumentException("Tile does not have a forest to remove.");
        }
    }
    
    public Grid getGrid() {
        return grid;
    }
}
