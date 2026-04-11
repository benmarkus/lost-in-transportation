package com.lostintransportation.model.interfaces;

/**
 * Represents an entity in the game world that can be updated periodically.
 * All entities that require time-based updates should implement this interface.
 */
public interface TickingEntity
{
    /**
     * Updates the entity state for a single time step.
     * Called each game tick to allow the entity to perform its time-based behavior.
     */
    public void tick();
}
