package com.lostintransportation.model;

public class GameState
{
    private int tickCount;
    private final Player player;
    private final Grid grid;

    public GameState(Player player, int[][] tileMap) {
        this.player = player;
        this.grid = new Grid(tileMap);
    }

    public boolean isGameOver() {
        // TODO: Implement checking player balance and other conditions for gameover
        return false;
    }

    public void incrementTick() {
        this.tickCount++;
    }

    public int getTickCount() {
        return this.tickCount;
    }

    public Grid getGrid() {
        return this.grid;
    }
}
