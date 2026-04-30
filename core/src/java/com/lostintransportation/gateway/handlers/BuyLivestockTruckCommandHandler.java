package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyLivestockTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.LivestockTruck;

public class BuyLivestockTruckCommandHandler implements CommandHandler<BuyLivestockTruckCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyLivestockTruckCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyLivestockTruckCommand command) {
        try {
            return playerController.purchase(player, new LivestockTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
