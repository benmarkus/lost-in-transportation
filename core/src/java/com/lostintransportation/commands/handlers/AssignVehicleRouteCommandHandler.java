package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.AssignVehicleRouteCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.interfaces.CommandResult;

public class AssignVehicleRouteCommandHandler implements CommandHandler<AssignVehicleRouteCommand>
{
    private final GridController gridController;

    public AssignVehicleRouteCommandHandler(GridController gridController) {
        this.gridController = gridController;
    }

    @Override
    public CommandResult handle(AssignVehicleRouteCommand command) {
        try {
            if (command.vehicle() == null || command.stations() == null) {
                return new CommandResult.Failure("Invalid route assignment");
            }

            if (command.stations().size() < 2) {
                return new CommandResult.Failure("A route must contain at least 2 stations");
            }

            if (!gridController.areStationsReachableBy(command.vehicle(), command.stations())) {
                return new CommandResult.Failure("Not all stations are reachable by this vehicle");
            }

            Route route = new Route(command.stations());
            route.closeWithReturnPath();
            command.vehicle().assignRoute(route);
            return new CommandResult.Success();
        } catch (Exception e) {
            return new CommandResult.Failure("Unexpected error: " + e.getMessage());
        }
    }
}
