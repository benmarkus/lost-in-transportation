package com.lostintransportation.gateway.handlers;

import com.lostintransportation.gateway.commands.BuildRoadCommand;
import com.lostintransportation.gateway.handlers.interfaces.CommandHandler;
import com.lostintransportation.config.ErrorMessages;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.interfaces.CommandResult;

public class BuildRoadCommandHandler implements CommandHandler<BuildRoadCommand>
{
    private final GridController gridController;
    private final PlayerController playerController;
    private final Player player;

    public BuildRoadCommandHandler(GridController gridController, PlayerController playerController, Player player) {
        this.gridController = gridController;
        this.playerController = playerController;
        this.player = player;
    }

    @Override
    public CommandResult handle(BuildRoadCommand command) {
        try {
            if (command.tile() == null) {
                return new CommandResult.Failure(ErrorMessages.CANNOT_PLACE_ROAD);
            }

            boolean onForest = command.tile().getStructure() instanceof Forest;
            MoneyAmount totalCost = onForest
                ? Road.price().multiply(GameSettings.FOREST_ROAD_COST_MULTIPLIER)
                : Road.price();

            if (!playerController.canAfford(player, totalCost)) {
                return new CommandResult.Failure(ErrorMessages.INSUFFICIENT_CAPITAL_FOR_ROAD);
            }

            Road newRoad = new Road();
            CommandResult placed = gridController.addRoad(command.tile(), newRoad);
            if (placed instanceof CommandResult.Failure) return placed;

            playerController.purchase(player, newRoad);
            if (onForest) {
                playerController.chargeExtraCost(player, Road.price().multiply(GameSettings.FOREST_ROAD_COST_MULTIPLIER - 1));
            }
            return new CommandResult.Success();
        } catch (Exception e) {
            return new CommandResult.Failure(ErrorMessages.GENERAL_ERROR);
        }
    }
}
