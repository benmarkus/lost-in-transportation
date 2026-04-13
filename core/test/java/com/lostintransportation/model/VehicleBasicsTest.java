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
    void route_can_be_staged_and_activated() {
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
    void empty_route_is_ignored() {
        Bus bus = new Bus();
        bus.assignRoute(new Route(List.of()));
        assertFalse(bus.hasRoute());
        assertFalse(bus.hasPendingRoute());
    }

    @Test
    void truck_upgrade_changes_level_and_cost() {
        Truck truck = new Truck();
        truck.upgrade();
        assertEquals(2, truck.getLevel());
        assertEquals(Truck.price(), truck.getPurchasePrice());
        assertTrue(Truck.maintenanceCost().toLong() < truck.getMaintenanceCost().toLong());
    }

    @Test
    void vehicles_only_traverse_road_tiles() {
        Bus bus = new Bus();
        assertTrue(bus.canTraverse(new Tile(new Road())));
        assertFalse(bus.canTraverse(new Tile(new Barren())));
    }

    @Test
    void goods_storage_respects_allowed_types() {
        Bus bus = new Bus();
        bus.storeGoods(new Goods(GoodsType.PERSONNEL, 3));
        assertEquals(3, bus.takeGoods(GoodsType.PERSONNEL).getAmount());
    }
}
