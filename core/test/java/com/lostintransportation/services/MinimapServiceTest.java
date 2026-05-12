package com.lostintransportation.services;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.structures.Bakery;
import com.lostintransportation.model.structures.Barren;
import com.lostintransportation.model.structures.Butchery;
import com.lostintransportation.model.structures.City;
import com.lostintransportation.model.structures.Factory;
import com.lostintransportation.model.structures.Farm;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.model.structures.Mine;
import com.lostintransportation.model.structures.Mountain;
import com.lostintransportation.model.structures.Road;
import com.lostintransportation.model.structures.Water;
import org.junit.jupiter.api.Test;

class MinimapServiceTest {
  @Test
  void colorForSiteColors() {
    assertSame(
        ViewSettings.MINIMAP_CITY_COLOR, MinimapService.colorFor(new Tile(0, 0, new City("City"))));
    assertSame(
        ViewSettings.MINIMAP_MINE_COLOR, MinimapService.colorFor(new Tile(0, 0, new Mine("Mine"))));
    assertSame(
        ViewSettings.MINIMAP_FACTORY_COLOR,
        MinimapService.colorFor(new Tile(0, 0, new Factory("Factory"))));
    assertSame(
        ViewSettings.MINIMAP_FARM_COLOR, MinimapService.colorFor(new Tile(0, 0, new Farm("Farm"))));
    assertSame(
        ViewSettings.MINIMAP_BAKERY_COLOR,
        MinimapService.colorFor(new Tile(0, 0, new Bakery("Bakery"))));
    assertSame(
        ViewSettings.MINIMAP_BUTCHERY_COLOR,
        MinimapService.colorFor(new Tile(0, 0, new Butchery("Butchery"))));
  }

  @Test
  void colorForForestLevels() {
    assertSame(
        ViewSettings.MINIMAP_FOREST_COLOR_1,
        MinimapService.colorFor(new Tile(0, 0, new Forest(1))));
    assertSame(
        ViewSettings.MINIMAP_FOREST_COLOR_2,
        MinimapService.colorFor(new Tile(0, 0, new Forest(2))));
    assertSame(
        ViewSettings.MINIMAP_FOREST_COLOR_3,
        MinimapService.colorFor(new Tile(0, 0, new Forest(3))));
    assertSame(
        ViewSettings.MINIMAP_FOREST_COLOR_4,
        MinimapService.colorFor(new Tile(0, 0, new Forest(4))));
  }

  @Test
  void colorForTerrainColors() {
    assertSame(
        ViewSettings.MINIMAP_ROAD_COLOR, MinimapService.colorFor(new Tile(0, 0, new Road())));
    assertSame(
        ViewSettings.MINIMAP_WATER_COLOR, MinimapService.colorFor(new Tile(0, 0, new Water())));
    assertSame(
        ViewSettings.MINIMAP_MOUNTAIN_COLOR,
        MinimapService.colorFor(new Tile(0, 0, new Mountain())));
    assertSame(
        ViewSettings.MINIMAP_FIELD_COLOR, MinimapService.colorFor(new Tile(0, 0, new Barren())));
  }
}
