package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyBusCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.vehicles.Bus;
import com.lostintransportation.model.interfaces.CommandResult;

public class BuyBusCommandHandler implements CommandHandler<BuyBusCommand>
{
    private final PlayerController playerController;

    public BuyBusCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyBusCommand command) {
        try {
            return playerController.purchase(new Bus());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
