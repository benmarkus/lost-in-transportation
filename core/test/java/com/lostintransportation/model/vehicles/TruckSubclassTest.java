package com.lostintransportation.model.vehicles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;

class TruckSubclassTest {

    @Test
    void oreTruckHasCorrectProperties() {
        OreTruck truck = new OreTruck();
        assertEquals("Ore Truck", truck.getType());
        assertEquals(GameSettings.TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertEquals(GameSettings.TRUCK_UPGRADE_COST, truck.getUpgradeCost());
        assertTrue(truck.getAllowedGoodsTypes().contains(GoodsType.ORE));
        assertEquals(1, truck.getAllowedGoodsTypes().size());
    }

    @Test
    void crudeOilTruckHasCorrectProperties() {
        CrudeOilTruck truck = new CrudeOilTruck();
        assertEquals("Crude Oil Truck", truck.getType());
        assertEquals(GameSettings.CRUDE_OIL_TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertEquals(GameSettings.CRUDE_OIL_TRUCK_UPGRADE_COST, truck.getUpgradeCost());
        assertTrue(truck.getAllowedGoodsTypes().contains(GoodsType.CRUDE_OIL));
        assertEquals(1, truck.getAllowedGoodsTypes().size());
    }

    @Test
    void metalTruckHasCorrectProperties() {
        MetalTruck truck = new MetalTruck();
        assertEquals("Metal Truck", truck.getType());
        assertEquals(GameSettings.METAL_TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertEquals(GameSettings.METAL_TRUCK_UPGRADE_COST, truck.getUpgradeCost());
        assertTrue(truck.getAllowedGoodsTypes().contains(GoodsType.METAL));
        assertEquals(1, truck.getAllowedGoodsTypes().size());
    }

    @Test
    void petrolTruckHasCorrectProperties() {
        PetrolTruck truck = new PetrolTruck();
        assertEquals("Petrol Truck", truck.getType());
        assertEquals(GameSettings.PETROL_TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertEquals(GameSettings.PETROL_TRUCK_UPGRADE_COST, truck.getUpgradeCost());
        assertTrue(truck.getAllowedGoodsTypes().contains(GoodsType.PETROL));
        assertEquals(1, truck.getAllowedGoodsTypes().size());
    }

    @Test
    void livestockTruckHasCorrectProperties() {
        LivestockTruck truck = new LivestockTruck();
        assertEquals("Livestock Truck", truck.getType());
        assertEquals(GameSettings.LIVESTOCK_TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertEquals(GameSettings.LIVESTOCK_TRUCK_UPGRADE_COST, truck.getUpgradeCost());
        assertTrue(truck.getAllowedGoodsTypes().contains(GoodsType.LIVESTOCK));
        assertEquals(1, truck.getAllowedGoodsTypes().size());
    }

    @Test
    void grainTruckHasCorrectProperties() {
        GrainTruck truck = new GrainTruck();
        assertEquals("Grain Truck", truck.getType());
        assertEquals(GameSettings.GRAIN_TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertEquals(GameSettings.GRAIN_TRUCK_UPGRADE_COST, truck.getUpgradeCost());
        assertTrue(truck.getAllowedGoodsTypes().contains(GoodsType.GRAIN));
        assertEquals(1, truck.getAllowedGoodsTypes().size());
    }

    @Test
    void breadTruckHasCorrectProperties() {
        BreadTruck truck = new BreadTruck();
        assertEquals("Bread Truck", truck.getType());
        assertEquals(GameSettings.BREAD_TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertEquals(GameSettings.BREAD_TRUCK_UPGRADE_COST, truck.getUpgradeCost());
        assertTrue(truck.getAllowedGoodsTypes().contains(GoodsType.BREAD));
        assertEquals(1, truck.getAllowedGoodsTypes().size());
    }

    @Test
    void meatTruckHasCorrectProperties() {
        MeatTruck truck = new MeatTruck();
        assertEquals("Meat Truck", truck.getType());
        assertEquals(GameSettings.MEAT_TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertEquals(GameSettings.MEAT_TRUCK_UPGRADE_COST, truck.getUpgradeCost());
        assertTrue(truck.getAllowedGoodsTypes().contains(GoodsType.MEAT));
        assertEquals(1, truck.getAllowedGoodsTypes().size());
    }

    @Test
    void allTrucksHaveBaseCapacity() {
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, new OreTruck().getStorageCapacity());
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, new CrudeOilTruck().getStorageCapacity());
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, new MetalTruck().getStorageCapacity());
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, new PetrolTruck().getStorageCapacity());
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, new LivestockTruck().getStorageCapacity());
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, new GrainTruck().getStorageCapacity());
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, new BreadTruck().getStorageCapacity());
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, new MeatTruck().getStorageCapacity());
    }

    @Test
    void allTrucksHaveBaseSpeed() {
        assertEquals(GameSettings.TRUCK_BASE_SPEED, new OreTruck().getSpeed());
        assertEquals(GameSettings.TRUCK_BASE_SPEED, new CrudeOilTruck().getSpeed());
        assertEquals(GameSettings.TRUCK_BASE_SPEED, new MetalTruck().getSpeed());
        assertEquals(GameSettings.TRUCK_BASE_SPEED, new PetrolTruck().getSpeed());
        assertEquals(GameSettings.TRUCK_BASE_SPEED, new LivestockTruck().getSpeed());
        assertEquals(GameSettings.TRUCK_BASE_SPEED, new GrainTruck().getSpeed());
        assertEquals(GameSettings.TRUCK_BASE_SPEED, new BreadTruck().getSpeed());
        assertEquals(GameSettings.TRUCK_BASE_SPEED, new MeatTruck().getSpeed());
    }
}
