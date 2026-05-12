package com.lostintransportation.model.vehicles;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.types.Level;
import com.lostintransportation.model.types.MoneyAmount;
import java.util.Set;

public abstract class Truck extends Vehicle {
  protected Truck(
      MoneyAmount maintenanceCost, MoneyAmount purchaseCost, Set<GoodsType> allowedTypes) {
    super(
        maintenanceCost,
        purchaseCost,
        allowedTypes,
        GameSettings.TRUCK_BASE_SPEED,
        GameSettings.VEHICLE_BASE_CAPACITY);
  }

  @Override
  public void upgrade() {
    super.upgrade();
    if (level.isGreaterThanOrEqualTo(Level.of(2))) {
      setMaintenanceCost(
          currentMaintenanceCost.multiply(GameSettings.TRUCK_MAINTENANCE_COST_INCREMENT_FACTOR));
      setStorageCapacity(
          (int) (getStorageCapacity() * GameSettings.VEHICLE_STORAGE_CAPACITY_FACTOR));
    }
  }
}
