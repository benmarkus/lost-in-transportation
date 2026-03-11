package com.lostintransportation.config;

/**
 * Classpath paths to game asset files such as icons and images.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class AssetPaths
{
    public static final String WINDOW_ICON_COLORED = "/assets/icons/LIT_vehicle_icon_color_64.png";
    public static final String WINDOW_ICON_NOCOLOR = "/assets/icons/LIT_vehicle_icon_nocolor_64.png";

    // unexecutable constructor on purpose
    private AssetPaths() { throw new IllegalStateException(); }
}
