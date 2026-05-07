package com.lostintransportation.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.interfaces.Spreadable;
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
public class Grid implements Serializable 
{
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
        int rows = tileMap.length, cols = tileMap[0].length;

        tiles = new Tile[rows][cols];
        EconomySite[][] siteMap = buildSiteMap(tileMap, rows, cols);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
               tiles[i][j] = createTile(i, j, tileMap[i][j], siteMap[i][j]);
            }
        }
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

    public List<Spreadable> getSpreadables() {
        List<Spreadable> result = new ArrayList<>();
        for (int x = 0; x < getWidth(); x++) {
            for (int y = 0; y < getHeight(); y++) {
                Tile tile = getTileAt(x, y);
                if (tile != null && tile.getStructure() instanceof Spreadable s) {
                    result.add(s);
                }
            }
        }
        return result;
    }

    public Tile getTileForSpreadable(Spreadable spreadable) {
        for (int x = 0; x < getWidth(); x++) {
            for (int y = 0; y < getHeight(); y++) {
                Tile tile = getTileAt(x, y);
                if (tile != null && tile.getStructure() == spreadable) return tile;
            }
        }
        return null;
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

    private EconomySite[][] buildSiteMap(int[][] tileMap, int rows, int cols) {
        EconomySite[][] siteMap = new EconomySite[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (siteMap[i][j] != null) continue;

                EconomySite site = createSite(tileMap[i][j]);
                if (site == null) continue;

                economySites.add(site);
                placeSite(siteMap, site, i, j, getSiteSize(tileMap[i][j]));
            }
        }
        return siteMap;
    }

    private int getSiteSize(int tileCode) {
        return tileCode == GameSettings.TILE_CODE_CITY ? 3 : 2;
    }

    private void placeSite(EconomySite[][] siteMap, EconomySite site, int i, int j, int size) {
        for (int di = 0; di < size; di++) {
            for (int dj = 0; dj < size; dj++) {
                siteMap[i + di][j + dj] = site;
            }
        }
    }
    
    private EconomySite createSite(int tileCode) {
        return switch (tileCode) {
            case GameSettings.TILE_CODE_CITY     -> new City(City.randomName());
            case GameSettings.TILE_CODE_MINE     -> new Mine(Mine.randomName());
            case GameSettings.TILE_CODE_FACTORY  -> new Factory(Factory.randomName());
            case GameSettings.TILE_CODE_FARM     -> new Farm(Farm.randomName());
            case GameSettings.TILE_CODE_BAKERY   -> new Bakery(Bakery.randomName());
            case GameSettings.TILE_CODE_BUTCHERY -> new Butchery(Butchery.randomName());
            default -> null;
        };
    }

    private Tile createTile(int x, int y, int tileCode, EconomySite site) {
        Tile tile = new Tile(x, y, buildStructure(tileCode, site));
        if (site instanceof City city) city.getRoadForTile(tile);
        return tile;
    }
    
    private Structure buildStructure(int tileCode, EconomySite site) {
        if (site != null) return site;
        return switch (tileCode) {
            case GameSettings.TILE_CODE_WATER    -> new Water();
            case GameSettings.TILE_CODE_MOUNTAIN -> new Mountain();
            case GameSettings.TILE_CODE_ROAD     -> new Road();
            default -> tileCode >= GameSettings.TILE_CODE_FOREST_LEVEL1
                ? new Forest(tileCode - GameSettings.TILE_CODE_FOREST_LEVEL1 + 1)
                : new Barren();
        };
    }
}
