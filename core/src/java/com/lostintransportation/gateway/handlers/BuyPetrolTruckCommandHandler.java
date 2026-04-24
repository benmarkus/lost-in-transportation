package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyPetrolTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.PetrolTruck;

public class BuyPetrolTruckCommandHandler implements CommandHandler<BuyPetrolTruckCommand>
{
    private final PlayerController playerController;

    public BuyPetrolTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyPetrolTruckCommand command) {
        try {
            return playerController.purchase(new PetrolTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
