package com.lostintransportation.model.vehicles;

import com.lostintransportation.model.Vehicle;
import com.lostintransportation.config.GameSettings;

public class Bus extends Vehicle {
    public Bus() {
        super(GameSettings.BUS_MAINTENANCE_COST, GameSettings.BUS_PURCHASE_PRICE);
    }

    @Override
    public String getType() {
        return "Bus";
    }
}
