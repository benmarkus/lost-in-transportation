package com.lostintransportation.model.vehicles;

import com.lostintransportation.model.Vehicle;
import com.lostintransportation.config.GameSettings;

/**
 * Vehicle implementation for trucks.
 */
public class Truck extends Vehicle {
    /**
     * Creates a truck with cost values from {@link GameSettings}.
     */
    public Truck() {
        super(GameSettings.TRUCK_MAINTENANCE_COST, GameSettings.TRUCK_PURCHASE_PRICE);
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
