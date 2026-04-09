package com.lostintransportation.view.widgets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.scenes.scene2d.Touchable;

import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.controller.GameManager;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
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
        initInputHandling();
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

        float frameWidth = mapWidth + (framePad * 2f);
        float frameHeight = mapHeight + (framePad * 2f);
        float frameX = getX() + getWidth() - frameWidth;
        float frameY = getY() + getHeight() - frameHeight;
        float mapX = frameX + framePad;
        float mapY = frameY + framePad;
        float mapCenterX = mapX + (mapWidth * 0.5f);
        float mapCenterY = mapY + (mapHeight * 0.5f);
        float isoScale = Math.max(1f, rows + cols);
        float isoHalfW = mapWidth / isoScale;
        float isoHalfH = mapHeight / isoScale;
        float markerW = Math.max(1f, isoHalfW + 1f);
        float markerH = Math.max(1f, isoHalfH + 1f);

        Color previousColor = batch.getColor();

        drawRect(batch, frameX, frameY, frameWidth, frameHeight, ViewSettings.MINIMAP_BG_COLOR, parentAlpha);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = grid.getTileAt(row, col);
                if (tile == null) continue;
                float[] minimapPos = gridToMinimap(row, col, rows, cols, mapCenterX, mapCenterY, isoHalfW, isoHalfH);
                float x = minimapPos[0] - (markerW * 0.5f);
                float y = minimapPos[1] - (markerH * 0.5f);
                drawRect(batch, x, y, markerW, markerH, resolveMinimapColor(tile), parentAlpha);
            }
        }

        drawBorder(batch, frameX, frameY, frameWidth, frameHeight, ViewSettings.MINIMAP_BORDER_COLOR, parentAlpha);

        float[][] viewportCorners = getCameraViewportCornersOnGrid(rows, cols);
        float[] topLeft = gridToMinimap(viewportCorners[1][0], viewportCorners[1][1], rows, cols, mapCenterX, mapCenterY, isoHalfW, isoHalfH);
        float[] topRight = gridToMinimap(viewportCorners[3][0], viewportCorners[3][1], rows, cols, mapCenterX, mapCenterY, isoHalfW, isoHalfH);
        float[] bottomRight = gridToMinimap(viewportCorners[2][0], viewportCorners[2][1], rows, cols, mapCenterX, mapCenterY, isoHalfW, isoHalfH);
        float[] bottomLeft = gridToMinimap(viewportCorners[0][0], viewportCorners[0][1], rows, cols, mapCenterX, mapCenterY, isoHalfW, isoHalfH);

        float lineThickness = 1f;
        drawLine(batch, topLeft[0], topLeft[1], topRight[0], topRight[1], lineThickness, ViewSettings.MINIMAP_CAMERA_COLOR, parentAlpha);
        drawLine(batch, topRight[0], topRight[1], bottomRight[0], bottomRight[1], lineThickness, ViewSettings.MINIMAP_CAMERA_COLOR, parentAlpha);
        drawLine(batch, bottomRight[0], bottomRight[1], bottomLeft[0], bottomLeft[1], lineThickness, ViewSettings.MINIMAP_CAMERA_COLOR, parentAlpha);
        drawLine(batch, bottomLeft[0], bottomLeft[1], topLeft[0], topLeft[1], lineThickness, ViewSettings.MINIMAP_CAMERA_COLOR, parentAlpha);
        batch.setColor(previousColor);
    }

    @Override
    public void dispose() {
        // Pixel texture is owned by GameUI.
    }

    private void initInputHandling() {
        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                return handleMinimapClick(x, y);
            }
        });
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

    private void drawLine(Batch batch, float x1, float y1, float x2, float y2, float thickness, Color color, float parentAlpha) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length <= 0.0001f) return;

        float angleDeg = (float) Math.toDegrees(Math.atan2(dy, dx));
        batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
        batch.draw(pixelRegion, x1, y1 - (thickness * 0.5f), 0f, thickness * 0.5f, length, thickness, 1f, 1f, angleDeg);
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

    private float[][] getCameraViewportCornersOnGrid(int rows, int cols) {
        com.badlogic.gdx.graphics.OrthographicCamera camera = gameCamera.getCamera();
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float halfH = camera.viewportHeight * camera.zoom * 0.5f;

        float[][] worldCorners = {
            {camera.position.x - halfW, camera.position.y - halfH},
            {camera.position.x - halfW, camera.position.y + halfH},
            {camera.position.x + halfW, camera.position.y - halfH},
            {camera.position.x + halfW, camera.position.y + halfH}
        };

        float[][] gridCorners = new float[4][2];
        for (int i = 0; i < worldCorners.length; i++) {
            float[] rc = worldToGrid(worldCorners[i][0], worldCorners[i][1]);
            float row = rc[0];
            float col = rc[1];
            if (!Float.isFinite(row) || !Float.isFinite(col)) {
                gridCorners[i][0] = 0f;
                gridCorners[i][1] = 0f;
                continue;
            }
            gridCorners[i][0] = clamp(row, 0f, rows - 1f);
            gridCorners[i][1] = clamp(col, 0f, cols - 1f);
        }
        return gridCorners;
    }

    private float[] gridToMinimap(float row, float col, int rows, int cols, float centerX, float centerY, float halfW, float halfH) {
        float x = centerX + (col - row) * halfW;
        float y = centerY + (((rows + cols - 2f) * 0.5f) - (col + row)) * halfH;
        return new float[] {x, y};
    }

    private boolean handleMinimapClick(float localX, float localY) {
        Grid grid = gameManager.getGrid();
        if (grid == null) return false;

        int rows = grid.getHeight();
        int cols = grid.getWidth();
        if (rows <= 0 || cols <= 0) return false;

        float framePad = ViewSettings.MINIMAP_FRAME_PAD;
        float mapWidth = ViewSettings.MINIMAP_MAX_WIDTH;
        float mapHeight = ViewSettings.MINIMAP_MAX_HEIGHT;
        float frameWidth = mapWidth + (framePad * 2f);
        float frameHeight = mapHeight + (framePad * 2f);
        float mapX = getWidth() - frameWidth + framePad;
        float mapY = getHeight() - frameHeight + framePad;

        if (localX < mapX || localX > mapX + mapWidth || localY < mapY || localY > mapY + mapHeight) {
            return false;
        }

        float mapCenterX = mapX + (mapWidth * 0.5f);
        float mapCenterY = mapY + (mapHeight * 0.5f);
        float isoScale = Math.max(1f, rows + cols);
        float isoHalfW = mapWidth / isoScale;
        float isoHalfH = mapHeight / isoScale;

        float u = (localX - mapCenterX) / isoHalfW;
        float v = ((rows + cols - 2f) * 0.5f) + ((mapCenterY - localY) / isoHalfH);
        float clickedCol = (u + v) * 0.5f;
        float clickedRow = (v - u) * 0.5f;

        float clampedRow = clamp(clickedRow, 0f, rows - 1f);
        float clampedCol = clamp(clickedCol, 0f, cols - 1f);
        gameCamera.centerOnTile(clampedRow, clampedCol);
        return true;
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
