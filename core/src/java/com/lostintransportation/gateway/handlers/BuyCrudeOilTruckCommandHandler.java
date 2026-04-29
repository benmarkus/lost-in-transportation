package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyCrudeOilTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.CrudeOilTruck;

public class BuyCrudeOilTruckCommandHandler implements CommandHandler<BuyCrudeOilTruckCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyCrudeOilTruckCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyCrudeOilTruckCommand command) {
        try {
            return playerController.purchase(player, new CrudeOilTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
