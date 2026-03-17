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
    private PlayerController playerController;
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

        int previousTick = gameState.getTickCount();
        this.gameState.incrementTick();
        if (playerController != null) {
            playerController.onGameTickAdvanced(previousTick, gameState.getTickCount());
        }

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

    public Player getPlayer() {
        return playerController.getPlayer();
    }

    public PlayerController getPlayerController() {
        return playerController;
    }

    public String getCurrentDateInfo() {
        return gameState != null ? gameState.getCurrentDateInfo() : "";
    }

    private void shutdownGame() {
        logger.info("Shutting down current game.");
        gameTickScheduler.shutdown();
    }
}
