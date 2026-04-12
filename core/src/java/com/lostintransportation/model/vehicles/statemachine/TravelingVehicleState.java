package com.lostintransportation.model.vehicles.statemachine;

import java.io.Serializable;
import java.util.List;

import com.lostintransportation.controller.VehicleMovementContext;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Moving state. Advances the vehicle along its precomputed path by
 * {@code speed} units per tick. Transitions to {@link LoadingVehicleState}
 * when the destination tile is reached.
 */
public final class TravelingVehicleState implements VehicleState, Serializable
{
    @Override
    public VehicleState tick(Vehicle vehicle, VehicleMovementContext context) {
        List<Tile> path = vehicle.getCurrentPath();
        int newIndex = Math.min(vehicle.getPathIndex() + vehicle.getSpeed().getValue(), path.size() - 1);
        vehicle.setPathIndex(newIndex);
        vehicle.setCurrentTile(path.get(newIndex));

        if (newIndex >= path.size() - 1) {
            return new LoadingVehicleState();
        }
        return this;
    }

    @Override
    public String name() { return "TRAVELING"; }
}
