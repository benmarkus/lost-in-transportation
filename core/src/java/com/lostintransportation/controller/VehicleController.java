package com.lostintransportation.controller;

import java.util.List;

import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Vehicle;
import com.lostintransportation.model.vehicles.statemachine.VehicleState;
import com.lostintransportation.utils.pathfinder.PathFinder;

/**
 * Drives the vehicle state machine each tick.
 * Implements {@link VehicleMovementContext} so state handlers can query
 * tile positions and paths without a direct dependency on GridController.
 */
public class VehicleController implements VehicleMovementContext
{
    private final Grid grid;

    public VehicleController(Grid grid) {
        this.grid = grid;
    }

    public void tickVehicles(List<Vehicle> vehicles) {
        for (Vehicle vehicle : vehicles) {
            VehicleState next = vehicle.getState().tick(vehicle, this);
            vehicle.setState(next);
        }
    }

    @Override
    public Tile getTileForStation(Station station) {
        return grid.getTileForStation(station);
    }

    @Override
    public List<Tile> findPath(Tile from, Tile to, Vehicle vehicle) {
        return PathFinder.findPath(grid, from, to, vehicle);
    }
}
