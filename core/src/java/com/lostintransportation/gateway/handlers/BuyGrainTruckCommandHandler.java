package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyGrainTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.GrainTruck;

public class BuyGrainTruckCommandHandler implements CommandHandler<BuyGrainTruckCommand>
{
    private final PlayerController playerController;

    public BuyGrainTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyGrainTruckCommand command) {
        try {
            return playerController.purchase(new GrainTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
