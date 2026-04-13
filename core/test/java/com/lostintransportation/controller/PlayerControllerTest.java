package com.lostintransportation.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.Vehicle;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.enums.TraversalType;
import com.lostintransportation.model.enums.VehicleState;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.types.MoneyAmount;

import java.util.List;
import java.util.Set;

class PlayerControllerTest {

	private static final class TestPurchasable implements Purchasable, Maintainable {
		private final MoneyAmount purchasePrice;
		private final MoneyAmount maintenanceCost;

		private TestPurchasable(long purchasePrice, long maintenanceCost) {
			this.purchasePrice = MoneyAmount.of(purchasePrice);
			this.maintenanceCost = MoneyAmount.of(maintenanceCost);
		}

		@Override
		public MoneyAmount getPurchasePrice() {
			return purchasePrice;
		}

		@Override
		public MoneyAmount getMaintenanceCost() {
			return maintenanceCost;
		}
	}

	private static final class TestVehicle extends Vehicle {
		private final MoneyAmount upgradeCost;

		private TestVehicle(long purchasePrice, long maintenanceCost, long upgradeCost) {
			super(MoneyAmount.of(maintenanceCost), MoneyAmount.of(purchasePrice), TraversalType.ROAD,
					Set.of(GoodsType.PERSONNEL));
			this.upgradeCost = MoneyAmount.of(upgradeCost);
		}

		void setStateForTest(VehicleState state) {
			this.state = state;
		}

		@Override
		public MoneyAmount getUpgradeCost() {
			return upgradeCost;
		}

		@Override
		public String getType() {
			return "TestVehicle";
		}

		@Override
		public MoneyAmount getPurchasePrice() {
			return purchaseCost;
		}
	}

	@Test
	void canAfford_returnsTrueWhenAmountIsWithinCapital() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);

		assertTrue(controller.canAfford(MoneyAmount.of(GameSettings.STARTING_CAPITAL)));
	}

	@Test
	void canAfford_returnsFalseForNegativeAmount() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);

		assertFalse(controller.canAfford(MoneyAmount.of(-1)));
	}

	@Test
	void purchase_deductsCapitalAndAddsAssetWhenSuccessful() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		Purchasable asset = new TestPurchasable(500, 0);

		MoneyAmount initialCapital = player.getCapital();

		assertInstanceOf(CommandResult.Success.class, controller.purchase(asset));
		assertEquals(initialCapital.subtract(asset.getPurchasePrice()), player.getCapital());
		assertEquals(1, controller.getOwnedAssetCount());
	}

	@Test
	void purchase_failsAndDoesNotChangeCapitalWhenUnaffordable() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		Purchasable expensiveAsset = new TestPurchasable(GameSettings.STARTING_CAPITAL + 1, 0);

		MoneyAmount initialCapital = player.getCapital();

		assertInstanceOf(CommandResult.Failure.class, controller.purchase(expensiveAsset));
		assertEquals(initialCapital, player.getCapital());
		assertEquals(0, controller.getOwnedAssetCount());
	}

	@Test
	void tick_appliesNetIncomePerTickWithMaintenance() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		Purchasable upkeepAsset = new TestPurchasable(0, 240);
		player.addAsset(upkeepAsset);

		MoneyAmount initialCapital = player.getCapital();
		MoneyAmount expectedNetPerTick = MoneyAmount.of(player.getTotalIncome() / GameSettings.TICKS_PER_MONTH)
				.subtract(player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH));

		assertEquals(expectedNetPerTick, controller.getTickIncome());

		controller.tick();

		assertEquals(initialCapital.add(expectedNetPerTick), player.getCapital());
	}

	@Test
	void getters_returnExpectedPlayerValues() {
		Player player = new Player("NAME");
		PlayerController controller = new PlayerController(player);
		player.addAsset(new TestPurchasable(0, 120));

		assertEquals("NAME", controller.getPlayerName());
		assertEquals(player.getCapital(), controller.getPlayerCapital());
		assertEquals(MoneyAmount.of(player.getTotalIncome()), controller.getTotalIncome());
		assertEquals(player.getTotalMaintenanceCost(), controller.getTotalMaintenanceCost());
		assertEquals(player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH), controller.getTickMaintenanceCost());
	}

	@Test
	void chargeExtraCost_onlyChargesPositiveAmounts() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		MoneyAmount initialCapital = player.getCapital();

		controller.chargeExtraCost(MoneyAmount.of(0));
		controller.chargeExtraCost(MoneyAmount.of(-1));
		assertEquals(initialCapital, player.getCapital());

		controller.chargeExtraCost(MoneyAmount.of(75));
		assertEquals(initialCapital.subtract(MoneyAmount.of(75)), player.getCapital());
	}

	@Test
	void addInitialRoadsToAssets_addsRoadAssetsAndGetVehiclesFiltersOnlyVehicles() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		TestVehicle vehicle = new TestVehicle(0, 0, 50);

		controller.addInitialRoadsToAssets(List.of(new Tile(new Road()), new Tile(new Road())));
		player.addAsset(new TestPurchasable(0, 0));
		player.addAsset(vehicle);

		assertEquals(4, controller.getOwnedAssetCount());
		assertEquals(1, controller.getVehicles().size());
		assertSame(vehicle, controller.getVehicles().get(0));
	}

	@Test
	void tick_activatesPendingRouteWhenVehicleIsNotTraveling() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		TestVehicle vehicle = new TestVehicle(0, 0, 25);

		Route currentRoute = new Route(List.of(new Station()));
		Route pendingRoute = new Route(List.of(new Station(), new Station()));
		vehicle.assignRoute(currentRoute);
		vehicle.assignRoute(pendingRoute);
		player.addAsset(vehicle);

		assertTrue(vehicle.hasPendingRoute());
		controller.tick();

		assertFalse(vehicle.hasPendingRoute());
		assertSame(pendingRoute, vehicle.getRoute());
	}

	@Test
	void tick_keepsPendingRouteWhenVehicleIsTraveling() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		TestVehicle vehicle = new TestVehicle(0, 0, 25);

		Route currentRoute = new Route(List.of(new Station()));
		Route pendingRoute = new Route(List.of(new Station(), new Station()));
		vehicle.assignRoute(currentRoute);
		vehicle.assignRoute(pendingRoute);
		vehicle.setStateForTest(VehicleState.TRAVELING);
		player.addAsset(vehicle);

		controller.tick();

		assertTrue(vehicle.hasPendingRoute());
		assertSame(currentRoute, vehicle.getRoute());
	}

	@Test
	void tick_ignoresVehiclesWithoutPendingRoute() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		TestVehicle vehicle = new TestVehicle(0, 0, 25);

		player.addAsset(vehicle);
		controller.tick();

		assertFalse(vehicle.hasPendingRoute());
		assertFalse(vehicle.hasRoute());
	}

	@Test
	void upgradeVehicle_chargesAndUpgradesWhenAffordable() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		TestVehicle vehicle = new TestVehicle(0, 0, 500);
		MoneyAmount initialCapital = player.getCapital();

		CommandResult result = controller.upgradeVehicle(vehicle);

		assertInstanceOf(CommandResult.Success.class, result);
		assertEquals(2, vehicle.getLevel());
		assertEquals(initialCapital.subtract(vehicle.getUpgradeCost()), player.getCapital());
	}

	@Test
	void upgradeVehicle_failsWhenUnaffordable() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		TestVehicle vehicle = new TestVehicle(0, 0, 1);

		player.charge(player.getCapital());
		int levelBefore = vehicle.getLevel();
		MoneyAmount capitalBefore = player.getCapital();

		CommandResult result = controller.upgradeVehicle(vehicle);

		assertInstanceOf(CommandResult.Failure.class, result);
		assertEquals(levelBefore, vehicle.getLevel());
		assertEquals(capitalBefore, player.getCapital());
	}
}
