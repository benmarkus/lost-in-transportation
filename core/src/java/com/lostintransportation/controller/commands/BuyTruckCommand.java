package com.lostintransportation.controller.commands;

import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.Truck;

/**
 * Command that purchases a truck for the player.
 *
 * @param gameManager game manager used to execute the purchase
 */
public record BuyTruckCommand(GameManager gameManager) implements Command 
{
    @Override
    public CommandResult execute() {
        return gameManager.getPlayerController().purchase(new Truck())
            ? new CommandResult.Success()
            : new CommandResult.Failure("Not enough capital to buy a truck");
    }
}
