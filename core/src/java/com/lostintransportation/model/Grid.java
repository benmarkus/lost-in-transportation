package com.lostintransportation.model;

/**
 * Represents a grid of tiles that forms the game world.
 * The grid provides access to tiles at specific coordinates.
 */
public class Grid {
    private Tile[][] tiles;

    /**
     * Constructs a Grid with the specified tile map.
     * 
     * @param tileMap the 2D array of integers that represents the grid
     */
    public Grid(int[][] tileMap) {
        // Constucts the actual tile map based on the input tileMap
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
}
