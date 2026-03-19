package com.lostintransportation.model.structures.economysites;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;

public class Butchery extends EconomySite {
    public Butchery(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.MEAT),
            Set.of(GoodsType.LIVESTOCK, GoodsType.METAL)
        );
    }
}
