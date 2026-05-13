package com.lostintransportation.model.vehicles;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.lostintransportation.controller.interfaces.VehicleMovementContext;
import com.lostintransportation.model.Route;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Station;
import com.lostintransportation.model.vehicles.statemachine.IdleVehicleState;
import com.lostintransportation.model.vehicles.statemachine.LoadingVehicleState;
import com.lostintransportation.model.vehicles.statemachine.ReroutingVehicleState;
import com.lostintransportation.model.vehicles.statemachine.TravelingVehicleState;
import com.lostintransportation.model.vehicles.statemachine.VehicleState;

class VehicleStateMachineTest {

    private OreTruck truck;
    private Station stationA;
    private Station stationB;
    private Tile tileA;
    private Tile tileB;
    private Tile tileMiddle;

    @BeforeEach
    void setUp() {
        truck = new OreTruck();

        Road roadA = new Road();
        Road roadMiddle = new Road();
        Road roadB = new Road();

        tileA      = new Tile(0, 0, roadA);
        tileMiddle = new Tile(1, 0, roadMiddle);
        tileB      = new Tile(2, 0, roadB);

        stationA = new Station();
        stationB = new Station();
        roadA.addStation(stationA);
        roadB.addStation(stationB);
    }

    private VehicleMovementContext contextWith(Tile tileForA, Tile tileForB, List<Tile> path) {
        return new VehicleMovementContext() {
            @Override
            public Tile getTileForStation(Station station) {
                if (station == stationA) return tileForA;
                if (station == stationB) return tileForB;
                return null;
            }

            @Override
            public List<Tile> findPath(Tile from, Tile to, Vehicle vehicle) {
                return path;
            }
        };
    }

    // ── IDLE ────────────────────────────────────────────────────────────────

    @Test
    void idleStaysIdleWithNoRoute() {
        VehicleState next = new IdleVehicleState().advance(truck, contextWith(tileA, tileB, List.of()));
        assertInstanceOf(IdleVehicleState.class, next);
        assertEquals("IDLE", new IdleVehicleState().name());
    }

    @Test
    void idleStaysIdleWhenStationTileIsNull() {
        truck.assignRoute(new Route(List.of(stationA, stationB)));
        VehicleMovementContext ctx = contextWith(null, tileB, List.of());
        VehicleState next = new IdleVehicleState().advance(truck, ctx);
        assertInstanceOf(IdleVehicleState.class, next);
    }

    @Test
    void idleTransitionsToLoadingWhenRouteAndTilePresent() {
        truck.assignRoute(new Route(List.of(stationA, stationB)));
        VehicleState next = new IdleVehicleState().advance(truck, contextWith(tileA, tileB, List.of()));
        assertInstanceOf(LoadingVehicleState.class, next);
        assertSame(tileA, truck.getCurrentTile());
        assertEquals(0, truck.getRouteIndex());
    }

    // ── LOADING ─────────────────────────────────────────────────────────────

    @Test
    void loadingTransitionsToTravelingWhenPathFound() {
        truck.assignRoute(new Route(List.of(stationA, stationB)));
        truck.setCurrentTile(tileA);
        truck.setRouteIndex(0);

        List<Tile> path = List.of(tileA, tileMiddle, tileB);
        VehicleState next = new LoadingVehicleState().advance(truck, contextWith(tileA, tileB, path));
        assertInstanceOf(TravelingVehicleState.class, next);
        assertEquals(path, truck.getCurrentPath());
        assertEquals(0, truck.getPathIndex());
        assertEquals("LOADING", new LoadingVehicleState().name());
    }

    @Test
    void loadingStaysWhenNoPathFound() {
        truck.assignRoute(new Route(List.of(stationA, stationB)));
        truck.setCurrentTile(tileA);
        truck.setRouteIndex(0);

        VehicleState next = new LoadingVehicleState().advance(truck, contextWith(tileA, tileB, List.of()));
        assertInstanceOf(LoadingVehicleState.class, next);
    }

    @Test
    void loadingTransitionsToReroutingWhenPendingRoute() {
        Route active  = new Route(List.of(stationA, stationB));
        Route pending = new Route(List.of(stationB, stationA));
        truck.assignRoute(active);
        truck.assignRoute(pending);
        truck.setCurrentTile(tileA);
        truck.setRouteIndex(0);

        VehicleState next = new LoadingVehicleState().advance(truck, contextWith(tileA, tileB, List.of()));
        assertInstanceOf(ReroutingVehicleState.class, next);
    }

    @Test
    void loadingWrapsRouteIndexCorrectly() {
        truck.assignRoute(new Route(List.of(stationA, stationB)));
        truck.setCurrentTile(tileB);
        truck.setRouteIndex(1);

        List<Tile> path = List.of(tileB, tileMiddle, tileA);
        new LoadingVehicleState().advance(truck, contextWith(tileA, tileB, path));
        assertEquals(0, truck.getRouteIndex());
    }

    // ── TRAVELING ───────────────────────────────────────────────────────────

    @Test
    void travelingAdvancesPathIndex() {
        truck.assignRoute(new Route(List.of(stationA, stationB)));
        truck.setCurrentTile(tileA);
        List<Tile> path = List.of(tileA, tileMiddle, tileB);
        truck.setCurrentPath(path);
        truck.setPathIndex(0);

        VehicleState next = new TravelingVehicleState().advance(truck, contextWith(tileA, tileB, path));
        assertInstanceOf(TravelingVehicleState.class, next);
        assertEquals(1, truck.getPathIndex());
        assertEquals("TRAVELING", new TravelingVehicleState().name());
    }

    @Test
    void travelingTransitionsToLoadingAtDestination() {
        truck.assignRoute(new Route(List.of(stationA, stationB)));
        truck.setCurrentTile(tileMiddle);
        List<Tile> path = List.of(tileA, tileMiddle, tileB);
        truck.setCurrentPath(path);
        truck.setPathIndex(1);

        VehicleState next = new TravelingVehicleState().advance(truck, contextWith(tileA, tileB, path));
        assertInstanceOf(LoadingVehicleState.class, next);
    }

    // ── REROUTING ───────────────────────────────────────────────────────────

    @Test
    void reroutingTransitionsToTravelingWhenPathFound() {
        Route active  = new Route(List.of(stationA, stationB));
        Route pending = new Route(List.of(stationB, stationA));
        truck.assignRoute(active);
        truck.assignRoute(pending);
        truck.setCurrentTile(tileA);
        List<Tile> path = List.of(tileA, tileMiddle, tileB);

        VehicleState next = new ReroutingVehicleState().advance(truck, contextWith(tileA, tileB, path));
        assertInstanceOf(TravelingVehicleState.class, next);
        assertEquals("REROUTING", new ReroutingVehicleState().name());
    }

    @Test
    void reroutingStaysWhenNoPathFound() {
        Route active  = new Route(List.of(stationA, stationB));
        Route pending = new Route(List.of(stationB, stationA));
        truck.assignRoute(active);
        truck.assignRoute(pending);
        truck.setCurrentTile(tileA);

        VehicleState next = new ReroutingVehicleState().advance(truck, contextWith(tileA, tileB, List.of()));
        assertInstanceOf(ReroutingVehicleState.class, next);
    }

    @Test
    void reroutingTransitionsToLoadingWhenAlreadyAtFirstStation() {
        Route active  = new Route(List.of(stationA, stationB));
        Route pending = new Route(List.of(stationA, stationB));
        truck.assignRoute(active);
        truck.assignRoute(pending);
        truck.setCurrentTile(tileA);

        VehicleState next = new ReroutingVehicleState().advance(truck, contextWith(tileA, tileB, List.of()));
        assertInstanceOf(LoadingVehicleState.class, next);
    }

    @Test
    void reroutingDiscardsCargoAndActivatesPendingRoute() {
        Route active  = new Route(List.of(stationA, stationB));
        Route pending = new Route(List.of(stationB, stationA));
        truck.assignRoute(active);
        truck.assignRoute(pending);
        truck.setCurrentTile(tileA);
        List<Tile> path = List.of(tileA, tileMiddle, tileB);

        new ReroutingVehicleState().advance(truck, contextWith(tileA, tileB, path));
        assertSame(pending, truck.getRoute());
    }
}
