package com.lostintransportation.utils;

import static org.junit.jupiter.api.Assertions.*;

import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.types.MoneyAmount;
import org.junit.jupiter.api.Test;

public class RoadPlacingTest {

  @Test
  void purchaseRoad_deductsPurchasePriceFromPlayerCapital() {
    Grid grid = new Grid(new int[][] {{0}});
    GridController controller = new GridController();
    Tile tile = grid.getTileAt(0, 0);
    Player player = new Player("TESTER");
    PlayerController playerController = new PlayerController();
    Road road = new Road();

    MoneyAmount initialCapital = player.getCapital();

    assertInstanceOf(CommandResult.Success.class, controller.addRoad(tile, road));
    assertInstanceOf(CommandResult.Success.class, playerController.purchase(player, road));
    assertEquals(initialCapital.subtract(road.getPurchasePrice()), player.getCapital());
  }

  @Test
  void purchaseRoad_doesNotChangeCapitalWhenRoadPlacementFails() {
    Grid grid = new Grid(new int[][] {{1}});
    GridController controller = new GridController();
    Tile tile = grid.getTileAt(0, 0);
    Player player = new Player("TESTER");
    Road road = new Road();

    MoneyAmount initialCapital = player.getCapital();

    assertInstanceOf(CommandResult.Failure.class, controller.addRoad(tile, road));
    assertEquals(initialCapital, player.getCapital());
  }

  @Test
  void purchaseRoad_doesNotChangeCapitalWhenPlayerCannotAffordIt() {
    Grid grid = new Grid(new int[][] {{0}});
    GridController controller = new GridController();
    Tile tile = grid.getTileAt(0, 0);
    Player player = new Player("TESTER");
    PlayerController playerController = new PlayerController();
    Road road = new Road();

    MoneyAmount targetCapital = road.getPurchasePrice().subtract(MoneyAmount.of(1));
    player.charge(player.getCapital().subtract(targetCapital));

    assertInstanceOf(CommandResult.Success.class, controller.addRoad(tile, road));
    assertFalse(playerController.canAfford(player, road.getPurchasePrice()));
    assertInstanceOf(CommandResult.Failure.class, playerController.purchase(player, road));
    assertEquals(targetCapital, player.getCapital());
  }

  @Test
  void addRoad_placesRoadOnBarrenFieldTile() {
    Grid grid = new Grid(new int[][] {{0}});
    GridController controller = new GridController();
    Tile tile = grid.getTileAt(0, 0);

    assertInstanceOf(CommandResult.Success.class, controller.addRoad(tile, new Road()));
    assertTrue(tile.hasRoad());
  }

  @Test
  void addRoad_failsOnMountainTile() {
    Grid grid = new Grid(new int[][] {{1}});
    GridController controller = new GridController();
    Tile tile = grid.getTileAt(0, 0);

    assertInstanceOf(CommandResult.Failure.class, controller.addRoad(tile, new Road()));
    assertFalse(tile.hasRoad());
    assertInstanceOf(Mountain.class, tile.getStructure());
  }

  @Test
  void addRoad_failsOnWaterTile() {
    Grid grid = new Grid(new int[][] {{-1}});
    GridController controller = new GridController();
    Tile tile = grid.getTileAt(0, 0);

    assertInstanceOf(CommandResult.Failure.class, controller.addRoad(tile, new Road()));
    assertFalse(tile.hasRoad());
  }

  @Test
  void addRoad_placesRoadOnForestTile() {
    Grid grid = new Grid(new int[][] {{0}});
    GridController controller = new GridController();
    Tile tile = grid.getTileAt(0, 0);
    tile.setStructure(new Forest());

    assertInstanceOf(CommandResult.Success.class, controller.addRoad(tile, new Road()));
    assertTrue(tile.hasRoad());
  }

  @Test
  void addRoad_onlySucceedsOnValidTiles() {
    Grid grid =
        new Grid(
            new int[][] {
              {0, 1},
              {0, 0}
            });
    GridController controller = new GridController();

    assertInstanceOf(
        CommandResult.Success.class, controller.addRoad(grid.getTileAt(0, 0), new Road()));
    assertInstanceOf(
        CommandResult.Failure.class, controller.addRoad(grid.getTileAt(0, 1), new Road()));
    assertInstanceOf(
        CommandResult.Success.class, controller.addRoad(grid.getTileAt(1, 0), new Road()));
    assertInstanceOf(
        CommandResult.Success.class, controller.addRoad(grid.getTileAt(1, 1), new Road()));

    assertTrue(grid.getTileAt(0, 0).hasRoad());
    assertFalse(grid.getTileAt(0, 1).hasRoad());
    assertTrue(grid.getTileAt(1, 0).hasRoad());
    assertTrue(grid.getTileAt(1, 1).hasRoad());
  }
}
