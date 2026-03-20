package com.lostintransportation.controller.commands;

import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.Command;

public record DemolishRoadCommand(Tile tile, GameManager gameManager) implements Command {
    @Override
    public void execute(){
        gameManager.demolishRoad(tile);
    }
}
