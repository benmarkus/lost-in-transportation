package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyMetalTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.MetalTruck;

public class BuyMetalTruckCommandHandler implements CommandHandler<BuyMetalTruckCommand>
{
    private final PlayerController playerController;

    public BuyMetalTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyMetalTruckCommand command) {
        try {
            return playerController.purchase(new MetalTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
