package com.lostintransportation.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lostintransportation.config.GameSettings;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

class MapLoaderServiceTest {
  @Test
  void colorToTileIntKnownColors() {
    assertEquals(
        GameSettings.TILE_CODE_WATER, invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_WATER));
    assertEquals(
        GameSettings.TILE_CODE_MOUNTAIN,
        invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_MOUNTAIN));
    assertEquals(
        GameSettings.TILE_CODE_CITY, invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_CITY));
    assertEquals(
        GameSettings.TILE_CODE_MINE, invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_MINE));
    assertEquals(
        GameSettings.TILE_CODE_FACTORY, invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_FACTORY));
    assertEquals(
        GameSettings.TILE_CODE_FARM, invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_FARM));
    assertEquals(
        GameSettings.TILE_CODE_BAKERY, invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_BAKERY));
    assertEquals(
        GameSettings.TILE_CODE_BUTCHERY,
        invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_BUTCHERY));
    assertEquals(
        GameSettings.TILE_CODE_ROAD, invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_ROAD));
    assertEquals(
        GameSettings.TILE_CODE_FOREST_LEVEL1,
        invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_FOREST_LEVEL1));
    assertEquals(
        GameSettings.TILE_CODE_FOREST_LEVEL2,
        invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_FOREST_LEVEL2));
    assertEquals(
        GameSettings.TILE_CODE_FOREST_LEVEL3,
        invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_FOREST_LEVEL3));
    assertEquals(
        GameSettings.TILE_CODE_FOREST_LEVEL4,
        invokeColorToTileInt(GameSettings.PIXELMAP_COLOR_FOREST_LEVEL4));
  }

  @Test
  void colorToTileIntUnknownColor() {
    assertEquals(GameSettings.TILE_CODE_BARREN, invokeColorToTileInt(0x12345678));
  }

  private static int invokeColorToTileInt(int rgbaHex) {
    try {
      Method method = MapLoaderService.class.getDeclaredMethod("colorToTileInt", int.class);
      method.setAccessible(true);
      return (int) method.invoke(null, rgbaHex);
    } catch (ReflectiveOperationException e) {
      throw new AssertionError("Failed to invoke colorToTileInt via reflection", e);
    }
  }
}
