package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyBreadTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.BreadTruck;

public class BuyBreadTruckCommandHandler implements CommandHandler<BuyBreadTruckCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyBreadTruckCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyBreadTruckCommand command) {
        try {
            return playerController.purchase(player, new BreadTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
