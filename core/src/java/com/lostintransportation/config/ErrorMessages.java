package com.lostintransportation.config;

/**
 * Error message strings used for exceptions and internal diagnostics.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class ErrorMessages
{
    // region Command Failure messages
    public static final String GENERAL_ERROR                  = "Unexpected error";
    public static final String INVALID_ROUTE_ASSIGNMENT       = "Invalid route assignment";
    public static final String NOT_ENOUGH_STATIONS_IN_ROUTE   = "A route must contain at least 2 stations";
    public static final String ROUTE_INCOMPLETABLE_BY_VEHICLE = "Not all stations are reachable by this vehicle";
    public static final String CANNOT_PLACE_ROAD              = "Cannot place road here";
    public static final String INSUFFICIENT_CAPITAL_FOR_ROAD  = "Not enough capital to build a road";
    public static final String CANNOT_PLACE_STATION           = "Cannot place station here";
    public static final String INSUFFICIENT_CAPITAL_FOR_STATION = "Not enough capital to build a station";
    public static final String STATION_REQUIRES_ROAD          = "Station must be placed on a road";
    public static final String STATION_NOT_ADJACENT_TO_CITY   = "Station must be adjacent to a city";
    public static final String NO_VEHICLE_SELECTED            = "No vehicle selected";
    // endregion

    // region Null value errors
    public static final String GAMEMANAGER_CANNOT_BE_NULL   = "GameManager object cannot be null";
    public static final String TILE_CANNOT_BE_NULL          = "Tile object cannot be null";
    // endregion

    public static final String GOODTYPE_NOT_ALLOWED_IN_MAP = "GoodsType not allowed in this map: ";

    // unexecutable constructor on purpose
    private ErrorMessages() { throw new IllegalStateException(); }
}
