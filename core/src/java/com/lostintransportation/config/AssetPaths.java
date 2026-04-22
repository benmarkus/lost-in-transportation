package com.lostintransportation.config;

import java.nio.file.Paths;
import java.nio.file.Path;

/**
 * Classpath paths to game asset files such as icons and images.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class AssetPaths
{
    private static final String APP_STORAGE_DIR_NAME = "LostInTransportation";
    public static final String SAVE_DIR_NAME = "saves";
    public static final String SAVE_EXTENSION = ".litsave";
    public static final Path SAVE_DIR = resolveSaveDir();

    public static final String FONT_MAIN             = "fonts/04B_30__.TTF";
    public static final String FONT_SECONDARY        = "fonts/Jersey20-Regular.ttf";

    public static final String WINDOW_ICON_COLORED   = "icons/LIT_vehicle_icon_color_64.png";
    public static final String WINDOW_ICON_NOCOLOR   = "icons/LIT_vehicle_icon_nocolor_64.png";
    public static final String WINDOW_ICON_WHITE     = "icons/LIT_vehicle_icon_white_64.png";

    public static final String VEHICLE_BUS_ISO_SHEET   = "sprites/vehicles/LIT_iso_bus_16dir.png";
    public static final String VEHICLE_TRUCK_ISO_SHEET = "sprites/vehicles/LIT_TRUCK_ORE_16dir.png";

    public static final String ICON_PAUSE        = "icons/LIT_icons_pausespeed.png";
    public static final String ICON_NORMAL_SPEED = "icons/LIT_icons_normalspeed.png";
    public static final String ICON_DOUBLE_SPEED = "icons/LIT_icons_doublespeed.png";
    public static final String ICON_QUAD_SPEED   = "icons/LIT_icons_quadspeed.png";

    public static final String GRASS_ISO_SPRITE      = "textures/LIT_grass_iso.png";
    public static final String GRASS_ISO_8DIR_SHEET  = "textures/LIT_grass_iso_8dir.png";
    public static final String WATER_ISO_SPRITE      = "textures/LIT_water_iso.png";
    public static final String WATER_ISO_8DIR_SHEET  = "textures/LIT_water_iso_8dir.png";
    public static final String MOUNTAIN_ISO_SPRITE   = "textures/LIT_mountain_iso.png";

    public static final String STATION_ISO_SPRITE     = "textures/LIT_station.png";
    public static final String CITY_ISO_SPRITE       = "textures/LIT_city_iso.png";
    public static final String FOREST_ISO_SPRITE     = "textures/LIT_forest_iso.png";
    public static final String FOREST1_ISO_SPRITE    = "textures/LIT_forest1_iso.png";
    public static final String FOREST2_ISO_SPRITE    = "textures/LIT_forest2_iso.png";
    public static final String FOREST3_ISO_SPRITE    = "textures/LIT_forest3_iso.png";
    public static final String FOREST4_ISO_SPRITE    = "textures/LIT_forest4_iso.png";
    public static final String FARM_ISO_SPRITE       = "textures/LIT_farm_iso.png";
    public static final String MINE_ISO_SPRITE       = "textures/LIT_mine_iso.png";
    public static final String FACTORY_ISO_SPRITE    = "textures/LIT_factory_iso.png";
    public static final String BAKERY_ISO_SPRITE    = "textures/LIT_bakery_iso.png";
    public static final String BUTCHERY_ISO_SPRITE    = "textures/LIT_butchery_iso.png";

    // PLACEHOLDER TEXTURES !!!
    public static final String FACILITY_ISO_SPRITE   = "textures/LIT_facility_iso.png";


    private static final String ROADS_PREFIX = "textures/roads/";

    /**
     * DISCLAIMER: Do not change the order of these paths.
     * <p>
     * This is an ordered array of paths, accessed by a specific bitmask during rendering.
     * <p>
     * Changing their order will mess up rendering.
     */
    private static final String[] ROAD_ISO_SPRITES = {
        ROADS_PREFIX + "LIT_iso_roadsingleton.png",
        ROADS_PREFIX + "LIT_iso_roadend_nw.png",
        ROADS_PREFIX + "LIT_iso_roadend_ne.png",
        ROADS_PREFIX + "LIT_iso_roadturn_nwne.png",
        ROADS_PREFIX + "LIT_iso_roadend_se.png",
        ROADS_PREFIX + "LIT_iso_roadstraight_senw.png",
        ROADS_PREFIX + "LIT_iso_roadturn_nese.png",
        ROADS_PREFIX + "LIT_iso_roadtsect_nenwse.png",
        ROADS_PREFIX + "LIT_iso_roadend_sw.png",
        ROADS_PREFIX + "LIT_iso_roadturn_swnw.png",
        ROADS_PREFIX + "LIT_iso_roadstraight_swne.png",
        ROADS_PREFIX + "LIT_iso_roadtsect_nenwsw.png",
        ROADS_PREFIX + "LIT_iso_roadturn_sesw.png",
        ROADS_PREFIX + "LIT_iso_roadtsect_nwswse.png",
        ROADS_PREFIX + "LIT_iso_roadtsect_neswse.png",
        ROADS_PREFIX + "LIT_iso_road4waysect.png",
    };

    public static String[] getRoadIsoSprites() { return ROAD_ISO_SPRITES.clone(); }

    public static final String ICON_GOODS_ORE       = "icons/LIT_icons_ore.png";
    public static final String ICON_GOODS_CRUDE_OIL = "icons/LIT_icons_crudeoil.png";
    public static final String ICON_GOODS_METAL     = "icons/LIT_icons_metal.png";
    public static final String ICON_GOODS_PETROL    = "icons/LIT_icons_petrol.png";
    public static final String ICON_GOODS_LIVESTOCK = "icons/LIT_icons_livestock.png";
    public static final String ICON_GOODS_GRAIN     = "icons/LIT_icons_grain.png";
    public static final String ICON_GOODS_BREAD     = "icons/LIT_icons_bread.png";
    public static final String ICON_GOODS_MEAT      = "icons/LIT_icons_meat.png";

    public static final String INCOME_ICON_POSITIVE = "icons/LIT_icons_income_positive.png";
    public static final String INCOME_ICON_NEGATIVE = "icons/LIT_icons_income_negative.png";
    public static final String INCOME_ICON_NEUTRAL  = "icons/LIT_icons_income_netural.png";
    public static final String ASSETS_ICON          = "icons/LIT_icons_assets.png";
    public static final String MONEY_ICON           = "icons/LIT_icons_money.png";
    public static final String PLAYER_ICON          = "icons/LIT_icons_player.png";

    public static final String DEFAULT_MAP = "maps/LIT_default_map_64x64.png";

    public static final String MUSIC_TRACK_ITALIAN  = "audio/music/italian.wav";
    public static final String MUSIC_TRACK_BEEP4    = "audio/music/beep4.wav";



    // unexecutable constructor on purpose
    private AssetPaths() { throw new IllegalStateException(); }

    private static Path resolveSaveDir() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.isBlank()) {
            return Paths.get(appData).resolve(APP_STORAGE_DIR_NAME).resolve(SAVE_DIR_NAME);
        }

        return Paths.get(System.getProperty("user.home"), ".lost-in-transportation", SAVE_DIR_NAME);
    }
}
