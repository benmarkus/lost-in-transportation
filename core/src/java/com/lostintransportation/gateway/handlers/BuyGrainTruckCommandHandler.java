package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyGrainTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.GrainTruck;

public class BuyGrainTruckCommandHandler implements CommandHandler<BuyGrainTruckCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyGrainTruckCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyGrainTruckCommand command) {
        try {
            return playerController.purchase(player, new GrainTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
