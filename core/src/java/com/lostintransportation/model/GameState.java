package com.lostintransportation.model;

import com.lostintransportation.model.interfaces.Spreadable;
import com.lostintransportation.model.structures.EconomySite;
import com.lostintransportation.services.GameDateFormatter;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

public class GameState implements Serializable {
  private int tickCount;
  private final Grid grid;
  private final Player player;
  private final List<EconomySite> economySites;

  public GameState(Player player, int[][] tileMap) {
    this.tickCount = 0;
    this.grid = new Grid(tileMap);
    this.player = player;
    this.economySites = this.grid.getEconomySites();
  }

  public boolean isGameOver() {
    return player.isInDebt() && player.reachedDebtPatienceLimit();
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
    return Collections.unmodifiableList(this.economySites);
  }

  public List<Spreadable> getSpreadables() {
    return this.grid.getSpreadables();
  }

  public Player getPlayer() {
    return this.player;
  }

  public String getCurrentDateInfo() {
    return GameDateFormatter.tickNumberToDateInfo(tickCount);
  }
}
