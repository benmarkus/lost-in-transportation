package com.lostintransportation.config;

/**
 * Classpath paths to game asset files such as icons and images.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class AssetPaths
{
    public static final String WINDOW_ICON_COLORED = "icons/LIT_vehicle_icon_color_64.png";
    public static final String WINDOW_ICON_NOCOLOR = "icons/LIT_vehicle_icon_nocolor_64.png";
    public static final String MONEY_ICON = "icons/LIT_icons_money.png";
    
    //placeholders for future icons
    public static final String ASSETS_ICON = "icons/LIT_icons_assets.png";
    public static final String PLAYER_ICON = "icons/LIT_icons_player.png";
    public static final String INCOME_ICON_POSITIVE = "icons/LIT_icons_income_positive.png";
    public static final String INCOME_ICON_NEGATIVE = "icons/LIT_icons_income_negative.png";
    public static final String INCOME_ICON_NEUTRAL = "icons/LIT_icons_income_neutral.png";

    // unexecutable constructor on purpose
    private AssetPaths() { throw new IllegalStateException(); }
}
