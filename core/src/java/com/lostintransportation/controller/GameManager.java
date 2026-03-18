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
    private PlayerController playerController;
    private GameState gameState;
    private Logger logger;

    public GameManager(Logger logger) {
        this.logger    = logger;
        this.gameSpeed = GameSpeed.PAUSED;
        Player player = new Player("CICA");
        this.playerController = new PlayerController(player);
    }

    public void startNewGame(Player player, int[][] tileMap) {
        logger.info("New game starting!");
        this.gameState = new GameState(player, tileMap);
        this.gameSpeed = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
    }

    public boolean tick() {
        if (gameState.isGameOver()) return false;

        this.gameState.incrementTick();
        int currentTick = this.gameState.getTickCount();
        logger.info(String.format("GameTick happened, current tick count: %d", currentTick));
        return true;
    }
    /**
     * Collects any dependencies that would prevent the app from gracefully
     * closing the game. The naming of this method is closely related to
     * the libGDX convention of dispose() methods.
     */
    public void dispose() {
        shutdownGame();
    }

    public GameSpeed getGameSpeed() {
        return this.gameSpeed;
    }

    public void setGameSpeed(GameSpeed speed) {
        this.gameSpeed = speed;
        this.gameTickScheduler.updateScheduling();
    }


    public boolean isGameOver() {
        return gameState != null && gameState.isGameOver();
    }

    public Grid getGrid() {
        return gameState != null ? gameState.getGrid() : null;
    }

    public String getCurrentDateInfo() {
        return gameState != null ? gameState.getCurrentDateInfo() : "";
    }

    private void shutdownGame() {
        logger.info("Shutting down current game.");
        gameTickScheduler.shutdown();
    }

    public PlayerController getPlayerController() {
        return this.playerController;
    }

    public String getPlayerName() {
        return playerController.getPlayerName();
    }

    public int getPlayerCapital() {
        return playerController.getPlayerCapital();
    }

    public int getOwnedAssetCount() {
        return playerController.getOwnedAssetCount();
    }
}
