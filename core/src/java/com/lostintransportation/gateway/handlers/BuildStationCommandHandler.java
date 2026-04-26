package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuildStationCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.interfaces.CommandResult;

public class BuildStationCommandHandler implements CommandHandler<BuildStationCommand>
{
    private final GridController gridController;
    private final Grid grid;
    private final PlayerController playerController;

    public BuildStationCommandHandler(GridController gridController, Grid grid, PlayerController playerController) {
        this.gridController = gridController;
        this.grid = grid;
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuildStationCommand command) {
        try {
            if (command.tile() == null) {
                return new CommandResult.Failure(ErrorMessages.CANNOT_PLACE_STATION);
            }

            if (!playerController.canAfford(Station.price())) {
                return new CommandResult.Failure(ErrorMessages.INSUFFICIENT_CAPITAL_FOR_STATION);
            }

            if (!command.tile().hasRoad()) {
                return new CommandResult.Failure(ErrorMessages.STATION_REQUIRES_ROAD);
            }

            if (!gridController.isAdjacentToEconomySite(grid, command.tile())) {
                return new CommandResult.Failure(ErrorMessages.STATION_NOT_ADJACENT_TO_CITY);
            }

            Station newStation = new Station();
            CommandResult placed = gridController.placeStation(grid, newStation, command.tile());
            if (placed instanceof CommandResult.Failure) return placed;

            playerController.purchase(newStation);
            return new CommandResult.Success();
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
