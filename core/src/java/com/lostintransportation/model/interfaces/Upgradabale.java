package com.lostintransportation.model.interfaces;

/**
 * Represents an entity that can be upgraded.
 * Allows entities to improve their properties over time.
 */
public interface Upgradabale {
    /**
     * Upgrades the entity, improving its properties.
     * The specific upgrades applied are implementation-specific.
     */
    public void upgrade();
}
