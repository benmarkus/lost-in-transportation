package com.lostintransportation.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.controller.PlayerController;
import com.lostintransportation.model.Player;
import com.lostintransportation.model.interfaces.CommandResult;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.types.Level;
import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.types.Speed;
import com.lostintransportation.model.vehicles.Bus;
import com.lostintransportation.model.vehicles.OreTruck;
import com.lostintransportation.model.vehicles.Truck;

public class VehiclePurchasingTest {
    @Test
    void purchaseBus_deductsPurchasePriceFromPlayerCapital() {
        Player player = new Player("TESTER");
        PlayerController playerController = new PlayerController();
        Bus bus = new Bus();

        MoneyAmount initialCapital = player.getCapital();

        assertInstanceOf(CommandResult.Success.class, playerController.purchase(player, bus));
        assertEquals(initialCapital.subtract(bus.getPurchasePrice()), player.getCapital());
    }

    @Test
    void purchaseTruck_deductsPurchasePriceFromPlayerCapital() {
        Player player = new Player("TESTER");
        PlayerController playerController = new PlayerController();
        Truck truck = new OreTruck();

        MoneyAmount initialCapital = player.getCapital();

        assertInstanceOf(CommandResult.Success.class, playerController.purchase(player, truck));
        assertEquals(initialCapital.subtract(truck.getPurchasePrice()), player.getCapital());
    }

    @Test
    void purchaseBus_failsWhenPlayerCannotAffordIt() {
        Player player = new Player("TESTER");
        PlayerController playerController = new PlayerController();

        MoneyAmount targetCapital = GameSettings.BUS_PURCHASE_PRICE.subtract(MoneyAmount.of(1));
        player.charge(player.getCapital().subtract(targetCapital));

        assertFalse(playerController.canAfford(player, GameSettings.BUS_PURCHASE_PRICE));
        assertInstanceOf(CommandResult.Failure.class, playerController.purchase(player, new Bus()));
        assertEquals(targetCapital, player.getCapital());
    }

    @Test
    void vehicleUpgrade_doesNothingWhenUnaffordable() {
        Player player = new Player("TESTER");
        PlayerController playerController = new PlayerController();
        Truck truck = new OreTruck();

        assertInstanceOf(CommandResult.Success.class, playerController.purchase(player, truck));

        MoneyAmount upgradeCost = truck.getUpgradeCost();
        while (playerController.canAfford(player, upgradeCost)) {
            playerController.purchase(player, new Road());
        }

        assertFalse(playerController.canAfford(player, upgradeCost));

        Level levelBefore = truck.getLevel();
        MoneyAmount maintenanceBefore = truck.getMaintenanceCost();
        Speed speedBefore = truck.getSpeed();

        playerController.upgradeVehicle(player, truck);

        assertEquals(levelBefore, truck.getLevel());
        assertEquals(maintenanceBefore, truck.getMaintenanceCost());
        assertEquals(speedBefore, truck.getSpeed());
    }
}
