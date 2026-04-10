package com.lostintransportation.model;

import java.io.Serializable;

import com.lostintransportation.model.interfaces.Structure;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.enums.SurfaceType;

/**
 * Represents a single tile in the game grid.
 * Each tile can contain a structure and has a surface type.
 */
public class Tile implements Serializable {
    private Structure structure;
    private SurfaceType surfaceType;

    /**
     * Constructs a Tile with the specified structure.
     * 
     * @param structure the Structure to place on this tile
     */
    public Tile(Structure structure) {
        this(structure, SurfaceType.FIELD);
    }

    public SurfaceType getSurfaceType() {
        return surfaceType;
    }

    public Tile(Structure structure, SurfaceType surfaceType) {
        this.structure = structure;
        this.surfaceType = surfaceType;
    }
    
    /**
     * Gets the structure on this tile.
     * 
     * @return the Structure on this tile
     */
    public Structure getStructure() {
        return structure;
    }
    
    /**
     * Checks if this tile contains a road.
     *
     * @return true if the structure is a Road, false otherwise
     */
    public boolean hasRoad() {
        return structure instanceof Road;
    }

    /**
     * Returns the road on this tile, or null if there is no road.
     *
     * @return the Road, or null
     */
    public Road getRoad() {
        return structure instanceof Road road ? road : null;
    }
    
    /**
     * Checks if this tile has a station.
     * A tile has a station if it contains a road with a station.
     * 
     * @return true if this tile has a station, false otherwise
     */
    public boolean hasStation() {
        if (hasRoad()) {
            return ((Road) structure).hasStation();
        }
        return false;
    }

    /**
     * Indicates whether this tile can be traversed by pathfinding.
     * Currently only road tiles are traversable.
     *
     * @return true if traversable for pathfinding
     */
    public boolean isTraversableForPathfinding() {
        return hasRoad();
    }

    /**
     * Sets the structure on this tile.
     * 
     * @param structure the Structure to place on this tile
     */
    public void setStructure(Structure structure) {
        this.structure = structure;
    }
}
