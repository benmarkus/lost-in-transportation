package com.lostintransportation.controller.commands;

import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;

/**
 * Command that upgrades an owned vehicle.
 *
 * @param vehicle the target vehicle to upgrade
 * @param playerController the player controller used to execute the upgrade
 */
public record UpgradeVehicleCommand(Vehicle vehicle, PlayerController playerController) implements Command {
    @Override
    public CommandResult execute() {
        return playerController.upgradeVehicle(vehicle)
            ? new CommandResult.Success()
            : new CommandResult.Failure("Not enough capital to upgrade vehicle");
    }
}
