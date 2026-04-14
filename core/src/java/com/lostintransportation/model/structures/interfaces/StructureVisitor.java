package com.lostintransportation.model.structures.interfaces;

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

public interface StructureVisitor<T>
{
    T visit(Water water);
    T visit(Forest forest);
    T visit(City city);
    T visit(Barren barren);
    T visit(Road road);
    T visit(Bakery bakery);
    T visit(Butchery butchery);
    T visit(Factory factory);
    T visit(Farm farm);
    T visit(Mine mine);
    T visit(Mountain mountain);
}
