package com.lostintransportation.model.components;

import java.util.List;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class ConsumptionProfile
{
    private final GoodsRateMap goodsRateMap;

    public ConsumptionProfile(Set<GoodsType> consumedTypes) {
        this.goodsRateMap = GoodsRateMap.of(consumedTypes);
    }

    public GoodsRateMap getRateMap() {
        return goodsRateMap;
    }

    public float consumeGoods(List<Goods> goods) {
        //TODO: calculate satisfaction
        return 1.0f;
    }
}
