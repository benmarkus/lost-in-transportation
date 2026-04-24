package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyLivestockTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.LivestockTruck;

public class BuyLivestockTruckCommandHandler implements CommandHandler<BuyLivestockTruckCommand>
{
    private final PlayerController playerController;

    public BuyLivestockTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyLivestockTruckCommand command) {
        try {
            return playerController.purchase(new LivestockTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
