package com.lostintransportation.model.structures;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.interfaces.Traverser;

public final class Butchery extends EconomySite
{
    public Butchery(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.MEAT),
            Set.of(GoodsType.LIVESTOCK, GoodsType.METAL)
        );
    }

    @Override
    public boolean accept(Traverser visitor) {
        return visitor.canTraverseButchery(this);
    }
}
