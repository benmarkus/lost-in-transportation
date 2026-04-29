package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.UpgradeVehicleCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;

public class UpgradeVehicleCommandHandler implements CommandHandler<UpgradeVehicleCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public UpgradeVehicleCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(UpgradeVehicleCommand command) {
        try {
            if (command.vehicle() == null) {
                return new CommandResult.Failure(ErrorMessages.NO_VEHICLE_SELECTED);
            }
            return playerController.upgradeVehicle(player, command.vehicle());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
