package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyBusCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.vehicles.Bus;
import com.lostintransportation.model.interfaces.CommandResult;

public class BuyBusCommandHandler implements CommandHandler<BuyBusCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyBusCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyBusCommand command) {
        try {
            return playerController.purchase(player, new Bus());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
