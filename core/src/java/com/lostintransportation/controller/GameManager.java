package com.lostintransportation.controller;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.services.GameTickScheduler;

public class GameManager 
{
    private GameSpeed gameSpeed;
    private GameTickScheduler gameTickScheduler = new GameTickScheduler(this);
    private GameState gameState;
    private Logger logger;

    public GameManager(Logger logger) {
        this.logger    = logger;
        this.gameSpeed = GameSpeed.PAUSED;
    }

    public void startNewGame(Player player, int[][] tileMap) {
        logger.info("New game starting!");
        this.gameState = new GameState(player, tileMap);
        this.gameSpeed = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
    }

    public boolean tick() {
        this.gameState.incrementTick();
        int currentTick = this.gameState.getTickCount();
        logger.info(String.format("GameTick happened, current tick count: %d", currentTick));
        return true;
    }

    public GameSpeed getGameSpeed() {
        return this.gameSpeed;
    }

    public void setGameSpeed(GameSpeed speed) {
        this.gameSpeed = speed;
        this.gameTickScheduler.updateScheduling();
    }

    public Grid getGrid() {
        return gameState != null ? gameState.getGrid() : null;
    }
}
