package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyMeatTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.MeatTruck;

public class BuyMeatTruckCommandHandler implements CommandHandler<BuyMeatTruckCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyMeatTruckCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyMeatTruckCommand command) {
        try {
            return playerController.purchase(player, new MeatTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
