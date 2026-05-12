package com.lostintransportation.model.vehicles;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.types.MoneyAmount;
import java.util.Set;

public class PetrolTruck extends Truck {
  public PetrolTruck() {
    super(
        GameSettings.PETROL_TRUCK_BASE_MAINTENANCE_COST,
        GameSettings.PETROL_TRUCK_PURCHASE_PRICE,
        Set.of(GoodsType.PETROL));
  }

  @Override
  public MoneyAmount getPurchasePrice() {
    return GameSettings.PETROL_TRUCK_PURCHASE_PRICE;
  }

  @Override
  public MoneyAmount getUpgradeCost() {
    return GameSettings.PETROL_TRUCK_UPGRADE_COST;
  }

  @Override
  public String getType() {
    return "Petrol Truck";
  }
}
