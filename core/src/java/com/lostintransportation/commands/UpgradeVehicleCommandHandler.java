package com.lostintransportation.commands;

import com.lostintransportation.commands.handlers.CommandHandler;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;

public class UpgradeVehicleCommandHandler implements CommandHandler<UpgradeVehicleCommand>
{
    private final PlayerController playerController;

    public UpgradeVehicleCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(UpgradeVehicleCommand command) {
        if (command.vehicle() == null) {
            return new CommandResult.Failure("No vehicle selected");
        }
        return playerController.upgradeVehicle(command.vehicle());
    }
}
