package com.lostintransportation.controller.commands;

import com.lostintransportation.model.Route;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.structures.Station;

import java.util.List;

/**
 * Command that assigns a route to a vehicle.
 */
public record AssignVehicleRouteCommand(Vehicle vehicle, List<Station> stations) implements Command {
    @Override
    public CommandResult execute() {
        if (vehicle == null || stations == null || stations.isEmpty()) {
            return new CommandResult.Failure("Invalid route assignment");
        }

        Route route = new Route(stations);
        route.closeWithReturnPath();
        vehicle.assignRoute(route);
        return new CommandResult.Success();
    }
}
