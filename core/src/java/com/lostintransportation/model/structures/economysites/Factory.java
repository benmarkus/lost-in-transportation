package com.lostintransportation.model.structures.economysites;

import java.util.Set;

import com.lostintransportation.model.components.EconomyComponent;
import com.lostintransportation.model.enums.GoodsType;

public class Factory extends EconomySite {
    public Factory(String name) {
        super(name);
        economyComponent = new EconomyComponent(
            Set.of(GoodsType.METAL, GoodsType.PETROL),
            Set.of(GoodsType.PERSONNEL, GoodsType.ORE, GoodsType.CRUDE_OIL)
        );
    }
}
