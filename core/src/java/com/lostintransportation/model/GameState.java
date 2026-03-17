package com.lostintransportation.model;

import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.services.GameDateFormatter;

import java.time.LocalDateTime;

public class GameState
{
    private int tickCount;
    private final Grid grid;
    private final PlayerController playerController;

    public GameState(Player player, int[][] tileMap) {
        this.grid = new Grid(tileMap);
        this.playerController = new PlayerController(player);
    }

    public boolean isGameOver() {
        // dummy check for dev, not actual business logic
        return this.tickCount >= 50;
        // TODO: real implementation: checking player balance and other conditions for gameover
    }

    public void incrementTick() {
        LocalDateTime previousDate = GameDateFormatter.tickNumberToDate(tickCount);
        this.tickCount++;
        playerController.tick();
        LocalDateTime currentDate = GameDateFormatter.tickNumberToDate(tickCount);
        if (previousDate.getYear() != currentDate.getYear() || previousDate.getMonth() != currentDate.getMonth()) {
            playerController.applyMaintenanceTick();
        }
    }

    public int getTickCount() {
        return this.tickCount;
    }

    public String getCurrentDateInfo() {
        return GameDateFormatter.tickNumberToDateInfo(tickCount);
    }

    public Grid getGrid() {
        return this.grid;
    }

    public PlayerController getPlayerController() {
        return this.playerController;
    }

    public Player getPlayer() {
        return this.playerController.getPlayer();
    }
}
