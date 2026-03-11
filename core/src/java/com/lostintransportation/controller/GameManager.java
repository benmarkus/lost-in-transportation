package com.lostintransportation.controller;

import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.services.GameTickScheduler;
import com.lostintransportation.model.Player;
import com.lostintransportation.controller.PlayerController;

public class GameManager 
{
    private GameSpeed gameSpeed;
    private GameTickScheduler gameTickScheduler = new GameTickScheduler(this);
    private PlayerController playerController;

    public GameManager() {
        this.gameSpeed = GameSpeed.PAUSED;
        Player player = new Player("CICA");
        this.playerController = new PlayerController(player);
    }

    public boolean tick() {
        return true;
    }

    public GameSpeed getGameSpeed() {
        return this.gameSpeed;
    }

    public PlayerController getPlayerController() {
        return this.playerController;
    }
    public Player getPlayer() {
        return playerController.getPlayer();
    }
}
