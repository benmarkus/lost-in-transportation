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
        super(GameSettings.BUS_BASE_MAINTENANCE_COST, GameSettings.BUS_PURCHASE_PRICE,
            Set.of(GoodsType.PERSONNEL), GameSettings.BUS_BASE_SPEED, GameSettings.VEHICLE_BASE_CAPACITY);
    }

    public static MoneyAmount price() {
        return GameSettings.BUS_PURCHASE_PRICE;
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
            setMaintenanceCost(currentMaintenanceCost.multiply(GameSettings.BUS_MAINTENANCE_COST_INCREMENT_FACTOR));
            setStorageCapacity((int) (getStorageCapacity() * GameSettings.VEHICLE_STORAGE_CAPACITY_FACTOR));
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
