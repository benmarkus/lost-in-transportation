package com.lostintransportation.services;

import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.economysites.Bakery;
import com.lostintransportation.model.structures.economysites.Butchery;
import com.lostintransportation.model.structures.economysites.City;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.model.structures.economysites.Factory;
import com.lostintransportation.model.structures.economysites.Farm;
import com.lostintransportation.model.structures.economysites.Mine;

class MinimapServiceTest
{
    @Test
    void colorFor_siteColors() {
        assertSame(ViewSettings.MINIMAP_CITY_COLOR, MinimapService.colorFor(new Tile(new City("City"))));
        assertSame(ViewSettings.MINIMAP_MINE_COLOR, MinimapService.colorFor(new Tile(new Mine("Mine"))));
        assertSame(ViewSettings.MINIMAP_FACTORY_COLOR, MinimapService.colorFor(new Tile(new Factory("Factory"))));
        assertSame(ViewSettings.MINIMAP_FARM_COLOR, MinimapService.colorFor(new Tile(new Farm("Farm"))));
        assertSame(ViewSettings.MINIMAP_BAKERY_COLOR, MinimapService.colorFor(new Tile(new Bakery("Bakery"))));
        assertSame(ViewSettings.MINIMAP_BUTCHERY_COLOR, MinimapService.colorFor(new Tile(new Butchery("Butchery"))));

        EconomySite genericSite = new EconomySite("Generic") {};
        assertSame(ViewSettings.MINIMAP_SITE_COLOR, MinimapService.colorFor(new Tile(genericSite)));
    }

    @Test
    void colorFor_forestLevels() {
        assertSame(ViewSettings.MINIMAP_FOREST_COLOR_1, MinimapService.colorFor(new Tile(new Forest(1))));
        assertSame(ViewSettings.MINIMAP_FOREST_COLOR_2, MinimapService.colorFor(new Tile(new Forest(2))));
        assertSame(ViewSettings.MINIMAP_FOREST_COLOR_3, MinimapService.colorFor(new Tile(new Forest(3))));
        assertSame(ViewSettings.MINIMAP_FOREST_COLOR_4, MinimapService.colorFor(new Tile(new Forest(4))));
    }

    @Test
    void colorFor_terrainColors() {
        assertSame(ViewSettings.MINIMAP_ROAD_COLOR, MinimapService.colorFor(new Tile(new Road())));
        assertSame(ViewSettings.MINIMAP_WATER_COLOR, MinimapService.colorFor(new Tile(new Barren(), SurfaceType.WATER)));
        assertSame(ViewSettings.MINIMAP_MOUNTAIN_COLOR, MinimapService.colorFor(new Tile(new Barren(), SurfaceType.MOUNTAIN)));
        assertSame(ViewSettings.MINIMAP_FIELD_COLOR, MinimapService.colorFor(new Tile(new Barren(), SurfaceType.FIELD)));
    }
}
