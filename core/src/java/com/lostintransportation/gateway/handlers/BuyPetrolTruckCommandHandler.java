package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuyPetrolTruckCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.vehicles.PetrolTruck;

public class BuyPetrolTruckCommandHandler implements CommandHandler<BuyPetrolTruckCommand>
{
    private final PlayerController playerController;
    private final Player player;

    public BuyPetrolTruckCommandHandler(PlayerController playerController, Player player) {
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuyPetrolTruckCommand command) {
        try {
            return playerController.purchase(player, new PetrolTruck());
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
