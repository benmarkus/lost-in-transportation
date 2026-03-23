package com.lostintransportation.controller.commands;

import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Command;

/**
 * Command that places a station on the given tile
 *
 * @param tile the tile to place the station on
 * @param gameManager the gamemanager used to execute the placement
 */
public record BuildStationCommand(Tile tile, GameManager gameManager) implements Command {
    @Override
    public void execute(){
        gameManager.placeStation(tile);
    }
}
