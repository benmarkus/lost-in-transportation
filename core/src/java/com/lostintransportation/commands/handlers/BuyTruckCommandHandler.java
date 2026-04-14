package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuyTruckCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.vehicles.Truck;
import com.lostintransportation.model.interfaces.CommandResult;

public class BuyTruckCommandHandler implements CommandHandler<BuyTruckCommand>
{
    private final PlayerController playerController;

    public BuyTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyTruckCommand command) {
        try {
            return playerController.purchase(new Truck());
        } catch (Exception e) {
            return new CommandResult.Failure("Unexpected error: " + e.getMessage());
        }
    }
}
