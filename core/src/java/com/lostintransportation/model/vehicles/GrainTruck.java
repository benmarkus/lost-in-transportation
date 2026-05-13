package com.lostintransportation.model.vehicles;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.types.MoneyAmount;
import java.util.Set;

public class GrainTruck extends Truck {
  public GrainTruck() {
    super(
        GameSettings.GRAIN_TRUCK_BASE_MAINTENANCE_COST,
        GameSettings.GRAIN_TRUCK_PURCHASE_PRICE,
        Set.of(GoodsType.GRAIN));
  }

  @Override
  public MoneyAmount getPurchasePrice() {
    return GameSettings.GRAIN_TRUCK_PURCHASE_PRICE;
  }

  @Override
  public MoneyAmount getUpgradeCost() {
    return GameSettings.GRAIN_TRUCK_UPGRADE_COST;
  }

  @Override
  public String getType() {
    return "Grain Truck";
  }
}
