package com.lostintransportation.model.vehicles.statemachine;

import java.io.Serializable;
import java.util.List;

import com.lostintransportation.controller.interfaces.VehicleMovementContext;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * At-station state. Serves the current station (load + unload), then computes
 * the path to the next station and transitions to {@link TravelingVehicleState}.
 * If the next station tile is identical to the current tile (route wrap-around),
 * stays in LOADING for one more tick to avoid a trivial zero-length trip.
 */
public final class LoadingVehicleState implements VehicleState, Serializable
{
    @Override
    public VehicleState advance(Vehicle vehicle, VehicleMovementContext context) {
        List<Station> stations = vehicle.getRoute().getStations();
        int routeIndex = vehicle.getRouteIndex();
        Station currentStation = stations.get(routeIndex);

        currentStation.handleIncomingVehicle(vehicle);
        currentStation.serveVehicle();
        currentStation.handleOutgoingVehicle();

        if(vehicle.hasPendingRoute()){
            return new ReroutingVehicleState();
        }

        int nextIndex = (routeIndex + 1) % stations.size();
        vehicle.setRouteIndex(nextIndex);

        Tile nextTile = context.getTileForStation(stations.get(nextIndex));
        if(nextTile == null) return this;
        if(nextTile.equals(vehicle.getCurrentTile())) return this;

        List<Tile> path = context.findPath(vehicle.getCurrentTile(), nextTile, vehicle);
        if(path.isEmpty()) return this;

        Tile currentTile = vehicle.getCurrentTile();
        if(currentTile.getStructure() instanceof Road road){
            List<Tile> oldPath = vehicle.getCurrentPath();
            int oldIndex = vehicle.getPathIndex();
            Tile arrivedFrom = (oldPath != null && oldIndex > 0) ? oldPath.get(oldIndex - 1) : currentTile;
            road.leave(arrivedFrom, currentTile, vehicle);
        }

        vehicle.setCurrentPath(path);
        vehicle.setPathIndex(0);
        return new TravelingVehicleState();
    }

    @Override
    public String name() { return "LOADING"; }
}
