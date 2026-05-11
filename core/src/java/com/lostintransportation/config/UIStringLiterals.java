package com.lostintransportation.config;

/**
 * UI-facing string literals such as button labels, menu text, and window titles.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class UIStringLiterals
{
    public static final String GAME_TITLE = "Lost in Transportation";
    public static final String MAIN_MENU_PLAY_BUTTON_TEXT = "Play";
    public static final String MAIN_MENU_LOAD_BUTTON_TEXT = "Load";
    public static final String MAIN_MENU_EXIT_BUTTON_TEXT = "Exit";
    public static final String GAME_SAVE_BUTTON_TEXT = "Save";

    // Load save screen
    public static final String LOAD_SAVE_TITLE           = "Load Game";
    public static final String LOAD_SAVE_BACK_BUTTON     = "Back";
    public static final String LOAD_SAVE_PREV_BUTTON     = "< Prev";
    public static final String LOAD_SAVE_NEXT_BUTTON     = "Next >";
    public static final String LOAD_SAVE_EMPTY_TEXT      = "No save files found.";
    public static final String LOAD_SAVE_OUTDATED_TEXT   = "Serial version outdated, file cannot be loaded";
    public static final String LOAD_SAVE_DATE_PREFIX     = "Date: ";
    public static final String LOAD_SAVE_CAPITAL_PREFIX  = "Capital: $";
    public static final String LOAD_SAVE_ASSETS_PREFIX   = "Assets: ";

    // Name entry dialog
    public static final String NAME_ENTRY_TITLE        = "Enter Your Name";
    public static final String NAME_ENTRY_START_BUTTON = "Start";

    // Toolkit panel
    public static final String BUILD_ROAD_TOOLTIP_TEXT    = "Place a road on the selected tile";
    public static final String BUILD_STATION_TOOLTIP_TEXT = "Place a station on the selected tile";

    // unexecutable constructor on purpose
    private UIStringLiterals() { throw new IllegalStateException(); }
}
