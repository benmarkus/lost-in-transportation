package com.lostintransportation.model.vehicles;

import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.enums.GoodsType;

import java.util.Set;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.TraversalType;

/**
 * Vehicle implementation for trucks.
 */
public class Truck extends Vehicle {
    /**
     * Creates a truck with cost values from {@link GameSettings}.
     */
    public Truck() {
        super(GameSettings.TRUCK_MAINTENANCE_COST, GameSettings.TRUCK_PURCHASE_PRICE, TraversalType.ROAD,
                    Set.of(GoodsType.ORE, GoodsType.CRUDE_OIL, GoodsType.GRAIN, GoodsType.LIVESTOCK,
                    GoodsType.METAL, GoodsType.PETROL, GoodsType.BREAD, GoodsType.MEAT));
    }

    /**
     * Returns the display type name.
     *
     * @return {@code "Truck"}
     */
    @Override
    public String getType() {
        return "Truck";
    }
}
