package com.lostintransportation.controller;

import java.util.List;

import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.VehicleMovementContext;
import com.lostintransportation.model.statemachine.VehicleState;
import com.lostintransportation.model.structures.Station;

/**
 * Drives the vehicle state machine each tick.
 * Implements {@link VehicleMovementContext} so state handlers can query
 * tile positions and paths without a direct dependency on GridController.
 */
public class VehicleController implements VehicleMovementContext
{
    private final GridController gridController;

    public VehicleController(GridController gridController) {
        this.gridController = gridController;
    }

    public void tickVehicles(List<Vehicle> vehicles) {
        for (Vehicle vehicle : vehicles) {
            VehicleState next = vehicle.getState().tick(vehicle, this);
            vehicle.setState(next);
        }
    }

    @Override
    public Tile getTileForStation(Station station) {
        return gridController.getTileForStation(station);
    }

    @Override
    public List<Tile> findPath(Tile from, Tile to, Vehicle vehicle) {
        return gridController.findPathFor(vehicle, from, to);
    }
}
