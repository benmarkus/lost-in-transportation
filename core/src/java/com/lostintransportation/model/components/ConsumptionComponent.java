package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class ConsumptionComponent implements Serializable
{
    private final GoodsProfile goodsProfile;

    public ConsumptionComponent(Set<GoodsType> consumedTypes) {
        this.goodsProfile = GoodsProfile.of(consumedTypes);
    }

    public float consumeGoods(List<Goods> goods) {
        //TODO: calculate satisfaction
        return 1.0f;
    }

    public void grow(float factor) {
        this.goodsProfile.scaleCurrent(factor);
    }

    public Set<GoodsType> allowedTypes() {
        return goodsProfile.allowedTypes();
    }

    public Map<GoodsType, Float> viewRates() {
        return goodsProfile.asUnmodifiableMap();
    }
}
