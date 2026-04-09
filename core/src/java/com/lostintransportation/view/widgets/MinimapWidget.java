package com.lostintransportation.view.widgets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.scenes.scene2d.Touchable;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.model.enums.SurfaceType;
import com.lostintransportation.model.structures.economysites.EconomySite;
import com.lostintransportation.model.structures.Forest;
import com.lostintransportation.view.GameCamera;

public class MinimapWidget extends Widget implements Disposable {
    private final GameManager gameManager;
    private final GameCamera gameCamera;
    private final TextureRegion pixelRegion;

    public MinimapWidget(GameManager gameManager, GameCamera gameCamera, TextureRegion pixelRegion) {
        this.gameManager = gameManager;
        this.gameCamera = gameCamera;
        this.pixelRegion = pixelRegion;
        setTouchable(Touchable.enabled);
    }

    @Override
    public float getPrefWidth() {
        return ViewSettings.MINIMAP_MAX_WIDTH + (ViewSettings.MINIMAP_FRAME_PAD * 2f);
    }

    @Override
    public float getPrefHeight() {
        return ViewSettings.MINIMAP_MAX_HEIGHT + (ViewSettings.MINIMAP_FRAME_PAD * 2f);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);

        Grid grid = gameManager.getGrid();
        if (grid == null) return;

        int rows = grid.getHeight();
        int cols = grid.getWidth();
        if (rows <= 0 || cols <= 0) return;

        float framePad = ViewSettings.MINIMAP_FRAME_PAD;
        float mapWidth = ViewSettings.MINIMAP_MAX_WIDTH;
        float mapHeight = ViewSettings.MINIMAP_MAX_HEIGHT;
        float cellWidth = mapWidth / cols;
        float cellHeight = mapHeight / rows;

        float frameWidth = mapWidth + (framePad * 2f);
        float frameHeight = mapHeight + (framePad * 2f);
        float frameX = getX() + getWidth() - frameWidth;
        float frameY = getY() + getHeight() - frameHeight;
        float mapX = frameX + framePad;
        float mapY = frameY + framePad;

        Color previousColor = batch.getColor();

        drawRect(batch, frameX, frameY, frameWidth, frameHeight, ViewSettings.MINIMAP_BG_COLOR, parentAlpha);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = grid.getTileAt(row, col);
                if (tile == null) continue;
                float x = mapX + col * cellWidth;
                float y = mapY + (rows - 1 - row) * cellHeight;
                drawRect(batch, x, y, cellWidth, cellHeight, resolveMinimapColor(tile), parentAlpha);
            }
        }

        drawBorder(batch, frameX, frameY, frameWidth, frameHeight, ViewSettings.MINIMAP_BORDER_COLOR, parentAlpha);

        float[] viewportBounds = getCameraViewportBoundsOnGrid(rows, cols);
        float minCol = viewportBounds[0];
        float minRow = viewportBounds[1];
        float maxCol = viewportBounds[2];
        float maxRow = viewportBounds[3];

        float viewX = mapX + minCol * cellWidth;
        float viewY = mapY + (rows - maxRow - 1f) * cellHeight;
        float viewW = Math.max(cellWidth, (maxCol - minCol + 1f) * cellWidth);
        float viewH = Math.max(cellHeight, (maxRow - minRow + 1f) * cellHeight);

        drawBorder(batch, viewX, viewY, viewW, viewH, ViewSettings.MINIMAP_CAMERA_COLOR, parentAlpha);
        batch.setColor(previousColor);
    }

    @Override
    public void dispose() {
        // Pixel texture is owned by GameUI.
    }

    private void drawRect(Batch batch, float x, float y, float width, float height, Color color, float parentAlpha) {
        batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
        batch.draw(pixelRegion, x, y, width, height);
    }

    private void drawBorder(Batch batch, float x, float y, float width, float height, Color color, float parentAlpha) {
        float thickness = 1f;
        drawRect(batch, x, y, width, thickness, color, parentAlpha);
        drawRect(batch, x, y + height - thickness, width, thickness, color, parentAlpha);
        drawRect(batch, x, y, thickness, height, color, parentAlpha);
        drawRect(batch, x + width - thickness, y, thickness, height, color, parentAlpha);
    }

    private Color resolveMinimapColor(Tile tile) {
        return switch (tile.getStructure()) {
            case EconomySite e -> ViewSettings.MINIMAP_SITE_COLOR;
            case Forest f -> ViewSettings.MINIMAP_FOREST_COLOR;
            default -> {
                if (tile.hasRoad()) {
                    yield ViewSettings.MINIMAP_ROAD_COLOR;
                }
                yield switch (tile.getSurfaceType()) {
                    case WATER -> ViewSettings.MINIMAP_WATER_COLOR;
                    case MOUNTAIN -> ViewSettings.MINIMAP_MOUNTAIN_COLOR;
                    default -> ViewSettings.MINIMAP_FIELD_COLOR;
                };
            }
        };
    }

    private float[] getCameraViewportBoundsOnGrid(int rows, int cols) {
        com.badlogic.gdx.graphics.OrthographicCamera camera = gameCamera.getCamera();
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float halfH = camera.viewportHeight * camera.zoom * 0.5f;

        float[][] worldCorners = {
            {camera.position.x - halfW, camera.position.y - halfH},
            {camera.position.x - halfW, camera.position.y + halfH},
            {camera.position.x + halfW, camera.position.y - halfH},
            {camera.position.x + halfW, camera.position.y + halfH}
        };

        float minRow = Float.POSITIVE_INFINITY;
        float maxRow = Float.NEGATIVE_INFINITY;
        float minCol = Float.POSITIVE_INFINITY;
        float maxCol = Float.NEGATIVE_INFINITY;

        for (float[] corner : worldCorners) {
            float[] rc = worldToGrid(corner[0], corner[1]);
            float row = rc[0];
            float col = rc[1];
            if (!Float.isFinite(row) || !Float.isFinite(col)) continue;
            minRow = Math.min(minRow, row);
            maxRow = Math.max(maxRow, row);
            minCol = Math.min(minCol, col);
            maxCol = Math.max(maxCol, col);
        }

        if (!Float.isFinite(minRow) || !Float.isFinite(minCol)) {
            return new float[] {0f, 0f, cols - 1f, rows - 1f};
        }

        minRow = clamp(minRow, 0f, rows - 1f);
        maxRow = clamp(maxRow, 0f, rows - 1f);
        minCol = clamp(minCol, 0f, cols - 1f);
        maxCol = clamp(maxCol, 0f, cols - 1f);

        if (maxRow < minRow) {
            float tmp = maxRow;
            maxRow = minRow;
            minRow = tmp;
        }
        if (maxCol < minCol) {
            float tmp = maxCol;
            maxCol = minCol;
            minCol = tmp;
        }

        return new float[] {minCol, minRow, maxCol, maxRow};
    }

    private float[] worldToGrid(float worldX, float worldY) {
        float halfTileW = ViewSettings.ISO_TILE_WIDTH * 0.5f;
        float halfTileH = ViewSettings.ISO_TILE_H * 0.5f;
        float a = (worldX - gameCamera.getGridOriginX()) / halfTileW;
        float b = (gameCamera.getGridOriginY() - worldY) / halfTileH;
        float col = (a + b) * 0.5f;
        float row = (b - a) * 0.5f;
        return new float[] {row, col};
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
