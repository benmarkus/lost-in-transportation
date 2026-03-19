package com.lostintransportation.model.structures.economysites;

/**
 * Represents a facility in the game.
 * Facilities are generated during map generation and cannot be moved or
 * destroyed by the player.
 */
public class Facility extends EconomySite {
    /**
     * Constructs a new Facility with the given name
     *
     * @param name the display name of the facility
     */
    public Facility(String name) {
        super(name);
    }
}
