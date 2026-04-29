package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyOreTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.OreTruck;

public class BuyOreTruckCommandHandler implements CommandHandler<BuyOreTruckCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyOreTruckCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyOreTruckCommand command) {
        try {
            return playerController.purchase(player, new OreTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
