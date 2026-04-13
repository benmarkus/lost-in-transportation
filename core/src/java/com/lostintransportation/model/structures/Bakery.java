package com.lostintransportation.model.structures;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Bakery extends EconomySite {
    public Bakery(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.BREAD),
            Set.of(GoodsType.PERSONNEL, GoodsType.GRAIN, GoodsType.PETROL)
        );
    }

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
