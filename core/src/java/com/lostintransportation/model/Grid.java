package com.lostintransportation.model;

import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.economysites.Facility;
import com.lostintransportation.model.enums.StructureType;

/**
 * Represents a grid of tiles that forms the game world.
 * The grid provides access to tiles at specific coordinates.
 */
public class Grid {
    private Tile[][] tiles;

    /**
     * Constructs a Grid with the specified tile map.
     * 0 = barren field, -1 = water, 1 = mountain, 2 = city, 3 = facility.
     *
     * @param tileMap the 2D array of integers that represents the grid
     */
    public Grid(int[][] tileMap) {
        tiles = new Tile[tileMap.length][tileMap[0].length];
        for (int i = 0; i < tileMap.length; i++) {
            for (int j = 0; j < tileMap[i].length; j++) {
                SurfaceType surface = SurfaceType.fromInt(tileMap[i][j]);
                StructureType structure = StructureType.fromInt(tileMap[i][j]);
                switch(structure){
                    case CITY     -> tiles[i][j] = new Tile(new City("City"), surface);
                    case FACILITY -> tiles[i][j] = new Tile(new Facility("Facility"), surface);
                    default       -> tiles[i][j] = new Tile(new Barren(), surface);
                }
            }
        }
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
