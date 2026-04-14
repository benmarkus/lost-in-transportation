package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuildStationCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.interfaces.CommandResult;

public class BuildStationCommandHandler implements CommandHandler<BuildStationCommand>
{
    private final GridController gridController;
    private final PlayerController playerController;

    public BuildStationCommandHandler(GridController gridController, PlayerController playerController) {
        this.gridController = gridController;
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuildStationCommand command) {
        try {
            if (command.tile() == null) {
                return new CommandResult.Failure("Cannot place station here");
            }

            if (!playerController.canAfford(Station.price())) {
                return new CommandResult.Failure("Not enough capital to build a station");
            }

            if (!command.tile().hasRoad()) {
                return new CommandResult.Failure("Station must be placed on a road");
            }

            if (!gridController.isAdjacentToEconomySite(command.tile())) {
                return new CommandResult.Failure("Station must be adjacent to a city");
            }

            Station newStation = new Station();
            CommandResult placed = gridController.placeStation(newStation, command.tile());
            if (placed instanceof CommandResult.Failure) return placed;

            playerController.purchase(newStation);
            return new CommandResult.Success();
        } catch (Exception e) {
            return new CommandResult.Failure("Unexpected error: " + e.getMessage());
        }
    }
}
