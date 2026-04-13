package com.lostintransportation.model.structures;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Factory extends EconomySite {
    public Factory(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.METAL, GoodsType.PETROL),
            Set.of(GoodsType.PERSONNEL, GoodsType.ORE, GoodsType.CRUDE_OIL)
        );
    }

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
