package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuyMeatTruckCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.MeatTruck;

public class BuyMeatTruckCommandHandler implements CommandHandler<BuyMeatTruckCommand>
{
    private final PlayerController playerController;

    public BuyMeatTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyMeatTruckCommand command) {
        try {
            return playerController.purchase(new MeatTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
