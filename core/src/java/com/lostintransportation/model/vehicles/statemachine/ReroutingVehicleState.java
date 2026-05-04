package com.lostintransportation.model.vehicles.statemachine;

import java.io.Serializable;
import java.util.List;

import com.lostintransportation.controller.interfaces.VehicleMovementContext;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.structures.Structure;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Rerouting state. Entered when a new route is assigned to a vehicle that is
 * already active. Discards any carried cargo, activates the pending route, and
 * navigates to the first station of the new route without loading or unloading.
 * Transitions to {@link TravelingVehicleState} once a path is found, or stays
 * in this state until the first station tile becomes reachable.
 */
public final class ReroutingVehicleState implements VehicleState, Serializable
{

    @Override
    public VehicleState advance(Vehicle vehicle, VehicleMovementContext context) {
        vehicle.discardCargo();
        vehicle.activatePendingRoute();

        List<Station> stations = vehicle.getRoute().getStations();
        Station first = stations.get(0);
        Tile firstTile = context.getTileForStation(first);

        if(firstTile == null) return this;

        if(firstTile.equals(vehicle.getCurrentTile())){
            vehicle.setRouteIndex(0);
            if(firstTile.getStructure() instanceof Road road){
                road.enter(firstTile, firstTile, vehicle);
            }
            return new LoadingVehicleState();
        }

        List<Tile> path = context.findPath(vehicle.getCurrentTile(), firstTile, vehicle);
        if(path.isEmpty()) return this;

        Tile currentTile = vehicle.getCurrentTile();
        Road currentRoad = getRoad(currentTile);
        if(currentRoad != null){
           List<Tile> oldPath = vehicle.getCurrentPath();
           int oldIndex = vehicle.getPathIndex();
           if(oldPath != null && oldIndex > 0){
               Tile arrivedFrom = oldPath.get(oldIndex - 1);
               currentRoad.leave(arrivedFrom, currentTile, vehicle);
           }
        }

        vehicle.setRouteIndex(0);
        vehicle.setCurrentPath(path);
        vehicle.setPathIndex(0);
        return new TravelingVehicleState();
    }

    @Override
    public String name() { return "REROUTING"; }

    private Road getRoad(Tile tile){
        Structure structure = tile.getStructure();
        if(structure instanceof Road road) return road;
        if(structure instanceof City city) return city.getRoadForTile(tile);
        return null;
    }
}
