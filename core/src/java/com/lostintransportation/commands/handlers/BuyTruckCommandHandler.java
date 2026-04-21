package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuyTruckCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.vehicles.OreTruck;
import com.lostintransportation.model.interfaces.CommandResult;

public class BuyTruckCommandHandler implements CommandHandler<BuyTruckCommand>
{
    private final PlayerController playerController;

    public BuyTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyTruckCommand command) {
        return playerController.purchase(new OreTruck());
    }
}
