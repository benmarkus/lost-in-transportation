package com.lostintransportation.model.interfaces;

/**
 * Represents an entity that can spread to adjacent areas.
 * Combines the ability to be upgraded with the ability to expand its presence.
 */
public interface Spreadable {
    /**
     * Spreads the entity to adjacent areas or tiles.
     * The spreading behavior is implementation-specific.
     *
     * @return true if the spread attempt succeeded
     */
    public boolean spread();
}
