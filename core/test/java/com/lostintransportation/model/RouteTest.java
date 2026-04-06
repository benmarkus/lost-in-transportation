package com.lostintransportation.model;

import com.lostintransportation.model.structures.Station;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class RouteTest {

    @Test
    void closeWithReturnPath_appendsReversePathForNonCircularRoute() {
        Station a = new Station();
        Station b = new Station();
        Station c = new Station();

        Route route = new Route(List.of(a, b, c));
        route.closeWithReturnPath();

        assertEquals(5, route.size());
        assertSame(a, route.getStations().get(0));
        assertSame(b, route.getStations().get(1));
        assertSame(c, route.getStations().get(2));
        assertSame(b, route.getStations().get(3));
        assertSame(a, route.getStations().get(4));
    }

    @Test
    void closeWithReturnPath_keepsCircularRouteUnchanged() {
        Station a = new Station();
        Station b = new Station();

        Route route = new Route(List.of(a, b, a));
        route.closeWithReturnPath();

        assertEquals(3, route.size());
        assertSame(a, route.getStations().get(0));
        assertSame(b, route.getStations().get(1));
        assertSame(a, route.getStations().get(2));
    }
}
