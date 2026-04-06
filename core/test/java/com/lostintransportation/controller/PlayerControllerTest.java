package com.lostintransportation.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Purchasable;

class PlayerControllerTest {

	private static final class TestPurchasable implements Purchasable {
		private final int purchasePrice;
		private final int maintenanceCost;

		private TestPurchasable(int purchasePrice, int maintenanceCost) {
			this.purchasePrice = purchasePrice;
			this.maintenanceCost = maintenanceCost;
		}

		@Override
		public int getPurchasePrice() {
			return purchasePrice;
		}

		@Override
		public int getMaintenanceCost() {
			return maintenanceCost;
		}
	}

	@Test
	void canAfford_returnsTrueWhenAmountIsWithinCapital() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);

		assertTrue(controller.canAfford(GameSettings.STARTING_CAPITAL));
	}

	@Test
	void canAfford_returnsFalseForNegativeAmount() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);

		assertFalse(controller.canAfford(-1));
	}

	@Test
	void purchase_deductsCapitalAndAddsAssetWhenSuccessful() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		Purchasable asset = new TestPurchasable(500, 0);

		int initialCapital = player.getCapital();

		assertInstanceOf(CommandResult.Success.class, controller.purchase(asset));
		assertEquals(initialCapital - asset.getPurchasePrice(), player.getCapital());
		assertEquals(1, controller.getOwnedAssetCount());
	}

	@Test
	void purchase_failsAndDoesNotChangeCapitalWhenUnaffordable() {
		Player player = new Player("TEST");
		PlayerController controller = new PlayerController(player);
		Purchasable expensiveAsset = new TestPurchasable(GameSettings.STARTING_CAPITAL + 1, 0);

		int initialCapital = player.getCapital();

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

		int initialCapital = player.getCapital();
		int expectedNetPerTick =
				(player.getTotalIncome() / GameSettings.TICKS_PER_MONTH)
				- (player.getTotalMaintenanceCost() / GameSettings.TICKS_PER_MONTH);

		assertEquals(expectedNetPerTick, controller.getTickIncome());

		controller.tick();

		assertEquals(initialCapital + expectedNetPerTick, player.getCapital());
	}
}
