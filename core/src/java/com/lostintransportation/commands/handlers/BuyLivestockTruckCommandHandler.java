package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuyLivestockTruckCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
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
        return playerController.purchase(new LivestockTruck());
    }
}
