package com.lostintransportation.model.structures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.lostintransportation.model.Goods;
import com.lostintransportation.model.enums.GoodsType;
import com.lostintransportation.model.structures.economysites.Factory;
import com.lostintransportation.model.vehicles.Truck;

class StationTest {
    @Test
    void incoming_and_outgoing_updates_current_vehicle() {
        Station station = new Station();
        Truck truck = new Truck();
        station.handleIncomingVehicle(truck);
        assertSame(truck, station.getCurrentVehicle());
        station.handleOutgoingVehicle();
        assertNull(station.getCurrentVehicle());
    }

    @Test
    void describe_contains_maintenance_cost() {
        Station station = new Station();
        assertEquals("Maintenance cost", station.describe().get(0).name());
        assertEquals(Station.maintenanceCost().toString(), station.describe().get(0).value());
        assertNotNull(station.getId());
    }

    @Test
    void serve_vehicle_unloads_input_and_loads_output() {
        Station station = new Station();
        Factory factory = new Factory("F");
        Truck truck = new Truck();
        truck.storeGoods(new Goods(GoodsType.ORE, 4));
        factory.tick();
        station.setEconomySite(factory);
        station.handleIncomingVehicle(truck);

        station.serveVehicle();

        assertEquals(0, truck.takeGoods(GoodsType.ORE).getAmount());
        assertEquals(4, factory.getInputView().get(GoodsType.ORE).getAmount());
        int metal = truck.takeGoods(GoodsType.METAL).getAmount();
        int petrol = truck.takeGoods(GoodsType.PETROL).getAmount();
        assertTrue(metal > 0);
        assertTrue(petrol > 0);
    }
}
