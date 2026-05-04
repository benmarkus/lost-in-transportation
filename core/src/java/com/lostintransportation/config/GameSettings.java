package com.lostintransportation.config;

import com.lostintransportation.model.GameState;
import com.lostintransportation.model.types.Level;

import java.io.ObjectStreamClass;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Month;

import com.lostintransportation.model.types.MoneyAmount;
import com.lostintransportation.model.types.Speed;
import java.time.format.DateTimeFormatter;

/**
 * Configurable game settings such as starting resources, and gameplay limits.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class GameSettings
{
    public static final DateTimeFormatter FILE_TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    public static final long SAVE_FORMAT_VERSION = ObjectStreamClass.lookup(GameState.class).getSerialVersionUID();

    // region Chrono
    public static final int         TICKS_PER_MONTH = 240; // 30 days * 24 hours / 3 hours per tick
    public static final Duration    TICK_DURATION   = Duration.ofHours((30 * 24)/TICKS_PER_MONTH); // 3 hours per tick
    public static final LocalDate   STARTING_DATE   = LocalDate.of(2026, Month.JANUARY, 01);
    // endregion

    // region Finances
    public static final long STARTING_CAPITAL  = 10_000;
    public static final int  MAX_TICKS_IN_DEBT = 100; /* change this later, idk about gamebalance */

    public static final MoneyAmount ROAD_PURCHASE_PRICE         = MoneyAmount.of(120);
    public static final MoneyAmount ROAD_MAINTENANCE_COST       = MoneyAmount.of(8);
    public static final int         FOREST_ROAD_COST_MULTIPLIER = 2;

    public static final MoneyAmount STATION_PURCHASE_PRICE   = MoneyAmount.of(600);
    public static final MoneyAmount STATION_MAINTENANCE_COST = MoneyAmount.of(40);

    public static final MoneyAmount TRUCK_PURCHASE_PRICE      = MoneyAmount.of(3_000);
    public static final MoneyAmount TRUCK_UPGRADE_COST        = MoneyAmount.of(1_500);
    public static final MoneyAmount TRUCK_BASE_MAINTENANCE_COST = MoneyAmount.of(500);
    public static final float TRUCK_MAINTENANCE_COST_INCREMENT_FACTOR = 1.3f;

    public static final MoneyAmount CRUDE_OIL_TRUCK_PURCHASE_PRICE         = MoneyAmount.of(3_500);
    public static final MoneyAmount CRUDE_OIL_TRUCK_UPGRADE_COST           = MoneyAmount.of(1_800);
    public static final MoneyAmount CRUDE_OIL_TRUCK_BASE_MAINTENANCE_COST  = MoneyAmount.of(550);

    public static final MoneyAmount LIVESTOCK_TRUCK_PURCHASE_PRICE        = MoneyAmount.of(3_200);
    public static final MoneyAmount LIVESTOCK_TRUCK_UPGRADE_COST          = MoneyAmount.of(1_600);
    public static final MoneyAmount LIVESTOCK_TRUCK_BASE_MAINTENANCE_COST = MoneyAmount.of(520);

    public static final MoneyAmount METAL_TRUCK_PURCHASE_PRICE        = MoneyAmount.of(3_800);
    public static final MoneyAmount METAL_TRUCK_UPGRADE_COST          = MoneyAmount.of(1_900);
    public static final MoneyAmount METAL_TRUCK_BASE_MAINTENANCE_COST = MoneyAmount.of(600);

    public static final MoneyAmount PETROL_TRUCK_PURCHASE_PRICE        = MoneyAmount.of(3_500);
    public static final MoneyAmount PETROL_TRUCK_UPGRADE_COST          = MoneyAmount.of(1_750);
    public static final MoneyAmount PETROL_TRUCK_BASE_MAINTENANCE_COST = MoneyAmount.of(550);

    public static final MoneyAmount GRAIN_TRUCK_PURCHASE_PRICE        = MoneyAmount.of(2_500);
    public static final MoneyAmount GRAIN_TRUCK_UPGRADE_COST          = MoneyAmount.of(1_250);
    public static final MoneyAmount GRAIN_TRUCK_BASE_MAINTENANCE_COST = MoneyAmount.of(400);

    public static final MoneyAmount BREAD_TRUCK_PURCHASE_PRICE        = MoneyAmount.of(2_600);
    public static final MoneyAmount BREAD_TRUCK_UPGRADE_COST          = MoneyAmount.of(1_300);
    public static final MoneyAmount BREAD_TRUCK_BASE_MAINTENANCE_COST = MoneyAmount.of(420);

    public static final MoneyAmount MEAT_TRUCK_PURCHASE_PRICE        = MoneyAmount.of(2_900);
    public static final MoneyAmount MEAT_TRUCK_UPGRADE_COST          = MoneyAmount.of(1_450);
    public static final MoneyAmount MEAT_TRUCK_BASE_MAINTENANCE_COST = MoneyAmount.of(470);

    public static final MoneyAmount BUS_PURCHASE_PRICE      = MoneyAmount.of(4_000);
    public static final MoneyAmount BUS_UPGRADE_COST        = MoneyAmount.of(2_000);
    public static final MoneyAmount BUS_BASE_MAINTENANCE_COST = MoneyAmount.of(700);
    public static final float BUS_MAINTENANCE_COST_INCREMENT_FACTOR = 1.2f;

    public static final int GOODS_BASE_VALUE_PERSONNEL = 50;
    public static final int GOODS_BASE_VALUE_ORE       = 30;
    public static final int GOODS_BASE_VALUE_CRUDE_OIL = 40;
    public static final int GOODS_BASE_VALUE_GRAIN     = 20;
    public static final int GOODS_BASE_VALUE_LIVESTOCK = 35;
    public static final int GOODS_BASE_VALUE_METAL     = 60;
    public static final int GOODS_BASE_VALUE_PETROL    = 55;
    public static final int GOODS_BASE_VALUE_BREAD     = 25;
    public static final int GOODS_BASE_VALUE_MEAT      = 45;
    // endregion

    public static final Speed BUS_BASE_SPEED         = Speed.of(1);
    public static final Speed TRUCK_BASE_SPEED       = Speed.of(1);
    public static final int   UPGRADE_SPEED_INCREMENT = 1;

    // region Growth
    public static final int     CITY_POPULATION_GROWTH_STEP          = 50;
    public static final double  CITY_BASE_POP_GROWTH_CHANCE          = 0.01;
    public static final double  CITY_CARGO_TRAFFIC_GROWTH_BONUS      = 0.05;
    public static final double  CITY_PASSENGER_TRAFFIC_GROWTH_BONUS  = 0.03;
    public static final int     CITY_REGULAR_TRAFFIC_STREAK_TICKS    = 3;
    public static final double  CITY_REGULAR_CARGO_GROWTH_BONUS      = 0.03;
    public static final double  CITY_REGULAR_PASSENGER_GROWTH_BONUS  = 0.02;
    public static final double  CITY_SPREAD_CHANCE_AT_MAX_POPULATION = 0.025;
    public static final float   CITY_COMPONENT_GROWTH_FACTOR         = 1.10f;

    public static final int     FOREST_MAX_LEVEL                  = 4;
    public static final Level   FOREST_MIN_SPREAD_LEVEL           = Level.of(3);
    public static final double  FOREST_GROWTH_CHANCE_LEVEL_1      = 0.03;
    public static final double  FOREST_GROWTH_CHANCE_LEVEL_2      = 0.02;
    public static final double  FOREST_GROWTH_CHANCE_LEVEL_3      = 0.01;
    public static final double  FOREST_SPREAD_CHANCE_AT_MAX_LEVEL = 0.01;
    // endregion

    // region EconomyComponent
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_PERSONNEL = 1.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_ORE       = 2.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_CRUDE_OIL = 1.5f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_GRAIN     = 3.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_LIVESTOCK = 1.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_METAL     = 1.5f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_PETROL    = 1.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_BREAD     = 2.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_MEAT      = 1.0f;

    public static final int CITY_MAX_POPULATION = 10_000;
    public static final int CITY_STARTING_POP_MIN = 5_000;
    public static final int CITY_STARTING_POP_MAX = 10_000;

    public static final double CITY_NEED_LOW_PRIO  = 30.0;
    public static final double CITY_NEED_HIGH_PRIO = 60.0;
    public static final double CITY_NEED_MAIN      = 100.0;

    public static final double BASE_PRODUCTION   = 100.0;
    public static final double MAX_PRODUCTION    = 200.0;
    public static final double MIN_PRODUCTION    = 70.0;
    public static final double PRODUCTION_BUFFER = 20.0;

    public static final int IDLE_WEEKS_MIN = 4;
    public static final int IDLE_WEEKS_MAX = 6;
    public static final int PEAK_WEEKS_MIN = 6;
    public static final int PEAK_WEEKS_MAX = 8;
    // endregion

    // region Storage
    public static final float VEHICLE_STORAGE_CAPACITY_FACTOR  = 1.5f;
    public static final int VEHICLE_BASE_CAPACITY          = 100;
    public static final int ECONOMY_SITE_STORAGE_CAPACITY = 200;
    // endregion

    // region audio
    public static final float       MUSIC_DEFAULT_VOLUME    = 0.5f;
    public static final String      AUDIO_PREFERENCES_NAME  = "lost-in-transportation-audio";
    public static final String      AUDIO_VOLUME_KEY        = "musicVolume";
    private static final String[]    MUSIC_TRACKLIST_PATHS = {
        AssetPaths.MUSIC_TRACK_BEEP4,
        AssetPaths.MUSIC_TRACK_ITALIAN
    };

    public static String[] getMusicTracklistPaths() {
        return MUSIC_TRACKLIST_PATHS.clone();
    }

    // region map utils
    // Tile type int values (used by Grid constructor and pixelmap loader)
    public static final int TILE_CODE_WATER         = -1;
    public static final int TILE_CODE_BARREN        = 0;
    public static final int TILE_CODE_MOUNTAIN      = 1;
    public static final int TILE_CODE_CITY          = 2;
    public static final int TILE_CODE_MINE          = 3;
    public static final int TILE_CODE_FACTORY       = 4;
    public static final int TILE_CODE_FARM          = 5;
    public static final int TILE_CODE_BAKERY        = 6;
    public static final int TILE_CODE_BUTCHERY      = 7;
    public static final int TILE_CODE_ROAD          = 8;
    public static final int TILE_CODE_FOREST_LEVEL1 = 9;
    public static final int TILE_CODE_FOREST_LEVEL2 = 10;
    public static final int TILE_CODE_FOREST_LEVEL3 = 11;
    public static final int TILE_CODE_FOREST_LEVEL4 = 12;

    // Pixelmap color → tile mapping (RGBA8888 format)
    public static final int PIXELMAP_COLOR_WATER            = 0x2B5484FF; // ViewSettings.MINIMAP_WATER_COLOR
    public static final int PIXELMAP_COLOR_BARREN           = 0x259121FF; // ViewSettings.MINIMAP_FIELD_COLOR
    public static final int PIXELMAP_COLOR_MOUNTAIN         = 0x191919FF; // ViewSettings.MINIMAP_MOUNTAIN_COLOR
    public static final int PIXELMAP_COLOR_CITY             = 0xE07F33FF; // ViewSettings.MINIMAP_CITY_COLOR
    public static final int PIXELMAP_COLOR_MINE             = 0x7F4C19FF; // ViewSettings.MINIMAP_MINE_COLOR
    public static final int PIXELMAP_COLOR_FACTORY          = 0x723F99FF; // ViewSettings.MINIMAP_FACTORY_COLOR
    public static final int PIXELMAP_COLOR_FARM             = 0xF2F20CFF; // ViewSettings.MINIMAP_FARM_COLOR
    public static final int PIXELMAP_COLOR_BAKERY           = 0xF9B28CFF; // ViewSettings.MINIMAP_BAKERY_COLOR
    public static final int PIXELMAP_COLOR_BUTCHERY         = 0xB21919FF; // ViewSettings.MINIMAP_BUTCHERY_COLOR
    public static final int PIXELMAP_COLOR_ROAD             = 0x7F7F7FFF; // ViewSettings.MINIMAP_ROAD_COLOR
    public static final int PIXELMAP_COLOR_FOREST_LEVEL1    = 0x1A730AFF; // ViewSettings.MINIMAP_FOREST_COLOR_1
    public static final int PIXELMAP_COLOR_FOREST_LEVEL2    = 0x14590FFF; // ViewSettings.MINIMAP_FOREST_COLOR_2
    public static final int PIXELMAP_COLOR_FOREST_LEVEL3    = 0x0C400CFF; // ViewSettings.MINIMAP_FOREST_COLOR_3
    public static final int PIXELMAP_COLOR_FOREST_LEVEL4    = 0x072607FF; // ViewSettings.MINIMAP_FOREST_COLOR_4

    // Procedural map generation tuning
    public static final int PROCEDURAL_DEFAULT_MAP_SIZE = 128;
    public static final int PROCEDURAL_GENERATION_MAX_ATTEMPTS = 96;
    public static final int PROCEDURAL_SITE_PLACEMENT_ATTEMPTS = 2500;

    public static final double PROCEDURAL_WATER_EDGE_BIAS = 0.30;
    public static final double PROCEDURAL_WATER_THRESHOLD = 0.72;
    public static final double PROCEDURAL_MOUNTAIN_WATER_THRESHOLD = 0.16;
    public static final double PROCEDURAL_MOUNTAIN_FOREST_THRESHOLD = 0.40;
    public static final double PROCEDURAL_MOUNTAIN_THRESHOLD = 0.58;

    public static final int PROCEDURAL_CITY_COUNT = 7;
    public static final int PROCEDURAL_MINE_COUNT = 5;
    public static final int PROCEDURAL_FACTORY_COUNT = 5;
    public static final int PROCEDURAL_FARM_COUNT = 5;
    public static final int PROCEDURAL_BAKERY_COUNT = 5;
    public static final int PROCEDURAL_BUTCHERY_COUNT = 5;

    public static final int PROCEDURAL_SITE_CITY_PROXIMITY = 28;
    public static final int PROCEDURAL_MAX_SITE_DISTANCE_FROM_CITY = 30;
    public static final int PROCEDURAL_MIN_DISTANCE_WITH_CITY = 9;
    public static final int PROCEDURAL_MIN_DISTANCE_NON_CITY = 15;

    public static final double PROCEDURAL_FALLBACK_FOREST_CHANCE = 0.09;
    public static final int PROCEDURAL_FALLBACK_FOREST_LEVEL_COUNT = 4;
    // endregion

    // unexecutable constructor on purpose
    private GameSettings() { throw new IllegalStateException(); }
}
