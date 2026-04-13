package com.lostintransportation.model.structures.interfaces;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Bakery;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Butchery;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.Factory;
import com.lostintransportation.model.structures.Farm;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Mine;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Water;

public interface Traverser
{
    boolean canTraverse(Tile tile);
    boolean canTraverseWater(Water water);
    boolean canTraverseForest(Forest forest);
    boolean canTraverseCity(City city);
    boolean canTraverseBarren(Barren barren);
    boolean canTraverseRoad(Road road);
    boolean canTraverseBakery(Bakery bakery);
    boolean canTraverseButchery(Butchery butchery);
    boolean canTraverseFactory(Factory factory);
    boolean canTraverseFarm(Farm farm);
    boolean canTraverseMine(Mine mine);
    boolean canTraverseMountain(Mountain mountain);
}
