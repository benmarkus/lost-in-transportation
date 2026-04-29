package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyMetalTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.MetalTruck;

public class BuyMetalTruckCommandHandler implements CommandHandler<BuyMetalTruckCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyMetalTruckCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyMetalTruckCommand command) {
        try {
            return playerController.purchase(player, new MetalTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
