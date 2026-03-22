package com.lostintransportation.model.vehicles;

import com.lostintransportation.model.Vehicle;
import com.lostintransportation.config.GameSettings;

public class Truck extends Vehicle {
    public Truck() {
        super(GameSettings.TRUCK_MAINTENANCE_COST, GameSettings.TRUCK_PURCHASE_PRICE);
    }

    @Override
    public String getType() {
        return "Truck";
    }
}
