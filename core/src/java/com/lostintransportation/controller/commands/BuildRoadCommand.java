package com.lostintransportation.controller.commands;

import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Command;
import com.lostintransportation.model.interfaces.CommandResult;

/**
 * Command that places a road on the given tile
 *
 * @param tile the tile to place the road on
 * @param gameManager the gamemanager used to execute the placement
 */
public record BuildRoadCommand(Tile tile, GameManager gameManager) implements Command 
{
    @Override
    public CommandResult execute(){
        return gameManager.placeRoad(tile)
            ? new CommandResult.Success()
            : new CommandResult.Failure("Could not place road");
    }
}
