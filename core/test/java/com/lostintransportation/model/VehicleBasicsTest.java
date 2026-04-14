package com.lostintransportation.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.Bus;
import com.lostintransportation.model.vehicles.Truck;

class VehicleBasicsTest {
    @Test
    void routeCanBeStagedAndActivated() {
        Truck truck = new Truck();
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
        Truck truck = new Truck();
        truck.upgrade();
        assertEquals(2, truck.getLevel().getCurrent());
        assertEquals(Truck.price(), truck.getPurchasePrice());
        assertTrue(Truck.maintenanceCost().toLong() < truck.getMaintenanceCost().toLong());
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
        assertTrue(Bus.maintenanceCost().toLong() < bus.getMaintenanceCost().toLong());
    }
}

