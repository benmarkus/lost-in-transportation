package com.lostintransportation.model.structures.interfaces;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Water;

public interface Traverser extends StructureVisitor<Boolean>
{
    default boolean canTraverse(Tile tile) {
        return switch (tile.getStructure()) {
            case null          -> false;
            case Road r        -> visit(r);
            case Barren b      -> visit(b);
            case Forest f      -> visit(f);
            case Water w       -> visit(w);
            case Mountain m    -> visit(m);
            case EconomySite e -> e.accept(this);
        };
    }
}
