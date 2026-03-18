package com.lostintransportation.model.components;

import java.util.List;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class ProductionProfile
{
    private final GoodsRateMap goodsRateMap;

    public ProductionProfile(GoodsType... producedTypes) {
        this.goodsRateMap = GoodsRateMap.of(producedTypes);
    }

    public List<Goods> produceGoods() {

    }
}
