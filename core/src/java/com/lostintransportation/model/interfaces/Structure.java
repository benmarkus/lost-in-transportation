package com.lostintransportation.model.interfaces;

import com.lostintransportation.model.Station;

/**
 * Represents a structure that can be placed on a tile in the game world.
 * Serves as a base type for all structures in the game.
 */
public interface Structure {
    /**
     * Gets the station associated with this structure, if any.
     * 
     * @return the Station, or null if this structure does not have a station
     */
    default Station getStation() {
        return null;
    }

    /**
     * Removes the station from this structure.
     * This method only has an effect on structures that can have stations.
     */
    default void removeStation() {
        // Default implementation does nothing
    }
}