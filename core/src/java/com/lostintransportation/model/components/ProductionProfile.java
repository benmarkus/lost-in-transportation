package com.lostintransportation.model.components;

import java.util.List;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class ProductionProfile
{
    private final GoodsRateMap goodsRateMap;

    public ProductionProfile(Set<GoodsType> producedTypes) {
        this.goodsRateMap = GoodsRateMap.of(producedTypes);
    }

    public void adjust(float satisfaction) {
        this.goodsRateMap.scaleFromDefaults(satisfaction);
    }

    public GoodsRateMap getRateMap() {
        return this.goodsRateMap;
    }

    public List<Goods> produceGoods() {

    }
}
