package com.lostintransportation.model;

import java.io.Serializable;
import java.util.List;

import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.services.GameDateFormatter;

public class GameState implements Serializable
{
    private int tickCount;
    private final Grid grid;
    private final Player player;
    private final List<EconomySite> economySites;

    public GameState(Player player, int[][] tileMap) {
        this.grid = new Grid(tileMap);
        this.player = player;
        this.economySites = this.grid.getEconomySites();
    }

    public boolean isGameOver() {
        // dummy check for dev, not actual business logic
        return this.tickCount >= 50;
        // TODO: real implementation: checking player balance and other conditions for gameover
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

    public List<EconomySite> getEconomySites() {
        return this.economySites;
    }

    public Player getPlayer() {
        return this.player;
    }

    public String getCurrentDateInfo() {
        return GameDateFormatter.tickNumberToDateInfo(tickCount);
    }
}
