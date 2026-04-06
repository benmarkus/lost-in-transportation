package com.lostintransportation.controller.commands;

import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.Bus;

/**
 * Command that purchases a bus for the player.
 *
 * @param gameManager game manager used to execute the purchase
 */
public record BuyBusCommand(GameManager gameManager) implements Command 
{
    @Override
    public CommandResult execute() {
        return gameManager.getPlayerController().purchase(new Bus())
            ? new CommandResult.Success()
            : new CommandResult.Failure("Not enough capital to buy a bus");
    }
}
