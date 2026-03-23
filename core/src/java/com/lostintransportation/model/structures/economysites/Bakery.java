package com.lostintransportation.model.structures.economysites;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;

public class Bakery extends EconomySite {
    public Bakery(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.BREAD),
            Set.of(GoodsType.PERSONNEL, GoodsType.GRAIN, GoodsType.PETROL)
        );
    }
}
