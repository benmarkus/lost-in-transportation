package com.lostintransportation.commands.handlers;

import com.lostintransportation.commands.BuyMeatTruckCommand;
import com.lostintransportation.commands.interfaces.CommandHandler;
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
        return playerController.purchase(new MeatTruck());
    }
}
