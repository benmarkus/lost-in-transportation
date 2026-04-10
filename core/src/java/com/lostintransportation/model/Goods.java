package com.lostintransportation.model;

import java.io.Serializable;

import com.lostintransportation.model.enums.GoodsType;

public class Goods implements Serializable
{
    private final GoodsType type;
    private final int       amount;

    public Goods(GoodsType type, int amount) {
        this.type = type;
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    public GoodsType getType() {
        return type;
    }

    public int getBaseValue() {
        return amount * type.baseValue();
    }
}
