package com.lostintransportation.config;

/**
 * Visual rendering constants for the isometric game view.
 * <p>
 * This is a utility class and cannot be instantiated.
 */
public /* static */ final class ViewSettings
{
    // Isometric tile dimensions: ~2:1 width-to-height ratio diamond
    public static final int ISO_TILE_WIDTH = 90;
    public static final int ISO_TILE_H     = 45;

    // Background clear color (RGBA)
    public static final float BG_R = 0.08f;
    public static final float BG_G = 0.08f;
    public static final float BG_B = 0.10f;
    public static final float BG_A = 1f;
    public static final int GRID_TOP_PADDING = 40;
    public static final int TILE_SPRITE_OFFSET_Y = 0;

    // Camera zoom
    public static final float ZOOM_STEP = 0.1f;
    public static final float ZOOM_MIN = 0.25f;
    public static final float ZOOM_MAX = 4.0f;

    // unexecutable constructor on purpose
    private ViewSettings() {
        throw new IllegalStateException();
    }
}
