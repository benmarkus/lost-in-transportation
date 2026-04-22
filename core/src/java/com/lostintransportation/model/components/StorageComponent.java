package com.lostintransportation.model.components;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;

public class StorageComponent implements Serializable
{
    private final EnumMap<GoodsType, Goods> slots;
    private int capacity;

    public StorageComponent(Set<GoodsType> allowedTypes, int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.capacity = capacity;
        slots = new EnumMap<>(GoodsType.class);
        for (GoodsType type : allowedTypes) {
            slots.put(type, new Goods(type, 0));
        }
    }

    public void store(Goods goods) {
        if (!slots.containsKey(goods.getType())) {
            throw new IllegalArgumentException(ErrorMessages.GOODTYPE_NOT_ALLOWED_IN_MAP + goods.getType());
        }
        Goods current = slots.get(goods.getType());
        int newAmount = Math.min(current.getAmount() + goods.getAmount(), capacity);
        slots.put(goods.getType(), new Goods(goods.getType(), newAmount));
    }

    public void store(List<Goods> goodsList) {
        for (Goods goods : goodsList) {
            store(goods);
        }
    }

    public Goods take(GoodsType type) {
        if (!slots.containsKey(type)) {
            throw new IllegalArgumentException(ErrorMessages.GOODTYPE_NOT_ALLOWED_IN_MAP + type);
        }
        Goods current = slots.get(type);
        slots.put(type, new Goods(type, 0));
        return current;
    }

    public Goods take(GoodsType type, int maxAmount) {
        if (!slots.containsKey(type)) {
            throw new IllegalArgumentException(ErrorMessages.GOODTYPE_NOT_ALLOWED_IN_MAP + type);
        }
        Goods current = slots.get(type);
        int toTake = Math.min(current.getAmount(), maxAmount);
        slots.put(type, new Goods(type, current.getAmount() - toTake));
        return new Goods(type, toTake);
    }

    public List<Goods> takeAll() {
        List<Goods> taken = new ArrayList<>(slots.values());
        slots.replaceAll((type, goods) -> new Goods(type, 0));
        return taken;
    }

    public boolean hasAny() {
        return slots.values().stream().anyMatch(g -> g.getAmount() > 0);
    }

    public int remaining(GoodsType type) {
        if (!slots.containsKey(type)) {
            throw new IllegalArgumentException(ErrorMessages.GOODTYPE_NOT_ALLOWED_IN_MAP + type);
        }
        return capacity - slots.get(type).getAmount();
    }

    public int getCapacity() { return capacity; }

    public void setCapacity(int newCapacity) {
        if (newCapacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.capacity = newCapacity;
    }

    public void grow(float factor) {
        if (factor <= 0f) throw new IllegalArgumentException("Growth factor must be positive");
        this.capacity = Math.max(1, (int)(this.capacity * factor));
    }

    public Map<GoodsType, Goods> view() {
        return Collections.unmodifiableMap(slots);
    }

    public Set<GoodsType> allowedTypes() {
        return Collections.unmodifiableSet(slots.keySet());
    }
}
