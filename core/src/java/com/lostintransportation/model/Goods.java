package com.lostintransportation.model;

import com.lostintransportation.model.enums.GoodsType;
import java.io.Serializable;

public class Goods implements Serializable {
  private final GoodsType type;
  private final int amount;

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
