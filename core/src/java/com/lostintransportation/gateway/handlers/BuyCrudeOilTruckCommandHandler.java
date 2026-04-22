package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyCrudeOilTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.CrudeOilTruck;

public class BuyCrudeOilTruckCommandHandler implements CommandHandler<BuyCrudeOilTruckCommand>
{
    private final PlayerController playerController;

    public BuyCrudeOilTruckCommandHandler(PlayerController playerController) {
        this.playerController = playerController;
    }

    @Override
    public CommandResult handle(BuyCrudeOilTruckCommand command) {
        try {
            return playerController.purchase(new CrudeOilTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
