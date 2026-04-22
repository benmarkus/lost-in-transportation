package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuyOreTruckCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.OreTruck;

public class BuyOreTruckCommandHandler implements CommandHandler<BuyOreTruckCommand>
{
    private final PlayerController playerController;

    public BuyOreTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyOreTruckCommand command) {
        try {
            return playerController.purchase(new OreTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
