package com.lostintransportation.model.interfaces;

import com.lostintransportation.model.structures.Structure;

/**
 * Represents an entity that can spread to adjacent areas.
 */
public interface Spreadable
{
    /**
     * Returns true if the structural condition for spreading is met.
     */
    boolean reachedSpreadThreshold();

    /**
     * Returns the probability of a successful spread when the condition is met.
     */
    double spreadChance();

    /**
     * Returns the structure to place on the target tile when spreading succeeds.
     */
    Structure spreadResult();

    /**
     * Advances internal growth state for one tick. No-op by default.
     */
    default void grow() {}
}
