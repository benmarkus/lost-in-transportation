package com.lostintransportation.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.interfaces.Maintainable;
import com.lostintransportation.model.interfaces.Purchasable;
import com.lostintransportation.model.types.MoneyAmount;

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
}
