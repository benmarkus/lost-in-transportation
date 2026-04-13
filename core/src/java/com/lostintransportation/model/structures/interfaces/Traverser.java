package com.lostintransportation.model.structures.interfaces;

import com.lostintransportation.model.structures.Bakery;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;

public interface Traverser
{
    boolean canTraverseForest(Forest forest);
    boolean canTraverseCity(City city);
    boolean canTraverseBarren(Barren barren);
    boolean canTraverseRoad(Road road);
    boolean canTraverseBakery(Bakery bakery);
}
