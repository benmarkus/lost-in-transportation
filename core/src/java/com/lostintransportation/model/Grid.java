package com.lostintransportation.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lostintransportation.config.SiteNames;
import com.lostintransportation.model.enums.StructureType;
import com.lostintransportation.model.structures.Bakery;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Butchery;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.structures.Factory;
import com.lostintransportation.model.structures.Farm;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Mine;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.Structure;
import com.lostintransportation.model.structures.Water;

/**
 * Represents a grid of tiles that forms the game world.
 * The grid provides access to tiles at specific coordinates.
 */
public class Grid implements Serializable {
    private Tile[][] tiles;
    private final List<EconomySite> economySites = new ArrayList<>();
    private final List<Station> stations = new ArrayList<>();
    private final Map<Station, Tile> stationTiles = new HashMap<>();

    /**
     * Constructs a Grid with the specified tile map.
     * 0 = barren, -1 = water, 1 = mountain, 2 = city,
    * 3 = mine, 4 = factory, 5 = farm, 6 = bakery, 7 = butchery, 8 = road, 9 = forest.
     *
     * @param tileMap the 2D array of integers that represents the grid
     */
    public Grid(int[][] tileMap) {
        int rows = tileMap.length;
        int cols = tileMap[0].length;
        tiles = new Tile[rows][cols];

        EconomySite[][] siteMap = buildSiteMap(tileMap, rows, cols);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                EconomySite site = siteMap[i][j];
                StructureType structureType = StructureType.fromInt(tileMap[i][j]);
                Structure structure = site != null ? site
                    : structureType == StructureType.ROAD   ? new Road()
                    : structureType == StructureType.FOREST ? new Forest(tileMap[i][j] - 8)
                    : tileMap[i][j] == -1 ? new Water()
                    : tileMap[i][j] ==  1 ? new Mountain()
                    : new Barren();
                tiles[i][j] = new Tile(structure);
            }
        }
    }

    private EconomySite[][] buildSiteMap(int[][] tileMap, int rows, int cols) {
        EconomySite[][] siteMap = new EconomySite[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (siteMap[i][j] != null) continue;

                StructureType structure = StructureType.fromInt(tileMap[i][j]);
                EconomySite site = switch (structure) {
                    case CITY     -> new City(SiteNames.random(structure));
                    case MINE     -> new Mine(SiteNames.random(structure));
                    case FACTORY  -> new Factory(SiteNames.random(structure));
                    case FARM     -> new Farm(SiteNames.random(structure));
                    case BAKERY   -> new Bakery(SiteNames.random(structure));
                    case BUTCHERY -> new Butchery(SiteNames.random(structure));
                    default       -> null;
                };

                if (site == null) continue;

                economySites.add(site);
                int size = (structure == StructureType.CITY) ? 3 : 2;
                for (int di = 0; di < size; di++) {
                    for (int dj = 0; dj < size; dj++) {
                        siteMap[i + di][j + dj] = site;
                    }
                }
            }
        }
        return siteMap;
    }

    public void addStation(Station station, Tile tile) {
        stations.add(station);
        stationTiles.put(station, tile);
    }

    public void removeStation(Station station) {
        stations.remove(station);
        stationTiles.remove(station);
    }

    public Tile getTileForStation(Station station) {
        return stationTiles.get(station);
    }

    public List<Station> getStations() {
        return Collections.unmodifiableList(stations);
    }

    public List<EconomySite> getEconomySites() {
        return Collections.unmodifiableList(economySites);
    }

    /**
     * Gets the tile at the specified coordinates.
     * Returns null if the coordinates are out of bounds.
     *
     * @param i the row index
     * @param j the column index
     * @return the Tile at (i, j) or null if out of bounds
     */
    public Tile getTileAt(int i, int j) {
        if (i < 0 || i >= tiles.length || j < 0 || j >= tiles[0].length) {
            return null;
        }
        return tiles[i][j];
    }

    public int getWidth() {
        return tiles[0].length;
    }

    public int getHeight() {
        return tiles.length;
    }
}
