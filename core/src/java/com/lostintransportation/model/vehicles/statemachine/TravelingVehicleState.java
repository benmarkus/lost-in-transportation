package com.lostintransportation.model.vehicles.statemachine;

import java.io.Serializable;
import java.util.List;

import com.lostintransportation.controller.interfaces.VehicleMovementContext;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Structure;
import com.lostintransportation.model.vehicles.Vehicle;

/**
 * Moving state. Advances the vehicle along its precomputed path by
 * {@code speed} units per tick. Transitions to {@link LoadingVehicleState}
 * when the destination tile is reached.
 */
public final class TravelingVehicleState implements VehicleState, Serializable
{
    @Override
    public VehicleState advance(Vehicle vehicle, VehicleMovementContext context) {
        List<Tile> path = vehicle.getCurrentPath();
        int speed = vehicle.getSpeed().getValue();

        for(int i = 0; i < speed; i++){
            int currentIndex = vehicle.getPathIndex();

            if(currentIndex >= path.size() - 1){
                return new LoadingVehicleState();
            }

            Tile currentTile = path.get(currentIndex);
            Tile nextTile = path.get(currentIndex + 1);
            Road nextRoad = getRoad(nextTile);

            if(nextRoad.canAcceptVehicle(currentTile, nextTile, vehicle)){
                vacateCurrentTile(vehicle, path, currentIndex);
                nextRoad.enter(currentTile, nextTile, vehicle);
                vehicle.setCurrentTile(nextTile);
                vehicle.setPathIndex(currentIndex + 1);

                if(vehicle.getPathIndex() >= path.size() - 1){
                    return new LoadingVehicleState();
                }
            } else{
                nextRoad.enterQueue(vehicle);
                break;
            }
        }

        return this;
    }

    @Override
    public String name() { return "TRAVELING"; }

    private Road getRoad(Tile tile){
        Structure structure = tile.getStructure();
        if(structure instanceof Road road) return road;
        if(structure instanceof City city) return city.getRoadForTile(tile);
        return null;
    }

    private void vacateCurrentTile(Vehicle vehicle, List<Tile> path, int currentIndex) {
        if (currentIndex == 0) return;
        Tile currentTile = path.get(currentIndex);
        Road currentRoad = getRoad(currentTile);
        if (currentRoad == null) return;
        Tile arrivedFrom = path.get(currentIndex - 1);
        currentRoad.leave(arrivedFrom, currentTile, vehicle);
    }
}
