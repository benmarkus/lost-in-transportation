package com.lostintransportation.config;

/**
 * Error message strings used for exceptions and internal diagnostics.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class ErrorMessages
{
    // region Null value errors
    public static final String GAMEMANAGER_CANNOT_BE_NULL   = "GameManager object cannot be null";
    public static final String TILE_CANNOT_BE_NULL          = "Tile object cannot be null";
    // endregion

    public static final String GOODTYPE_NOT_ALLOWED_IN_MAP = "GoodsType not allowed in this map: ";

    // unexecutable constructor on purpose
    private ErrorMessages() { throw new IllegalStateException(); }
}
