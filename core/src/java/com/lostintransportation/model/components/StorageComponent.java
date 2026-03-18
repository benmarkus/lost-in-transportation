package com.lostintransportation.model.components;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class StorageComponent
{
    private final EnumMap<GoodsType, Goods> producedGoods;
    private final EnumMap<GoodsType, Goods> consumableGoods;

    public StorageComponent(ProductionProfile production, ConsumptionProfile consumption) {
        producedGoods    = initSlots(production.getRateMap());
        consumableGoods  = initSlots(consumption.getRateMap());
    }

    private EnumMap<GoodsType, Goods> initSlots(GoodsRateMap rateMap) {
        EnumMap<GoodsType, Goods> map = new EnumMap<>(GoodsType.class);
        for (GoodsType type : rateMap.allowedTypes()) {
            map.put(type, new Goods(type, 0));
        }
        return map;
    }

    public void storeProduced(Goods goods) {
        store(producedGoods, goods);
    }

    public void storeProduced(List<Goods> goodsList) {
        for (Goods goods : goodsList) {
            store(producedGoods, goods);
        }
    }

    public void storeConsumable(Goods goods) {
        store(consumableGoods, goods);
    }

    public Map<GoodsType, Goods> getProducedGoods() {
        return Collections.unmodifiableMap(producedGoods);
    }

    public boolean hasConsumables() {
        return consumableGoods.values().stream().anyMatch(g -> g.getAmount() > 0);
    }

    public Map<GoodsType, Goods> getConsumableGoods() {
        return Collections.unmodifiableMap(consumableGoods);
    }

    public Goods takeProduced(GoodsType type) {
        return take(producedGoods, type);
    }

    public Goods takeConsumable(GoodsType type) {
        return take(consumableGoods, type);
    }

    public List<Goods> takeAllProduced() {
        return takeAll(producedGoods);
    }

    public List<Goods> takeAllConsumable() {
        return takeAll(consumableGoods);
    }

    private List<Goods> takeAll(EnumMap<GoodsType, Goods> slot) {
        List<Goods> taken = new ArrayList<>(slot.values());
        slot.replaceAll((type, goods) -> new Goods(type, 0));
        return taken;
    }

    private Goods take(EnumMap<GoodsType, Goods> slot, GoodsType type) {
        if (!slot.containsKey(type)) {
            throw new IllegalArgumentException(ErrorMessages.GOODTYPE_NOT_ALLOWED_IN_MAP + type);
        }
        Goods current = slot.get(type);
        slot.put(type, new Goods(type, 0));
        return current;
    }

    private void store(EnumMap<GoodsType, Goods> slot, Goods goods) {
        if (!slot.containsKey(goods.getType())) {
            throw new IllegalArgumentException(ErrorMessages.GOODTYPE_NOT_ALLOWED_IN_MAP + goods.getType());
        }
        slot.put(goods.getType(), goods);
    }
}
