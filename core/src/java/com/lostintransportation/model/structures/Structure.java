package com.lostintransportation.model.structures;

import com.lostintransportation.model.structures.interfaces.Traverser;

/**
 * Represents a structure that can be placed on a tile in the game world.
 * Serves as a base type for all structures in the game.
 */
public sealed interface Structure permits Barren, Water, Mountain, Road, EconomySite, Forest
{
    boolean accept(Traverser visitor);
}