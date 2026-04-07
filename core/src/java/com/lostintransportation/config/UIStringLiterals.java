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

    // unexecutable constructor on purpose
    private UIStringLiterals() { throw new IllegalStateException(); }
}
