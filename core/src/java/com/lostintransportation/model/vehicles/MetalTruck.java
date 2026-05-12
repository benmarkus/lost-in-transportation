package com.lostintransportation.model.vehicles;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.types.MoneyAmount;
import java.util.Set;

public class MetalTruck extends Truck {
  public MetalTruck() {
    super(
        GameSettings.METAL_TRUCK_BASE_MAINTENANCE_COST,
        GameSettings.METAL_TRUCK_PURCHASE_PRICE,
        Set.of(GoodsType.METAL));
  }

  @Override
  public MoneyAmount getPurchasePrice() {
    return GameSettings.METAL_TRUCK_PURCHASE_PRICE;
  }

  @Override
  public MoneyAmount getUpgradeCost() {
    return GameSettings.METAL_TRUCK_UPGRADE_COST;
  }

  @Override
  public String getType() {
    return "Metal Truck";
  }
}
