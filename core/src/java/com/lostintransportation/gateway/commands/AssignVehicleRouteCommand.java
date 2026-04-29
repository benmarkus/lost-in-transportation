package com.lostintransportation.gateway.commands;

import com.lostintransportation.gateway.commands.interfaces.Command;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Vehicle;

import java.util.List;

/**
 * Command that assigns a route to a vehicle.
 */
public record AssignVehicleRouteCommand(Vehicle vehicle, List<Station> stations) implements Command {
    public AssignVehicleRouteCommand {
        stations = List.copyOf(stations);
    }
}
