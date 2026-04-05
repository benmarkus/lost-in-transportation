package com.lostintransportation.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.vehicles.Bus;
import com.lostintransportation.model.vehicles.Truck;

public class VehiclePurchasingTest {
    @Test
    void purchaseBus_deductsPurchasePriceFromPlayerCapital() {
        Player player = new Player("TESTER");
        PlayerController playerController = new PlayerController(player);
        Bus bus = new Bus();

        int initialCapital = player.getCapital();

        assertTrue(playerController.purchase(bus));
        assertEquals(initialCapital - bus.getPurchasePrice(), player.getCapital());
    }

    @Test
    void purchaseTruck_deductsPurchasePriceFromPlayerCapital() {
        Player player = new Player("TESTER");
        PlayerController playerController = new PlayerController(player);
        Truck truck = new Truck();

        int initialCapital = player.getCapital();

        assertTrue(playerController.purchase(truck));
        assertEquals(initialCapital - truck.getPurchasePrice(), player.getCapital());
    }

    @Test
    void purchaseBus_returnsFalseWhenPlayerCannotAffordIt() {
        Player player = new Player("TESTER");
        PlayerController playerController = new PlayerController(player);

        int targetCapital = GameSettings.BUS_PURCHASE_PRICE - 1;
        player.removeCapital(player.getCapital() - targetCapital);

        assertFalse(playerController.canAfford(GameSettings.BUS_PURCHASE_PRICE));
        assertFalse(playerController.purchase(new Bus()));
        assertEquals(targetCapital, player.getCapital());
    }

    @Test
    void setActiveTool_buyBus_enqueuesPurchaseAndResetsTool_thenBuysOnNextTick() {
        GameManager gameManager = new GameManager(new Logger("VehiclePurchasingTest", Logger.NONE));
        int initialAssets = gameManager.getOwnedAssetCount();

        gameManager.setActiveTool(ToolType.BUY_BUS);

        assertEquals(ToolType.NONE, gameManager.getActiveTool());
        assertEquals(initialAssets, gameManager.getOwnedAssetCount());

        gameManager.getPlayerController().tick();

        assertEquals(initialAssets + 1, gameManager.getOwnedAssetCount());
    }

    @Test
    void setActiveTool_buyTruck_doesNotBuyWhenUnaffordable_andResetsTool() {
        GameManager gameManager = new GameManager(new Logger("VehiclePurchasingTest", Logger.NONE));
        int truckPrice = GameSettings.TRUCK_PURCHASE_PRICE;

        while (gameManager.getPlayerController().canAfford(truckPrice)) {
            gameManager.getPlayerController().purchase(new Truck());
        }

        int assetsBefore = gameManager.getOwnedAssetCount();

        gameManager.setActiveTool(ToolType.BUY_TRUCK);

        assertEquals(ToolType.NONE, gameManager.getActiveTool());

        gameManager.getPlayerController().tick();

        assertEquals(assetsBefore, gameManager.getOwnedAssetCount());
    }

    @Test
    void vehicleUpgrade_appliesOnNextTick_andDoesNotIncreaseSpeed() {
        GameManager gameManager = new GameManager(new Logger("VehiclePurchasingTest", Logger.NONE));
        Truck truck = new Truck();

        assertTrue(gameManager.getPlayerController().purchase(truck));

        int levelBefore = truck.getLevel();
        int maintenanceBefore = truck.getMaintenanceCost();
        int speedBefore = truck.getSpeed();

        gameManager.vehicleUpgrade(truck);

        assertEquals(levelBefore, truck.getLevel());
        assertEquals(maintenanceBefore, truck.getMaintenanceCost());
        assertEquals(speedBefore, truck.getSpeed());

        gameManager.getPlayerController().tick();

        assertEquals(levelBefore + 1, truck.getLevel());
        assertTrue(truck.getMaintenanceCost() > maintenanceBefore);
        assertEquals(speedBefore, truck.getSpeed());
    }

    @Test
    void vehicleUpgrade_doesNothingWhenUnaffordable() {
        GameManager gameManager = new GameManager(new Logger("VehiclePurchasingTest", Logger.NONE));
        Truck truck = new Truck();

        assertTrue(gameManager.getPlayerController().purchase(truck));

        int upgradeCost = truck.getUpgradeCost();
        while (gameManager.getPlayerController().canAfford(upgradeCost)) {
            gameManager.getPlayerController().purchase(new Road());
        }

        assertFalse(gameManager.getPlayerController().canAfford(upgradeCost));

        int levelBefore = truck.getLevel();
        int maintenanceBefore = truck.getMaintenanceCost();
        int speedBefore = truck.getSpeed();

        gameManager.vehicleUpgrade(truck);
        gameManager.getPlayerController().tick();

        assertEquals(levelBefore, truck.getLevel());
        assertEquals(maintenanceBefore, truck.getMaintenanceCost());
        assertEquals(speedBefore, truck.getSpeed());
    }
}
