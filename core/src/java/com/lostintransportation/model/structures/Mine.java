package com.lostintransportation.model.structures;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Mine extends EconomySite {
    public Mine(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL),
            Set.of(GoodsType.PERSONNEL, GoodsType.MEAT, GoodsType.PETROL)
        );
    }

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
