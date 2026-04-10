package com.lostintransportation.model.vehicles;

import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.config.GameSettings;

/**
 * Vehicle implementation for trucks.
 */
public class Truck extends Vehicle
{
    /**
     * Creates a truck with cost values from {@link GameSettings}.
     */
    public Truck() {
        super(GameSettings.TRUCK_MAINTENANCE_COST_L1, GameSettings.TRUCK_PURCHASE_PRICE);
    }

    public static MoneyAmount price() {
        return GameSettings.TRUCK_PURCHASE_PRICE;
    }

    public static MoneyAmount maintenanceCost() {
        return GameSettings.TRUCK_MAINTENANCE_COST_L1;
    }

    @Override
    public MoneyAmount getPurchasePrice() {
        return price();
    }

    @Override
    public MoneyAmount getUpgradeCost() {
        return GameSettings.TRUCK_UPGRADE_COST;
    }

    @Override
    public void upgrade() {
        super.upgrade();
        if (level == 2) currentMaintenanceCost = GameSettings.TRUCK_MAINTENANCE_COST_L2;
    }

    @Override
    public String getType() {
        return "Truck";
    }
}
