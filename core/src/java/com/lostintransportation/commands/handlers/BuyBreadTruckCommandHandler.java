package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuyBreadTruckCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.BreadTruck;

public class BuyBreadTruckCommandHandler implements CommandHandler<BuyBreadTruckCommand>
{
    private final PlayerController playerController;

    public BuyBreadTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyBreadTruckCommand command) {
        try {
            return playerController.purchase(new BreadTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
