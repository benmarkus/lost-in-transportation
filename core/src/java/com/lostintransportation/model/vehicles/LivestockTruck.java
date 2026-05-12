package com.lostintransportation.model.vehicles;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.types.MoneyAmount;
import java.util.Set;

public class LivestockTruck extends Truck {
  public LivestockTruck() {
    super(
        GameSettings.LIVESTOCK_TRUCK_BASE_MAINTENANCE_COST,
        GameSettings.LIVESTOCK_TRUCK_PURCHASE_PRICE,
        Set.of(GoodsType.LIVESTOCK));
  }

  @Override
  public MoneyAmount getPurchasePrice() {
    return GameSettings.LIVESTOCK_TRUCK_PURCHASE_PRICE;
  }

  @Override
  public MoneyAmount getUpgradeCost() {
    return GameSettings.LIVESTOCK_TRUCK_UPGRADE_COST;
  }

  @Override
  public String getType() {
    return "Livestock Truck";
  }
}
