package com.lostintransportation.model.vehicles;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.types.MoneyAmount;
import java.util.Set;

public class MeatTruck extends Truck {
  public MeatTruck() {
    super(
        GameSettings.MEAT_TRUCK_BASE_MAINTENANCE_COST,
        GameSettings.MEAT_TRUCK_PURCHASE_PRICE,
        Set.of(GoodsType.MEAT));
  }

  @Override
  public MoneyAmount getPurchasePrice() {
    return GameSettings.MEAT_TRUCK_PURCHASE_PRICE;
  }

  @Override
  public MoneyAmount getUpgradeCost() {
    return GameSettings.MEAT_TRUCK_UPGRADE_COST;
  }

  @Override
  public String getType() {
    return "Meat Truck";
  }
}
