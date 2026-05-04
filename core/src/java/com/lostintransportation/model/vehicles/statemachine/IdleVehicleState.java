package com.lostintransportation.model.vehicles.statemachine;

import java.io.Serializable;

import com.lostintransportation.controller.interfaces.VehicleMovementContext;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Idle state. Waits until the vehicle has a route assigned, then places it at
 * the first station and transitions to {@link LoadingVehicleState}.
 */
public final class IdleVehicleState implements VehicleState, Serializable
{
    @Override
    public VehicleState advance(Vehicle vehicle, VehicleMovementContext context) {
        if(!vehicle.hasRoute() || vehicle.getSpeed().isZero()) return this;

        Station first = vehicle.getRoute().getStations().get(0);
        Tile firstTile = context.getTileForStation(first);
        if(firstTile == null) return this;

        vehicle.setCurrentTile(firstTile);
        vehicle.setRouteIndex(0);

        if(firstTile.getStructure() instanceof Road road){
            road.enter(firstTile, firstTile, vehicle);
        }

        return new LoadingVehicleState();
    }

    @Override
    public String name() { return "IDLE"; }
}
