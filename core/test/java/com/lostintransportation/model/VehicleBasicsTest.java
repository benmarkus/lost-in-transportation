package com.lostintransportation.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.GameSettings;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Bus;
import com.lostintransportation.model.vehicles.OreTruck;

class VehicleBasicsTest {
    @Test
    void routeCanBeStagedAndActivated() {
        OreTruck truck = new OreTruck();
        Route first = new Route(List.of(new Station(), new Station()));
        Route next = new Route(List.of(new Station(), new Station(), new Station()));
        truck.assignRoute(first);
        truck.assignRoute(next);
        assertSame(first, truck.getRoute());
        assertSame(next, truck.getPendingRoute());
        truck.activatePendingRoute();
        assertSame(next, truck.getRoute());
        assertNull(truck.getPendingRoute());
    }

    @Test
    void emptyRouteIsIgnored() {
        Bus bus = new Bus();
        bus.assignRoute(new Route(List.of()));
        assertFalse(bus.hasRoute());
        assertFalse(bus.hasPendingRoute());
    }

    @Test
    void truckUpgradeChangesLevelAndCost() {
        OreTruck truck = new OreTruck();
        truck.upgrade();
        assertEquals(2, truck.getLevel().getCurrent());
        assertEquals(GameSettings.TRUCK_PURCHASE_PRICE, truck.getPurchasePrice());
        assertTrue(GameSettings.TRUCK_BASE_MAINTENANCE_COST.toLong() < truck.getMaintenanceCost().toLong());
    }

    @Test
    void vehiclesOnlyTraverseRoadTiles() {
        Bus bus = new Bus();
        assertTrue(bus.canTraverse(new Tile(0, 0, new Road())));
        assertFalse(bus.canTraverse(new Tile(0, 0, new Barren())));
    }

    @Test
    void goodsStorageRespectsAllowedTypes() {
        Bus bus = new Bus();
        bus.storeGoods(new Goods(GoodsType.PERSONNEL, 3));
        assertEquals(3, bus.takeGoods(GoodsType.PERSONNEL).getAmount());
    }

    @Test
    void activatePendingRouteWithoutPendingIsSafe() {
        Bus bus = new Bus();
        bus.activatePendingRoute();
        assertFalse(bus.hasPendingRoute());
        assertFalse(bus.hasRoute());
    }

    @Test
    void busDescribeContainsTypeAndState() {
        Bus bus = new Bus();
        assertTrue(bus.describe().get(0).value().startsWith("Bus-"));
        assertEquals("IDLE", bus.describe().get(6).value());
    }

    @Test
    void busUpgradeChangesLevelAndCost() {
        Bus bus = new Bus();
        bus.upgrade();
        assertEquals(2, bus.getLevel().getCurrent());
        assertTrue(GameSettings.BUS_BASE_MAINTENANCE_COST.toLong() < bus.getMaintenanceCost().toLong());
    }

    @Test
    void vehicleHasInitialStorageCapacity() {
        Bus bus = new Bus();
        OreTruck truck = new OreTruck();
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, bus.getStorageCapacity());
        assertEquals(GameSettings.VEHICLE_BASE_CAPACITY, truck.getStorageCapacity());
    }

    @Test
    void busUpgradeGrowsStorageCapacity() {
        Bus bus = new Bus();
        int before = bus.getStorageCapacity();
        bus.upgrade();
        assertTrue(bus.getStorageCapacity() > before);
        assertEquals((int) (GameSettings.VEHICLE_BASE_CAPACITY * GameSettings.VEHICLE_STORAGE_CAPACITY_FACTOR), bus.getStorageCapacity());
    }

    @Test
    void truckUpgradeGrowsStorageCapacity() {
        OreTruck truck = new OreTruck();
        int before = truck.getStorageCapacity();
        truck.upgrade();
        assertTrue(truck.getStorageCapacity() > before);
        assertEquals((int) (GameSettings.VEHICLE_BASE_CAPACITY * GameSettings.VEHICLE_STORAGE_CAPACITY_FACTOR), truck.getStorageCapacity());
    }

    @Test
    void storageDoesNotExceedCapacity() {
        Bus bus = new Bus();
        int cap = bus.getStorageCapacity();
        bus.storeGoods(new Goods(GoodsType.PERSONNEL, cap + 100));
        assertEquals(cap, bus.takeGoods(GoodsType.PERSONNEL).getAmount());
    }
}

