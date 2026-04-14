package com.lostintransportation.model.vehicles;

import com.lostintransportation.model.types.Level;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.enums.GoodsType;

import java.util.Set;

import com.lostintransportation.config.GameSettings;

/**
 * Vehicle implementation for buses.
 */
public class Bus extends Vehicle {
    public Bus() {
        super(GameSettings.BUS_MAINTENANCE_COST_L1, GameSettings.BUS_PURCHASE_PRICE,
              Set.of(GoodsType.PERSONNEL), GameSettings.BUS_BASE_SPEED,
              GameSettings.VEHICLE_STORAGE_CAPACITY_L1);
    }

    public static MoneyAmount price() {
        return GameSettings.BUS_PURCHASE_PRICE;
    }

    public static MoneyAmount maintenanceCost() {
        return GameSettings.BUS_MAINTENANCE_COST_L1;
    }

    @Override
    public MoneyAmount getPurchasePrice() {
        return price();
    }

    @Override
    public MoneyAmount getUpgradeCost() {
        return GameSettings.BUS_UPGRADE_COST;
    }

    @Override
    public void upgrade() {
        super.upgrade();
        if (level.isGreaterThanOrEqualTo(Level.of(2))) {
            currentMaintenanceCost = GameSettings.BUS_MAINTENANCE_COST_L2;
            setStorageCapacity(GameSettings.VEHICLE_STORAGE_CAPACITY_L2);
        }
    }

    /**
     * Returns the display type name.
     *
     * @return {@code "Bus"}
     */
    @Override
    public String getType() {
        return "Bus";
    }
}
