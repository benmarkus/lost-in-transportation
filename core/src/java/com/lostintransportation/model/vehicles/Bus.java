package com.lostintransportation.model.vehicles;

import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.enums.GoodsType;

import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.TraversalType;

/**
 * Vehicle implementation for buses.
 */
public class Bus extends Vehicle {
    /**
     * Creates a bus with cost values from {@link GameSettings}.
     */
    public Bus() {
        super(GameSettings.BUS_MAINTENANCE_COST_L1, GameSettings.BUS_PURCHASE_PRICE, TraversalType.ROAD, Set.of(GoodsType.PERSONNEL));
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
        if (level == 2) currentMaintenanceCost = GameSettings.BUS_MAINTENANCE_COST_L2;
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
