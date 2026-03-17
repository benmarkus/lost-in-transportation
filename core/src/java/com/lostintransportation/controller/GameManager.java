package com.lostintransportation.controller;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.model.GameSpeed;
import com.lostintransportation.model.GameState;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Road;
import com.lostintransportation.model.Tile;
import com.lostintransportation.services.GameTickScheduler;

public class GameManager 
{
    private GameSpeed gameSpeed;
    private GameTickScheduler gameTickScheduler = new GameTickScheduler(this);
    private GameState gameState;
    private GridController gridController;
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
        this.gridController = new GridController(this.gameState.getGrid());
        this.gameSpeed = GameSpeed.NORMAL;
        this.gameTickScheduler.updateScheduling();
    }

    public boolean tick() {
        if (gameState == null || gameState.isGameOver()) return false;

        int previousTick = gameState.getTickCount();
        this.gameState.incrementTick();

        playerController.tick(previousTick, gameState.getTickCount());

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
        return gameState != null ? gameState.getPlayer() : null;
    }

    public PlayerController getPlayerController() {
        return playerController;
    }

    /**
     * Places a road if grid rules and player budget both allow it.
     *
     * @param tile target tile
     * @return true if placement and purchase succeeded
     */
    public boolean placeRoad(Tile tile) {
        if (gridController == null || playerController == null || tile == null) {
            return false;
        }

        Road newRoad = new Road();
        if (!playerController.canAfford(newRoad.getPurchasePrice())) {
            return false;
        }

        if (!gridController.addRoad(tile)) {
            return false;
        }

        if (!playerController.purchase(newRoad)) {
            gridController.removeRoad(tile);
            return false;
        }

        return true;
    }

    public String getCurrentDateInfo() {
        return gameState != null ? gameState.getCurrentDateInfo() : "";
    }

    private void shutdownGame() {
        logger.info("Shutting down current game.");
        gameTickScheduler.shutdown();
    }
}
