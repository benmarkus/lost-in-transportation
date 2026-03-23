package com.lostintransportation.model;

import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.economysites.Bakery;
import com.lostintransportation.model.structures.economysites.Butchery;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.model.structures.economysites.Factory;
import com.lostintransportation.model.structures.economysites.Farm;
import com.lostintransportation.model.structures.economysites.Mine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GridEconomySiteTest {

    // 0=barren, 2=city, 3=mine, 4=factory, 5=farm, 6=bakery, 7=butchery

    @Test
    void adjacentCityTiles_shareTheSameCityInstance() {
        // 3x3 city block starting at (0,0)
        int[][] map = {
            { 2, 2, 2, 0 },
            { 2, 2, 2, 0 },
            { 2, 2, 2, 0 },
            { 0, 0, 0, 0 },
        };
        Grid grid = new Grid(map);
        EconomySite anchor = (EconomySite) grid.getTileAt(0, 0).getStructure();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                assertSame(anchor, grid.getTileAt(r, c).getStructure());
            }
        }
    }

    @Test
    void separateCityBlocks_getDistinctInstances() {
        int[][] map = {
            { 2, 2, 2, 0, 0, 0, 0 },
            { 2, 2, 2, 0, 0, 0, 0 },
            { 2, 2, 2, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 2, 2, 2 },
            { 0, 0, 0, 0, 2, 2, 2 },
            { 0, 0, 0, 0, 2, 2, 2 },
        };
        Grid grid = new Grid(map);
        EconomySite city1 = (EconomySite) grid.getTileAt(0, 0).getStructure();
        EconomySite city2 = (EconomySite) grid.getTileAt(3, 4).getStructure();
        assertNotSame(city1, city2);
        assertInstanceOf(City.class, city1);
        assertInstanceOf(City.class, city2);
    }

    @Test
    void cityOccupies3x3Block_andNeighborIsUnaffected() {
        int[][] map = {
            { 2, 2, 2, 0 },
            { 2, 2, 2, 0 },
            { 2, 2, 2, 0 },
            { 0, 0, 0, 0 },
        };
        Grid grid = new Grid(map);
        assertInstanceOf(City.class, grid.getTileAt(0, 0).getStructure());
        assertInstanceOf(Barren.class, grid.getTileAt(0, 3).getStructure());
        assertInstanceOf(Barren.class, grid.getTileAt(3, 0).getStructure());
    }

    @Test
    void facilityTiles_occupy2x2Block_withSameInstance() {
        int[][] map = {
            { 3, 0 },
            { 0, 0 },
        };
        Grid grid = new Grid(map);
        EconomySite anchor = (EconomySite) grid.getTileAt(0, 0).getStructure();
        assertSame(anchor, grid.getTileAt(0, 0).getStructure());
        assertSame(anchor, grid.getTileAt(0, 1).getStructure());
        assertSame(anchor, grid.getTileAt(1, 0).getStructure());
        assertSame(anchor, grid.getTileAt(1, 1).getStructure());
    }

    @Test
    void mineTile_createsMineInstance() {
        Grid grid = new Grid(new int[][]{{ 3, 0 }, { 0, 0 }});
        assertInstanceOf(Mine.class, grid.getTileAt(0, 0).getStructure());
    }

    @Test
    void factoryTile_createsFactoryInstance() {
        Grid grid = new Grid(new int[][]{{ 4, 0 }, { 0, 0 }});
        assertInstanceOf(Factory.class, grid.getTileAt(0, 0).getStructure());
    }

    @Test
    void farmTile_createsFarmInstance() {
        Grid grid = new Grid(new int[][]{{ 5, 0 }, { 0, 0 }});
        assertInstanceOf(Farm.class, grid.getTileAt(0, 0).getStructure());
    }

    @Test
    void bakeryTile_createsBakeryInstance() {
        Grid grid = new Grid(new int[][]{{ 6, 0 }, { 0, 0 }});
        assertInstanceOf(Bakery.class, grid.getTileAt(0, 0).getStructure());
    }

    @Test
    void butcheryTile_createsButcheryInstance() {
        Grid grid = new Grid(new int[][]{{ 7, 0 }, { 0, 0 }});
        assertInstanceOf(Butchery.class, grid.getTileAt(0, 0).getStructure());
    }

    @Test
    void getEconomySites_containsOneEntryPerCityGroupAndFacility() {
        // 1 city (3x3), 1 mine (2x2), rest barren
        int[][] map = {
            { 2, 2, 2, 0, 0, 0 },
            { 2, 2, 2, 0, 3, 0 },
            { 2, 2, 2, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0 },
        };
        Grid grid = new Grid(map);
        assertEquals(2, grid.getEconomySites().size());
    }
}
