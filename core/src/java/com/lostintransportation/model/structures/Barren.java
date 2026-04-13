package com.lostintransportation.model.structures;

import com.lostintransportation.model.structures.interfaces.Traverser;

/**
 * Represents a barren tile that has no special properties.
 * This is a basic structure type that serves as empty land in the game world.
 */
public final class Barren implements Structure
{
    /**
    * Constructs a new Barren tile.
    */
    public Barren(){}

    @Override
    public boolean accept(Traverser visitor) {
        return visitor.canTraverseBarren(this);
    }
}
