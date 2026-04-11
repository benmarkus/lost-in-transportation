package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class ProductionComponent implements Serializable
{
    private final GoodsProfile goodsProfile;

    public ProductionComponent(Set<GoodsType> producedTypes) {
        this.goodsProfile = GoodsProfile.of(producedTypes);
    }

    public void adjust(float satisfaction) {
        this.goodsProfile.scaleFromDefaults(satisfaction);
    }

    public void grow(float factor) {
        this.goodsProfile.scaleCurrent(factor);
    }

    public List<Goods> produceGoods() {
        return goodsProfile.asUnmodifiableMap().entrySet().stream()
            .map(entry -> new Goods(entry.getKey(), (int) (float) entry.getValue())) // casting to int, to avoid float values in delivery
            .toList();
    }

    public Set<GoodsType> allowedTypes() {
        return goodsProfile.allowedTypes();
    }

    public Map<GoodsType, Float> viewRates() {
        return goodsProfile.asUnmodifiableMap();
    }
}
