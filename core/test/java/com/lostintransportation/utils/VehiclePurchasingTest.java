package com.lostintransportation.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.badlogic.gdx.utils.Logger;
import com.lostintransportation.config.GameSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.enums.ToolType;
import com.lostintransportation.model.vehicles.Bus;
import com.lostintransportation.model.vehicles.Truck;

public class VehiclePurchasingTest {
    /*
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
    void executeActiveVehiclePurchase_buysBusAndResetsTool() {
        GameManager gameManager = new GameManager(new Logger("VehiclePurchasingTest", Logger.NONE));
        int initialCapital = gameManager.getPlayerCapital();
        int initialAssets = gameManager.getOwnedAssetCount();

        gameManager.setActiveTool(ToolType.BUY_BUS);
        gameManager.executeActiveVehiclePurchase();

        assertEquals(ToolType.NONE, gameManager.getActiveTool());
        assertEquals(initialAssets + 1, gameManager.getOwnedAssetCount());
        assertEquals(initialCapital - GameSettings.BUS_PURCHASE_PRICE, gameManager.getPlayerCapital());
    }

    @Test
    void executeActiveVehiclePurchase_doesNotBuyTruckWhenUnaffordableAndStillResetsTool() {
        GameManager gameManager = new GameManager(new Logger("VehiclePurchasingTest", Logger.NONE));
        int truckPrice = GameSettings.TRUCK_PURCHASE_PRICE;

        while (gameManager.getPlayerController().canAfford(truckPrice)) {
            gameManager.getPlayerController().purchase(new Truck());
        }

        int capitalBefore = gameManager.getPlayerCapital();
        int assetsBefore = gameManager.getOwnedAssetCount();

        gameManager.setActiveTool(ToolType.BUY_TRUCK);
        gameManager.executeActiveVehiclePurchase();

        assertEquals(ToolType.NONE, gameManager.getActiveTool());
        assertEquals(capitalBefore, gameManager.getPlayerCapital());
        assertEquals(assetsBefore, gameManager.getOwnedAssetCount());
    }
        */
}
