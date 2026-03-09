package com.lostintransportation.controller;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Station;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Barren;
import com.lostintransportation.model.Road;
import com.lostintransportation.model.interfaces.Structure;
import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.interfaces.Spreadable;
import java.util.ArrayList;

public class GridController {
    private Grid grid;
    private ArrayList<Station> stations;

    public GridController(Grid grid) {
        this.grid = grid;
        this.stations = new ArrayList<Station>();
    }

    public Tile translatePositionToTile(int x, int y) {
        return grid.getTileAt(x, y);
    }

    public void placeStation(Station station, Tile tile) {
        if (!tile.hasStation()) {            
            tile.getStructure().addStation(station);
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
            tile = new Tile(new Road());
        } else {
            throw new IllegalArgumentException("Tile must be barren to add a road.");
        }
    }

    public void removeRoad(Tile tile) {
        if (tile.getStructure() instanceof Road) {
            tile = new Tile(new Barren());
        } else {
            throw new IllegalArgumentException("Tile does not have a road to remove.");
        }
    }

    public void canSpread(Spreadable spreadable) {
        //TODO: Implement logic to determine if a spreadable structure can spread to adjacent tiles based on surface type and existing structures.
        //Forest spreadind not critical, implement later.
    }

    public ArrayList<Station> getStations() {
        return stations;
    }
}
