package com.lostintransportation.model.structures;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.Traverser;

public final class Factory extends EconomySite {
    public Factory(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.METAL, GoodsType.PETROL),
            Set.of(GoodsType.PERSONNEL, GoodsType.ORE, GoodsType.CRUDE_OIL)
        );
    }

    @Override
    public boolean accept(Traverser visitor) {
        return visitor.canTraverseFactory(this);
    }
}
