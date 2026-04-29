package com.lostintransportation.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.types.Speed;
import com.lostintransportation.model.vehicles.Vehicle;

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
			super(MoneyAmount.of(maintenanceCost), MoneyAmount.of(purchasePrice), Set.of(GoodsType.PERSONNEL), Speed.of(1), 10);
			this.upgradeCost = MoneyAmount.of(upgradeCost);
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
		PlayerController controller = new PlayerController();

		assertTrue(controller.canAfford(player, MoneyAmount.of(GameSettings.STARTING_CAPITAL)));
	}

	@Test
	void canAfford_returnsFalseForNegativeAmount() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController();

		assertFalse(controller.canAfford(player, MoneyAmount.of(-1)));
	}

	@Test
	void purchase_deductsCapitalAndAddsAssetWhenSuccessful() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController();
		Purchasable asset = new TestPurchasable(500, 0);

		MoneyAmount initialCapital = player.getCapital();

		assertInstanceOf(CommandResult.Success.class, controller.purchase(player, asset));
		assertEquals(initialCapital.subtract(asset.getPurchasePrice()), player.getCapital());
		assertEquals(1, controller.getOwnedAssetCount(player));
	}

	@Test
	void purchase_failsAndDoesNotChangeCapitalWhenUnaffordable() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController();
		Purchasable expensiveAsset = new TestPurchasable(GameSettings.STARTING_CAPITAL + 1, 0);

		MoneyAmount initialCapital = player.getCapital();

		assertInstanceOf(CommandResult.Failure.class, controller.purchase(player, expensiveAsset));
		assertEquals(initialCapital, player.getCapital());
		assertEquals(0, controller.getOwnedAssetCount(player));
	}

	@Test
	void tick_appliesNetIncomePerTickWithMaintenance() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController();
		Purchasable upkeepAsset = new TestPurchasable(0, 240);
		player.addAsset(upkeepAsset);

		MoneyAmount initialCapital = player.getCapital();
		MoneyAmount expectedNetPerTick = MoneyAmount.of(player.getTotalIncome() / GameSettings.TICKS_PER_MONTH)
				.subtract(player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH));

		assertEquals(expectedNetPerTick, controller.getTickIncome(player));

		controller.awardTickIncome(player);
		controller.chargeTickMaintenance(player);
		controller.updateDebtStatus(player);

		assertEquals(initialCapital.add(expectedNetPerTick), player.getCapital());
	}

	@Test
	void getters_returnExpectedPlayerValues() {
		Player player = new Player("NAME");
		PlayerController controller = new PlayerController();
		player.addAsset(new TestPurchasable(0, 120));

		assertEquals("NAME", controller.getPlayerName(player));
		assertEquals(player.getCapital(), controller.getPlayerCapital(player));
		assertEquals(MoneyAmount.of(player.getTotalIncome()), controller.getTotalIncome(player));
		assertEquals(player.getTotalMaintenanceCost(), controller.getTotalMaintenanceCost(player));
		assertEquals(player.getTotalMaintenanceCost().divide(GameSettings.TICKS_PER_MONTH), controller.getTickMaintenanceCost(player));
	}

	@Test
	void chargeExtraCost_onlyChargesPositiveAmounts() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController();
		MoneyAmount initialCapital = player.getCapital();

		controller.chargeExtraCost(player, MoneyAmount.of(0));
		controller.chargeExtraCost(player, MoneyAmount.of(-1));
		assertEquals(initialCapital, player.getCapital());

		controller.chargeExtraCost(player, MoneyAmount.of(75));
		assertEquals(initialCapital.subtract(MoneyAmount.of(75)), player.getCapital());
	}

	@Test
	void getVehicles_returnsOnlyVehiclesFromAssets() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController();
		TestVehicle vehicle = new TestVehicle(0, 0, 50);

		player.addAsset(new TestPurchasable(0, 0));
		player.addAsset(vehicle);

		assertEquals(2, controller.getOwnedAssetCount(player));
		assertEquals(1, controller.getVehicles(player).size());
		assertSame(vehicle, controller.getVehicles(player).get(0));
	}

	@Test
	void upgradeVehicle_chargesAndUpgradesWhenAffordable() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController();
		TestVehicle vehicle = new TestVehicle(0, 0, 500);
		MoneyAmount initialCapital = player.getCapital();

		CommandResult result = controller.upgradeVehicle(player, vehicle);

		assertInstanceOf(CommandResult.Success.class, result);
		assertEquals(2, vehicle.getLevel().getCurrent());
		assertEquals(initialCapital.subtract(vehicle.getUpgradeCost()), player.getCapital());
	}

	@Test
	void upgradeVehicle_failsWhenUnaffordable() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController();
		TestVehicle vehicle = new TestVehicle(0, 0, 1);

		player.charge(player.getCapital());
		int levelBefore = vehicle.getLevel().getCurrent();
		MoneyAmount capitalBefore = player.getCapital();

		CommandResult result = controller.upgradeVehicle(player, vehicle);

		assertInstanceOf(CommandResult.Failure.class, result);
		assertEquals(levelBefore, vehicle.getLevel().getCurrent());
		assertEquals(capitalBefore, player.getCapital());
	}
}
