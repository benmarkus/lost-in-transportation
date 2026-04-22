package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.UpgradeVehicleCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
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
        try {
            if (command.vehicle() == null) {
                return new CommandResult.Failure(ErrorMessages.NO_VEHICLE_SELECTED);
            }
            return playerController.upgradeVehicle(command.vehicle());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
