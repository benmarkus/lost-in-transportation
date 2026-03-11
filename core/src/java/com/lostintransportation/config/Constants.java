package com.lostintransportation.config;

/**
 * Global numeric and dimensional constants used throughout the game.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class Constants
{
    // region Tile related
    public static final int TILE_WIDTH = 64;
    public static final int TILE_HEIGHT = 64;
    // endregion

    // unexecutable constructor on purpose
    private Constants() { throw new IllegalStateException(); }
}
