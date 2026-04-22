package com.lostintransportation.config;

import com.badlogic.gdx.graphics.Color;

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

    public static final Color BG_COLOR = new Color(0.17f, 0.33f, 0.52f, 1f);

    public static final int GRID_TOP_PADDING = 40;
    public static final int TILE_SPRITE_OFFSET_Y = 0;

    // Vehicle sprite sheet layout (LIT_iso_bus_16dir.png)
    // 16 frames in a single row, ordered clockwise starting at S (frame 0 = south, 22.5° per step):
    //   0=S, 2=SW, 4=W, 6=NW, 8=N, 10=NE, 12=E, 14=SE
    public static final int VEHICLE_FRAME_SIZE      = 256; // source frame width and height in pixels
    public static final int VEHICLE_DIRECTION_COUNT = 16;
    public static final int   VEHICLE_DRAW_SIZE       = 36;   // on-screen draw size in pixels
    public static final int   VEHICLE_TRUCK_DRAW_SIZE = 18;   // trucks are half the source resolution
    public static final float VEHICLE_LANE_OFFSET     = 0.25f; // fraction of half-tile to displace perpendicular to heading
    public static final int VEHICLE_DIR_SW          = 2;   // row increasing  (lower-left in screen)
    public static final int VEHICLE_DIR_NW          = 6;   // col decreasing  (upper-left in screen)
    public static final int VEHICLE_DIR_NE          = 10;  // row decreasing  (upper-right in screen)
    public static final int VEHICLE_DIR_SE          = 14;  // col increasing  (lower-right in screen)

    // Grid lines
    public static final Color GRIDLINE_COLOR = new Color(1f, 1f, 1f, 0.15f);

    // Camera zoom
    public static final float ZOOM_STEP = 0.1f;
    public static final float ZOOM_MIN = 0.25f;
    public static final float ZOOM_MAX = 4.0f;

    // Widget settings
    public static final Color SPEED_WIDGET_ACTIVE_TINT   = new Color(1f,    1f,    1f,    1f);
    public static final Color SPEED_WIDGET_INACTIVE_TINT = new Color(0.3f,  0.3f,  0.3f,  1f);
    public static final Color SPEED_WIDGET_BACKGROUND    = Color.BLACK;
    public static final int   SPEED_WIDGET_BUTTON_SIZE   = 36;
    public static final float SPEED_WIDGET_BUTTON_PAD    = 4f;
    public static final int   DATE_WIDGET_FONT_SIZE      = 12;
    public static final int   STATUS_BAR_FONT_SIZE       = 18;
    public static final Color STATUS_BAR_COLOR           = Color.BLACK;
    public static final int   INFO_BOX_FONT_SIZE         = 16;
    public static final int   TOOLKIT_PANEL_WIDTH        = 500;
    public static final int   TOOLKIT_PANEL_HEIGHT       = 100;
    public static final Color TOOLKIT_PANEL_COLOR        = Color.BLACK;
    public static final int   TOOLKIT_BUTTON_SIZE        = 75;
    public static final int   TOOLKIT_BUTTON_PAD         = 20;
    public static final int   TOOLKIT_FONT_SIZE          = 12;
    public static final float PURCHASE_BUTTON_HIGHLIGHT_SECONDS = 0.35f;

    // HUD close button
    public static final Color  HUD_CLOSE_BUTTON_COLOR     = new Color(1f, 0f, 0f, 1f);
    public static final String HUD_CLOSE_BUTTON_TEXT      = "x";
    public static final int    HUD_CLOSE_BUTTON_FONT_SIZE = 20;
    public static final int    HUD_CLOSE_BUTTON_SIZE      = 40;
    public static final int    HUD_WIDGET_PAD             = 10;

    // Minimap
    public static final float MINIMAP_MARGIN       = 12f;
    public static final float MINIMAP_MAX_WIDTH    = 250f;
    public static final float MINIMAP_MAX_HEIGHT   = 190f;
    public static final float MINIMAP_FRAME_PAD    = 4f;
    public static final Color MINIMAP_BORDER_COLOR = Color.WHITE;
    public static final Color MINIMAP_FIELD_COLOR    = new Color(0.149f, 0.569f, 0.133f, 1f);
    public static final Color MINIMAP_WATER_COLOR    = new Color(0.17f, 0.33f, 0.52f, 1f);
    public static final Color MINIMAP_MOUNTAIN_COLOR = new Color(0.1f, 0.1f, 0.1f, 1f);
    public static final Color MINIMAP_FOREST_COLOR_1 = new Color(0.10f, 0.45f, 0.08f, 1f);
    public static final Color MINIMAP_FOREST_COLOR_2 = new Color(0.08f, 0.35f, 0.06f, 1f);
    public static final Color MINIMAP_FOREST_COLOR_3 = new Color(0.05f, 0.25f, 0.05f, 1f);
    public static final Color MINIMAP_FOREST_COLOR_4 = new Color(0.03f, 0.15f, 0.03f, 1f);
    public static final Color MINIMAP_ROAD_COLOR     = Color.GRAY;
    public static final Color MINIMAP_CITY_COLOR     = new Color(0.88f, 0.50f, 0.20f, 1f);
    public static final Color MINIMAP_MINE_COLOR     = new Color(0.50f, 0.30f, 0.10f, 1f);
    public static final Color MINIMAP_FACTORY_COLOR  = new Color(0.45f, 0.25f, 0.60f, 1f);
    public static final Color MINIMAP_FARM_COLOR     = new Color(0.95f, 0.95f, 0.05f, 1f);
    public static final Color MINIMAP_BAKERY_COLOR   = new Color(0.98f, 0.70f, 0.55f, 1f);
    public static final Color MINIMAP_BUTCHERY_COLOR = new Color(0.70f, 0.10f, 0.10f, 1f);
    public static final Color MINIMAP_SITE_COLOR     = MINIMAP_CITY_COLOR;
    public static final Color MINIMAP_CAMERA_COLOR   = new Color(1f, 1f, 1f, 0.95f);
    public static final Color MINIMAP_BG_COLOR = MINIMAP_WATER_COLOR;

    // Game-over dialog
    public static final Color  GAME_OVER_OVERLAY_COLOR      = new Color(0f,    0f,    0f,    0.65f);
    public static final Color  GAME_OVER_PANEL_COLOR        = new Color(0.12f, 0.12f, 0.14f, 0.97f);
    public static final String GAME_OVER_TITLE_TEXT         = "Game Over";
    public static final String GAME_OVER_RETURN_BUTTON_TEXT = "Back to Menu";
    public static final int    GAME_OVER_TITLE_FONT_SIZE    = 28;
    public static final int    GAME_OVER_BODY_FONT_SIZE     = 18;
    public static final int    GAME_OVER_PANEL_PAD          = 40;
    public static final int    GAME_OVER_TITLE_PAD_BOTTOM   = 16;
    public static final int    GAME_OVER_MESSAGE_PAD_BOTTOM = 32;
    public static final int    GAME_OVER_BUTTON_PAD_V       = 8;
    public static final int    GAME_OVER_BUTTON_PAD_H       = 24;

    //GAME MENU
    public static final int MAIN_MENU_FONT_SIZE = 64;
    public static final int MAIN_MENU_BUTTON_FONT_SIZE = 24;

    // Load save screen
    public static final int LOAD_SAVE_TITLE_FONT_SIZE  = 48;
    public static final int LOAD_SAVE_BUTTON_FONT_SIZE = 20;
    public static final int LOAD_SAVE_DETAIL_FONT_SIZE = 16;
    public static final int LOAD_SAVE_PAGE_SIZE        = 3;
    public static final int LOAD_SAVE_THUMBNAIL_SIZE   = 70;
    public static final int LOAD_SAVE_ENTRY_HEIGHT     = 90;

    // Truck shop
    public static final int   TRUCK_SHOP_TITLE_FONT_SIZE = 16;
    public static final int   TRUCK_SHOP_FONT_SIZE        = 12;
    public static final int   TRUCK_SHOP_SPRITE_SIZE      = 64;
    public static final int   TRUCK_SHOP_BUS_SPRITE_SIZE  = 96;
    public static final int   TRUCK_SHOP_BADGE_SIZE       = 42;
    public static final int   TRUCK_SHOP_CARD_WIDTH       = 120;
    public static final int   TRUCK_SHOP_CARD_HEIGHT      = 125;
    public static final int   TRUCK_SHOP_CARD_ICON_SIZE   = 20;
    public static final int   TRUCK_SHOP_CARD_PAD         = 8;
    public static final int   TRUCK_SHOP_SCROLL_WIDTH     = 620;
    public static final float TRUCK_SHOP_PAD              = 12f;

    // Command failure feedback
    public static final int   FEEDBACK_FONT_SIZE      = 18;
    public static final float FEEDBACK_LABEL_Y_FACTOR = 0.75f;
    public static final float FEEDBACK_FLOAT_DISTANCE = 60f;
    public static final float FEEDBACK_DURATION       = 2f;

    //Raycaster for grid picking
    public static final Color DEFAULT_TILE_TINT = new Color(1f, 1f, 1f, 1f);
    public static final Color SELECTED_TILE_TINT = new Color(0.5f, 0.5f, 0.5f, 1f);
    public static final int DEFAULT_SPRITE_H = ISO_TILE_H + 1;
    public static final int DEFAULT_SPRITE_W = ISO_TILE_WIDTH + 1;
    public static final int MAX_DEPTH_LOOKAHEAD;
    static {
        int halfH = ISO_TILE_H / 2;
        MAX_DEPTH_LOOKAHEAD = (DEFAULT_SPRITE_H - halfH + halfH - 1) / halfH;
    }

    // unexecutable constructor on purpose
    private ViewSettings() {
        throw new IllegalStateException();
    }
}
