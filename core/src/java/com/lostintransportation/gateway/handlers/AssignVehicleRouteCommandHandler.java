package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.AssignVehicleRouteCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.interfaces.CommandResult;

public class AssignVehicleRouteCommandHandler implements CommandHandler<AssignVehicleRouteCommand>
{
    private final GridController gridController;
    private final Grid grid;

    public AssignVehicleRouteCommandHandler(GridController gridController, Grid grid) {
        this.gridController = gridController;
        this.grid = grid;
    }

    @Override
    public CommandResult handle(AssignVehicleRouteCommand command) {
        try {
            if (command.vehicle() == null || command.stations() == null) {
                return new CommandResult.Failure(ErrorMessages.INVALID_ROUTE_ASSIGNMENT);
            }

            if (command.stations().size() < 2) {
                return new CommandResult.Failure(ErrorMessages.NOT_ENOUGH_STATIONS_IN_ROUTE);
            }

            if (!gridController.areStationsReachableBy(grid, command.vehicle(), command.stations())) {
                return new CommandResult.Failure(ErrorMessages.ROUTE_INCOMPLETABLE_BY_VEHICLE);
            }

            Route route = new Route(command.stations());
            route.closeWithReturnPath();
            command.vehicle().assignRoute(route);
            return new CommandResult.Success();
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
