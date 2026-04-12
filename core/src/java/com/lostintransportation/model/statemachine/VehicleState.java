package com.lostintransportation.model.statemachine;

import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.VehicleMovementContext;

/**
 * Encapsulates the behaviour of a single vehicle state.
 * Each implementation handles one tick for a vehicle and returns the next state.
 */
public interface VehicleState
{
    VehicleState tick(Vehicle vehicle, VehicleMovementContext context);
    String name();
}
