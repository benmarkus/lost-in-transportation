package com.lostintransportation.model.structures.economysites;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;

public class Farm extends EconomySite {
    public Farm(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.GRAIN, GoodsType.LIVESTOCK),
            Set.of(GoodsType.PERSONNEL, GoodsType.BREAD, GoodsType.METAL)
        );
    }
}
