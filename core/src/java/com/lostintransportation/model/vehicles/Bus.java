package com.lostintransportation.model.vehicles;

import com.lostintransportation.model.Vehicle;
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
        super(GameSettings.BUS_MAINTENANCE_COST, GameSettings.BUS_PURCHASE_PRICE, TraversalType.ROAD, Set.of(GoodsType.PERSONNEL));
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
