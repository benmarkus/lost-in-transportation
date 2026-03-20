package com.lostintransportation.config;

/**
 * Classpath paths to game asset files such as icons and images.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class AssetPaths
{
    public static final String FONT_MAIN             = "fonts/04b_30__.ttf";
    public static final String FONT_SECONDARY        = "fonts/Jersey20-Regular.ttf";

    public static final String WINDOW_ICON_COLORED   = "icons/LIT_vehicle_icon_color_64.png";
    public static final String WINDOW_ICON_NOCOLOR   = "icons/LIT_vehicle_icon_nocolor_64.png";

    public static final String ICON_PAUSE        = "icons/LIT_icons_pausespeed.png";
    public static final String ICON_NORMAL_SPEED = "icons/LIT_icons_normalspeed.png";
    public static final String ICON_DOUBLE_SPEED = "icons/LIT_icons_doublespeed.png";
    public static final String ICON_QUAD_SPEED   = "icons/LIT_icons_quadspeed.png";

    public static final String GRASS_ISO_SPRITE      = "textures/LIT_grass_iso.png";
    public static final String GRASS_ISO_8DIR_SHEET  = "textures/LIT_grass_iso_8dir.png";
    public static final String WATER_ISO_SPRITE      = "textures/LIT_water_iso.png";
    public static final String WATER_ISO_8DIR_SHEET  = "textures/LIT_water_iso_8dir.png";
    public static final String MOUNTAIN_ISO_SPRITE   = "textures/LIT_mountain_iso.png";
    
    // PLACEHOLDER TEXTURES !!!
    public static final String CITY_ISO_SPRITE       = "textures/LIT_city_iso.png";
    public static final String FACILITY_ISO_SPRITE   = "textures/LIT_facility_iso.png";

    public static final String INCOME_ICON_POSITIVE = "icons/LIT_icons_income_positive.png";
    public static final String INCOME_ICON_NEGATIVE = "icons/LIT_icons_income_negative.png";
    public static final String INCOME_ICON_NEUTRAL  = "icons/LIT_icons_income_netural.png";
    public static final String ASSETS_ICON          = "icons/LIT_icons_assets.png";
    public static final String MONEY_ICON           = "icons/LIT_icons_money.png";
    public static final String PLAYER_ICON          = "icons/LIT_icons_player.png";

    public static final String MUSIC_TRACK_ITALIAN  = "audio/music/italian.wav";
    public static final String MUSIC_TRACK_BEEP4    = "audio/music/beep4.wav";

    
    // unexecutable constructor on purpose
    private AssetPaths() { throw new IllegalStateException(); }
}
