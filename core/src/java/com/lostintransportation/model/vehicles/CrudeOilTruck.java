package com.lostintransportation.model.vehicles;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.types.MoneyAmount;
import java.util.Set;

public class CrudeOilTruck extends Truck {
  public CrudeOilTruck() {
    super(
        GameSettings.CRUDE_OIL_TRUCK_BASE_MAINTENANCE_COST,
        GameSettings.CRUDE_OIL_TRUCK_PURCHASE_PRICE,
        Set.of(GoodsType.CRUDE_OIL));
  }

  @Override
  public MoneyAmount getPurchasePrice() {
    return GameSettings.CRUDE_OIL_TRUCK_PURCHASE_PRICE;
  }

  @Override
  public MoneyAmount getUpgradeCost() {
    return GameSettings.CRUDE_OIL_TRUCK_UPGRADE_COST;
  }

  @Override
  public String getType() {
    return "Crude Oil Truck";
  }
}
