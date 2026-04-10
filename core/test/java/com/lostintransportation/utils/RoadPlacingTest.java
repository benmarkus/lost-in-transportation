package com.lostintransportation.utils;

import com.lostintransportation.controller.GridController;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.types.MoneyAmount;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class RoadPlacingTest {
	private GridController controllerFor(int[][] tileMap) {
		return new GridController(new Grid(tileMap));
	}

	@Test
	void purchaseRoad_deductsPurchasePriceFromPlayerCapital() {
		GridController controller = controllerFor(new int[][]{{0}});
		Tile tile = controller.getTileByCoordinates(0, 0);
		Player player = new Player("TESTER");
		PlayerController playerController = new PlayerController(player);
		Road road = new Road();

		MoneyAmount initialCapital = player.getCapital();

		assertInstanceOf(CommandResult.Success.class, controller.addRoad(tile, road));
		assertInstanceOf(CommandResult.Success.class, playerController.purchase(road));
		assertEquals(initialCapital.subtract(road.getPurchasePrice()), player.getCapital());
	}

	@Test
	void purchaseRoad_doesNotChangeCapitalWhenRoadPlacementFails() {
		GridController controller = controllerFor(new int[][]{{1}});
		Tile tile = controller.getTileByCoordinates(0, 0);
		Player player = new Player("TESTER");
		Road road = new Road();

		MoneyAmount initialCapital = player.getCapital();

		assertInstanceOf(CommandResult.Failure.class, controller.addRoad(tile, road));
		assertEquals(initialCapital, player.getCapital());
	}

	@Test
	void purchaseRoad_doesNotChangeCapitalWhenPlayerCannotAffordIt() {
		GridController controller = controllerFor(new int[][]{{0}});
		Tile tile = controller.getTileByCoordinates(0, 0);
		Player player = new Player("TESTER");
		PlayerController playerController = new PlayerController(player);
		Road road = new Road();

		MoneyAmount targetCapital = road.getPurchasePrice().subtract(MoneyAmount.of(1));
		player.charge(player.getCapital().subtract(targetCapital));

		assertInstanceOf(CommandResult.Success.class, controller.addRoad(tile, road));
		assertFalse(playerController.canAfford(road.getPurchasePrice()));
		assertInstanceOf(CommandResult.Failure.class, playerController.purchase(road));
		assertEquals(targetCapital, player.getCapital());
	}

	@Test
	void addRoad_placesRoadOnBarrenFieldTile() {
		GridController controller = controllerFor(new int[][]{{0}});
		Tile tile = controller.getTileByCoordinates(0, 0);

		assertInstanceOf(CommandResult.Success.class, controller.addRoad(tile, new Road()));
		assertTrue(tile.hasRoad());
		assertEquals(1, controller.getTotalRoadCount());
	}

	@Test
	void addRoad_failsOnMountainTile() {
		GridController controller = controllerFor(new int[][]{{1}});
		Tile tile = controller.getTileByCoordinates(0, 0);

		assertInstanceOf(CommandResult.Failure.class, controller.addRoad(tile, new Road()));
		assertFalse(tile.hasRoad());
		assertTrue(tile.getStructure() instanceof Barren);
		assertEquals(0, controller.getTotalRoadCount());
	}

	@Test
	void addRoad_failsOnWaterTile() {
		GridController controller = controllerFor(new int[][]{{-1}});
		Tile tile = controller.getTileByCoordinates(0, 0);

		assertInstanceOf(CommandResult.Failure.class, controller.addRoad(tile, new Road()));
		assertFalse(tile.hasRoad());
		assertEquals(0, controller.getTotalRoadCount());
	}

	@Test
	void addRoad_failsWhenTileAlreadyOccupied() {
		GridController controller = controllerFor(new int[][]{{0}});
		Tile tile = controller.getTileByCoordinates(0, 0);
		tile.setStructure(new Forest());

		assertInstanceOf(CommandResult.Failure.class, controller.addRoad(tile, new Road()));
		assertTrue(tile.getStructure() instanceof Forest);
		assertEquals(0, controller.getTotalRoadCount());
	}

	@Test
	void getTotalRoadCount_countsOnlySuccessfulPlacements() {
		GridController controller = controllerFor(new int[][]{
				{0, 1},
				{0, 0}
		});

		assertInstanceOf(CommandResult.Success.class, controller.addRoad(controller.getTileByCoordinates(0, 0), new Road()));
		assertInstanceOf(CommandResult.Failure.class, controller.addRoad(controller.getTileByCoordinates(0, 1), new Road()));
		assertInstanceOf(CommandResult.Success.class, controller.addRoad(controller.getTileByCoordinates(1, 0), new Road()));
		assertInstanceOf(CommandResult.Success.class, controller.addRoad(controller.getTileByCoordinates(1, 1), new Road()));

		assertEquals(3, controller.getTotalRoadCount());
	}
}
