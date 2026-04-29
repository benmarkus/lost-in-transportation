package com.lostintransportation.services.mapgeneration;

/**
 * Immutable description of a successfully placed economy site on the map.
 *
 * @param tileCode the tile code identifying the site type
 * @param topRow   top-left row of the site block
 * @param leftCol  top-left column of the site block
 * @param size     side length of the square site block in tiles
 */
record SitePlacement(int tileCode, int topRow, int leftCol, int size) {

    /** @return the row index of the centre tile of this site block */
    int centerRow() {
        return topRow + size / 2;
    }

    /** @return the column index of the centre tile of this site block */
    int centerCol() {
        return leftCol + size / 2;
    }
}
