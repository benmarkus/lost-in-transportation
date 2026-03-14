package com.lostintransportation.config;

/**
 * Global numeric and dimensional constants used throughout the game.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class Constants
{
    // region Tile related

    /**
     * DISCLAIMER: This value is not related to the visual representation of the tile,
     * this value is used for game logic calculations of vehicles moving.
     * <p>
     * For visual representation values {@link ViewSettings use ViewSettings constants}!
    */ 
    public static final int TILE_WIDTH = 64;
    /**
     * DISCLAIMER: This value is not related to the visual representation of the tile,
     * this value is used for game logic calculations of vehicles moving.
     * <p>
     * For visual representation values {@link ViewSettings use ViewSettings constants}!
    */ 
    public static final int TILE_HEIGHT = 64;
    // endregion

    // unexecutable constructor on purpose
    private Constants() { throw new IllegalStateException(); }
}
