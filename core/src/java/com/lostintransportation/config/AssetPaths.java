package com.lostintransportation.config;

/**
 * Classpath paths to game asset files such as icons and images.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class AssetPaths
{
    public static final String FONT_MAIN             = "fonts/04b_30__.ttf";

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

    public static final String CITY_ISO_SPRITE       = "textures/LIT_city_iso.png";
    // PLACEHOLDER TEXTURES !!!
    public static final String FACILITY_ISO_SPRITE   = "textures/LIT_facility_iso.png";

    // Road tile sprites — indexed by 4-bit neighbor bitmask (NW=bit0, NE=bit1, SE=bit2, SW=bit3)
    private static final String ROADS = "textures/roads/";
    public static final String[] ROAD_ISO_SPRITES = {
        ROADS + "LIT_iso_roadsingleton.png",      //  0: ----
        ROADS + "LIT_iso_roadend_nw.png",         //  1: NW--
        ROADS + "LIT_iso_roadend_ne.png",         //  2: -NE-
        ROADS + "LIT_iso_roadturn_nwne.png",      //  3: NWNE
        ROADS + "LIT_iso_roadend_se.png",         //  4: --SE
        ROADS + "LIT_iso_roadstraight_senw.png",  //  5: NW-SE
        ROADS + "LIT_iso_roadturn_nese.png",      //  6: -NESE
        ROADS + "LIT_iso_roadtsect_nw.png",       //  7: NW+NE+SE (SW missing)
        ROADS + "LIT_iso_roadend_sw.png",         //  8: ---SW
        ROADS + "LIT_iso_roadturn_swnw.png",      //  9: NW--SW
        ROADS + "LIT_iso_roadstraight_swne.png",  // 10: -NE-SW
        ROADS + "LIT_iso_roadtsect_ne.png",       // 11: NW+NE+SW (SE missing)
        ROADS + "LIT_iso_roadturn_sesw.png",      // 12: --SESW
        ROADS + "LIT_iso_roadtsect_se.png",       // 13: NW+SE+SW (NE missing)
        ROADS + "LIT_iso_roadtsect_sw.png",       // 14: NE+SE+SW (NW missing)
        ROADS + "LIT_iso_road4waysect.png",       // 15: NWNESESW
    };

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
