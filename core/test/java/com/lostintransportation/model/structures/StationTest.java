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
    void incomingAndOutgoingUpdatesCurrentVehicle() {
        Station station = new Station();
        Truck truck = new Truck();
        station.handleIncomingVehicle(truck);
        assertSame(truck, station.getCurrentVehicle());
        station.handleOutgoingVehicle();
        assertNull(station.getCurrentVehicle());
    }

    @Test
    void describeContainsMaintenanceCost() {
        Station station = new Station();
        assertEquals("Maintenance cost", station.describe().get(0).name());
        assertEquals(Station.maintenanceCost().toString(), station.describe().get(0).value());
        assertEquals(Station.price(), station.getPurchasePrice());
        assertEquals(Station.maintenanceCost(), station.getMaintenanceCost());
        assertNotNull(station.getId());
    }

    @Test
    void serveVehicleWithoutVehicleIsSafe() {
        Station station = new Station();
        Factory factory = new Factory("F");
        station.setEconomySite(factory);
        station.serveVehicle();
        assertNull(station.getCurrentVehicle());
    }

    @Test
    void serveVehicleWithoutSiteIsSafe() {
        Station station = new Station();
        Truck truck = new Truck();
        station.handleIncomingVehicle(truck);
        station.serveVehicle();
        assertSame(truck, station.getCurrentVehicle());
    }

    @Test
    void serveVehicleUnloadsInputAndLoadsOutput() {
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
