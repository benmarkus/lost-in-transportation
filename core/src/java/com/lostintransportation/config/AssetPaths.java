package com.lostintransportation.config;

/**
 * Classpath paths to game asset files such as icons and images.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class AssetPaths
{
    public static final String WINDOW_ICON_COLORED   = "icons/LIT_vehicle_icon_color_64.png";
    public static final String WINDOW_ICON_NOCOLOR   = "icons/LIT_vehicle_icon_nocolor_64.png";

    public static final String GRASS_ISO_SPRITE      = "textures/LIT_grass_iso.png";
    public static final String GRASS_ISO_8DIR_SHEET  = "textures/LIT_grass_iso_8dir.png";
    public static final String WATER_ISO_SPRITE      = "textures/LIT_water_iso.png";
    public static final String WATER_ISO_8DIR_SHEET  = "textures/LIT_water_iso_8dir.png";
    public static final String MOUNTAIN_ISO_SPRITE   = "textures/LIT_mountain_iso.png";
    
    // PLACEHOLDER TEXTURES !!!
    public static final String CITY_ISO_SPRITE       = "textures/LIT_city_iso.png";
    public static final String FACILITY_ISO_SPRITE   = "textures/LIT_facility_iso.png";

    // unexecutable constructor on purpose
    private AssetPaths() { throw new IllegalStateException(); }
}
