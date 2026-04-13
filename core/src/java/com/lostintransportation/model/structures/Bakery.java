package com.lostintransportation.model.structures;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.Traverser;

public final class Bakery extends EconomySite {
    public Bakery(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.BREAD),
            Set.of(GoodsType.PERSONNEL, GoodsType.GRAIN, GoodsType.PETROL)
        );
    }

    public boolean accept(Traverser t) {
        return t.canTraverseBakery(this);
    }
}
