package com.lostintransportation.config;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Month;

import com.lostintransportation.model.types.MoneyAmount;

/**
 * Configurable game settings such as starting resources, and gameplay limits.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class GameSettings
{
    public static final long STARTING_CAPITAL = 10_000;
    public static final int MAX_TICKS_IN_DEBT = 100; /* change this later, idk about gamebalance */

    public static final MoneyAmount ROAD_PURCHASE_PRICE    = MoneyAmount.of(120);
    public static final MoneyAmount STATION_PURCHASE_PRICE = MoneyAmount.of(600);

    public static final MoneyAmount TRUCK_PURCHASE_PRICE = MoneyAmount.of(3_000);
    public static final MoneyAmount TRUCK_UPGRADE_COST   = MoneyAmount.of(1_500);
    public static final MoneyAmount BUS_PURCHASE_PRICE   = MoneyAmount.of(4_000);
    public static final MoneyAmount BUS_UPGRADE_COST     = MoneyAmount.of(2_000);

    public static final MoneyAmount ROAD_MAINTENANCE_COST    = MoneyAmount.of(8);
    public static final MoneyAmount STATION_MAINTENANCE_COST = MoneyAmount.of(40);

    public static final MoneyAmount TRUCK_MAINTENANCE_COST_L1 = MoneyAmount.of(500);
    public static final MoneyAmount TRUCK_MAINTENANCE_COST_L2 = MoneyAmount.of(650);
    public static final MoneyAmount BUS_MAINTENANCE_COST_L1   = MoneyAmount.of(700);
    public static final MoneyAmount BUS_MAINTENANCE_COST_L2   = MoneyAmount.of(900);

    public static final int UPGRADE_SPEED_INCREMENT = 1;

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

    public static final int CITY_STARTING_POP_MIN = 5_000;
    public static final int CITY_STARTING_POP_MAX = 10_000;

    private static final int W  = -1; // water
    private static final int B  =  0; // barren field
    private static final int M  =  1; // mountain
    private static final int C  =  2; // city
    private static final int MI =  3; // mine
    private static final int FA =  4; // factory
    private static final int FR =  5; // farm
    private static final int BA =  6; // bakery
    private static final int BU =  7; // butchery
    private static final int R  =  8; // road

    // @formatter:off
    public static final int[][] DUMMY_TILE_MAP = {
        { B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, B, B, B, R, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
        { B, B, B, B, B, B, B, B, B, B, R, R, R, R, B, B, B, B, B, B, B, B, B, B, B, B, B, M, M, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B, B },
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
