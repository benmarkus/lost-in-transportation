package com.lostintransportation.model.vehicles.statemachine;

import com.lostintransportation.controller.interfaces.VehicleMovementContext;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Encapsulates the behaviour of a single vehicle state.
 * Each implementation handles one tick for a vehicle and returns the next state.
 */
public interface VehicleState
{
    VehicleState advance(Vehicle vehicle, VehicleMovementContext context);
    String name();
}
