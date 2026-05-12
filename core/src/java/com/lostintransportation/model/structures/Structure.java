package com.lostintransportation.model.structures;

import com.lostintransportation.model.structures.interfaces.StructureVisitor;
import java.io.Serializable;

/**
 * Represents a structure that can be placed on a tile in the game world. Serves as a base type for
 * all structures in the game.
 */
public sealed interface Structure extends Serializable
    permits Barren, Water, Mountain, Road, EconomySite, Forest {
  <T> T accept(StructureVisitor<T> visitor);
}
