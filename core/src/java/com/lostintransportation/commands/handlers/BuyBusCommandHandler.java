package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuyBusCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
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
        return playerController.purchase(new Bus());
    }
}
