package com.lostintransportation.model.statemachine;

import java.io.Serializable;
import java.util.List;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.VehicleMovementContext;
import com.lostintransportation.model.structures.Station;

/**
 * At-station state. Serves the current station (load + unload), then computes
 * the path to the next station and transitions to {@link TravelingVehicleState}.
 * If the next station tile is identical to the current tile (route wrap-around),
 * stays in LOADING for one more tick to avoid a trivial zero-length trip.
 */
public final class LoadingVehicleState implements VehicleState, Serializable
{
    @Override
    public VehicleState tick(Vehicle vehicle, VehicleMovementContext context) {
        List<Station> stations = vehicle.getRoute().getStations();
        int routeIndex = vehicle.getRouteIndex();

        Station current = stations.get(routeIndex);
        current.handleIncomingVehicle(vehicle);
        current.serveVehicle();
        current.handleOutgoingVehicle();

        int nextIndex = (routeIndex + 1) % stations.size();

        if (nextIndex == 0 && vehicle.hasPendingRoute()) {
            vehicle.activatePendingRoute();
            stations = vehicle.getRoute().getStations();
        }

        vehicle.setRouteIndex(nextIndex);

        Tile nextTile = context.getTileForStation(stations.get(nextIndex));
        if (nextTile == null) return this;

        if (nextTile.equals(vehicle.getCurrentTile())) return this;

        List<Tile> path = context.findPath(vehicle.getCurrentTile(), nextTile, vehicle);
        if (path.isEmpty()) return this;

        vehicle.setCurrentPath(path);
        vehicle.setPathIndex(0);
        return new TravelingVehicleState();
    }

    @Override
    public String name() { return "LOADING"; }
}
