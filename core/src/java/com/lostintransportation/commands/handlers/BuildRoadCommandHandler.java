package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuildRoadCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.interfaces.CommandResult;

public class BuildRoadCommandHandler implements CommandHandler<BuildRoadCommand>
{
    private final GridController gridController;
    private final PlayerController playerController;

    public BuildRoadCommandHandler(GridController gridController, PlayerController playerController) {
        this.gridController = gridController;
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuildRoadCommand command) {
        try {
            if (command.tile() == null) {
                return new CommandResult.Failure("Cannot place road here");
            }

            if (!playerController.canAfford(Road.price())) {
                return new CommandResult.Failure("Not enough capital to build a road");
            }

            Road newRoad = new Road();
            CommandResult placed = gridController.addRoad(command.tile(), newRoad);
            if (placed instanceof CommandResult.Failure) return placed;

            playerController.purchase(newRoad);
            return new CommandResult.Success();
        } catch (Exception e) {
            return new CommandResult.Failure("Unexpected error: " + e.getMessage());
        }
    }
}
