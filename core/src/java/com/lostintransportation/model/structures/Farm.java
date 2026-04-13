package com.lostintransportation.model.structures;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.StructureVisitor;

public final class Farm extends EconomySite {
    public Farm(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.GRAIN, GoodsType.LIVESTOCK),
            Set.of(GoodsType.PERSONNEL, GoodsType.BREAD, GoodsType.METAL)
        );
    }

    @Override
    public <T> T accept(StructureVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
