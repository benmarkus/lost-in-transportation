package com.lostintransportation.config;

import com.lostintransportation.model.GameState;

import java.io.ObjectStreamClass;
import java.time.Duration;
import java.time.LocalDate;
import java.time.Month;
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

    public static final int STARTING_CAPITAL = 10_000;
    public static final int CITY_STARTING_POP_MIN = 5_000;
    public static final int CITY_STARTING_POP_MAX = 10_000;
    public static final int CITY_MAX_POPULATION = 10_000;
    public static final int CITY_POPULATION_GROWTH_STEP = 50;
    public static final double CITY_BASE_POP_GROWTH_CHANCE = 0.01;
    public static final double CITY_CARGO_TRAFFIC_GROWTH_BONUS = 0.05;
    public static final double CITY_PASSENGER_TRAFFIC_GROWTH_BONUS = 0.03;
    public static final int CITY_REGULAR_TRAFFIC_STREAK_TICKS = 3;
    public static final double CITY_REGULAR_CARGO_GROWTH_BONUS = 0.03;
    public static final double CITY_REGULAR_PASSENGER_GROWTH_BONUS = 0.02;
    public static final double CITY_SPREAD_CHANCE_AT_MAX_POPULATION = 0.05;
    public static final float CITY_COMPONENT_GROWTH_FACTOR = 1.10f;
    public static final int ROAD_PURCHASE_PRICE = 120;
    public static final int FOREST_ROAD_COST_MULTIPLIER = 2;
    public static final int ROAD_MAINTENANCE_COST = 8;
    public static final int STATION_PURCHASE_PRICE = 600;
    public static final int STATION_MAINTENANCE_COST = 40;
    public static final int TRUCK_PURCHASE_PRICE = 3_000;
    public static final int TRUCK_MAINTENANCE_COST = 500;
    public static final int BUS_PURCHASE_PRICE = 4_000;
    public static final int BUS_MAINTENANCE_COST = 700;
    public static final int UPGRADE_SPEED_INCREMENT = 1;
    public static final double UPGRADE_MAINTENANCE_MULTIPLIER = 1.2;
    public static final double UPGRADE_COST_RATIO = 0.25;

    public static final int GOODS_BASE_VALUE_PERSONNEL = 50;
    public static final int GOODS_BASE_VALUE_ORE       = 30;
    public static final int GOODS_BASE_VALUE_CRUDE_OIL = 40;
    public static final int GOODS_BASE_VALUE_GRAIN     = 20;
    public static final int GOODS_BASE_VALUE_LIVESTOCK = 35;
    public static final int GOODS_BASE_VALUE_METAL     = 60;
    public static final int GOODS_BASE_VALUE_PETROL    = 55;
    public static final int GOODS_BASE_VALUE_BREAD     = 25;
    public static final int GOODS_BASE_VALUE_MEAT      = 45;

    public static final float GOODS_DEFAULT_PRODUCTION_RATE_PERSONNEL = 1.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_ORE       = 2.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_CRUDE_OIL = 1.5f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_GRAIN     = 3.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_LIVESTOCK = 1.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_METAL     = 1.5f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_PETROL    = 1.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_BREAD     = 2.0f;
    public static final float GOODS_DEFAULT_PRODUCTION_RATE_MEAT      = 1.0f;

    public static final LocalDate STARTING_DATE  = LocalDate.of(2026, Month.JANUARY, 01);
    public static final int TICKS_PER_MONTH = 240; // 30 days * 24 hours / 3 hours per tick
    public static final Duration  TICK_DURATION  = Duration.ofHours((30*24)/TICKS_PER_MONTH); // 3 hours per tick

    public static final int FOREST_MAX_LEVEL = 4;
    public static final int FOREST_MIN_SPREAD_LEVEL = 3;
    // Temporarily increased for gameplay testing so forest levels are visible quickly.
    public static final double FOREST_GROWTH_CHANCE_LEVEL_1 = 0.12;
    public static final double FOREST_GROWTH_CHANCE_LEVEL_2 = 0.09;
    // Keep level 3 growth clearly noticeable so forests can still grow to level 4.
    public static final double FOREST_GROWTH_CHANCE_LEVEL_3 = 0.14;
    public static final double FOREST_SPREAD_CHANCE_AT_MAX_LEVEL = 0.08;

    public static final float MUSIC_DEFAULT_VOLUME    = 0.5f;
    public static final String   AUDIO_PREFERENCES_NAME  = "lost-in-transportation-audio";
    public static final String   AUDIO_VOLUME_KEY        = "musicVolume";
    public static final String[] MUSIC_TRACKLIST_PATHS = {
        AssetPaths.MUSIC_TRACK_BEEP4,
        AssetPaths.MUSIC_TRACK_ITALIAN
    };

    // Tile type int values (used by Grid constructor and pixelmap loader)
    public static final int TILE_CODE_WATER    = -1;
    public static final int TILE_CODE_BARREN   =  0;
    public static final int TILE_CODE_MOUNTAIN =  1;
    public static final int TILE_CODE_CITY     =  2;
    public static final int TILE_CODE_MINE     =  3;
    public static final int TILE_CODE_FACTORY  =  4;
    public static final int TILE_CODE_FARM     =  5;
    public static final int TILE_CODE_BAKERY   =  6;
    public static final int TILE_CODE_BUTCHERY =  7;
    public static final int TILE_CODE_ROAD     =  8;

    // Pixelmap color → tile mapping (RGBA8888 format)
    // TODO: temprorary llm generated colors, ADJUST TO MINIMAP BRANCH
    public static final int PIXELMAP_COLOR_WATER    = 0x0000FFFF;
    public static final int PIXELMAP_COLOR_BARREN   = 0x00FF00FF;
    public static final int PIXELMAP_COLOR_MOUNTAIN = 0x888888FF;
    public static final int PIXELMAP_COLOR_CITY     = 0xFF0000FF;
    public static final int PIXELMAP_COLOR_MINE     = 0xFF8800FF;
    public static final int PIXELMAP_COLOR_FACTORY  = 0xAA00FFFF;
    public static final int PIXELMAP_COLOR_FARM     = 0xFFFF00FF;
    public static final int PIXELMAP_COLOR_BAKERY   = 0xFFAA00FF;
    public static final int PIXELMAP_COLOR_BUTCHERY = 0x880000FF;
    public static final int PIXELMAP_COLOR_ROAD     = 0x444444FF;

    // Shorthands for DUMMY_TILE_MAP readability
    private static final int W  = TILE_CODE_WATER;
    private static final int B  = TILE_CODE_BARREN;
    private static final int M  = TILE_CODE_MOUNTAIN;
    private static final int C  = TILE_CODE_CITY;
    private static final int MI = TILE_CODE_MINE;
    private static final int FA = TILE_CODE_FACTORY;
    private static final int FR = TILE_CODE_FARM;
    private static final int BA = TILE_CODE_BAKERY;
    private static final int BU = TILE_CODE_BUTCHERY;
    private static final int R  = TILE_CODE_ROAD;
    private static final int FO =  9; // forest

    // @formatter:off
    public static final int[][] DUMMY_TILE_MAP = {
        { FO, FO, FO, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { FO, FO, B, B, B, B, B, B, B, B, B, B, B, R, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { FO, B, B, B, B, B, B, B, B, B, R, R, R, R, B, B, B, B, B, B, B, B, B, B, B, B, B, M, M, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, R, R, R, R, R, B, R, B, R, R, B, B, B, B, B, B, B, B, B, B, B, M, M, M, M, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, R, C, C, C, R, R, R, R, R, B, B, B, B, B, B, B, B, B, B, B, M, M, M, M, M, M, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, R, C, C, C, R, B, B, R, R, B, B, B, B, B, B, B, B, B, B, B, M, M, M, M, M, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, R, C, C, C, R, B, B, R, B, B, B, R, B, B, B, B, B, B, B, M, M, M, M, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, R, R, R, R, R, R, R, R, R, R, R, R, R, R, R, R, B, B, B, M, M, M, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, R, R, R, R, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, R, B, B, B, B, R, MI, MI, R, B, B, B, B, M, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, R, FA, FA, R, B, B, B },
        { B, B, B, B, B, R, B, B, B, B, B, B, R, B, B, B, B, R, MI, MI, R, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, R, FA, FA, R, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, R, B, B, B, B, R, R, R, R, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, R, R, R, R, B, B },
        { B, B, B, B, B, B, B, B, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, W, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, W, W, W, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, W, W, W, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, W, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, C, C, C, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, C, C, C, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, C, C, C, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, R, R, R, R, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, R, FR, FR, R, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, R, FR, FR, R, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, R, R, R, R, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, BA, B, B, B, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, B, B, B, B, B, B, B, B, B, B, B, M, M, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, W, W, W, B, B, B, B, B, B, B, B, B, B, M, M, M, M, M, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, W, W, W, W, W, B, B, B, B, B, B, B, B, B, M, M, M, M, M, M, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, M, M, M, M, M, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, M, M, M, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, M, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, BU, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, W, B, B, B, B, B, B, B, B, C, C, C, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, W, W, W, B, B, B, B, B, B, B, C, C, C, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, W, W, B, B, B, B, B, B, B, B, C, C, C, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, W, W, W, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
    };
    // @formatter:on

    // unexecutable constructor on purpose
    private GameSettings() {
        throw new IllegalStateException();
    }
}
