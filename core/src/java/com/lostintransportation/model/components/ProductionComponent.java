package com.lostintransportation.model.components;

import java.util.List;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class ProductionComponent
{
    private final GoodsProfile goodsProfile;

    public ProductionComponent(Set<GoodsType> producedTypes) {
        this.goodsProfile = GoodsProfile.of(producedTypes);
    }

    public void adjust(float satisfaction) {
        this.goodsProfile.scaleFromDefaults(satisfaction);
    }

    public List<Goods> produceGoods() {

    }
}
