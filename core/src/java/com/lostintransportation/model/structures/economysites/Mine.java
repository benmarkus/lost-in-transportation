package com.lostintransportation.model.structures.economysites;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;

public class Mine extends EconomySite {
    public Mine(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL),
            Set.of(GoodsType.PERSONNEL, GoodsType.MEAT, GoodsType.PETROL)
        );
    }
}
