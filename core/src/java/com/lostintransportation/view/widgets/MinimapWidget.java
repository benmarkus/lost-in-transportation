package com.lostintransportation.view.widgets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.lostintransportation.commands.interfaces.QueryInterfaceProvider;
import com.lostintransportation.config.ViewSettings;
import com.lostintransportation.model.Grid;
import com.lostintransportation.model.Tile;
import com.lostintransportation.services.MinimapService;
import com.lostintransportation.view.GameCamera;

public class MinimapWidget extends Widget implements Disposable {
    private final QueryInterfaceProvider queryInterfaceProvider;
    private final GameCamera gameCamera;
    private final TextureRegion pixelRegion;

    public MinimapWidget(QueryInterfaceProvider queryInterfaceProvider, GameCamera gameCamera, TextureRegion pixelRegion) {
        this.queryInterfaceProvider = queryInterfaceProvider;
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

        Grid grid = queryInterfaceProvider.getGrid();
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
        float markerW = Math.max(1f, isoHalfW * 2f + 1f);
        float markerH = Math.max(1f, isoHalfH * 2f + 1f);

        Color previousColor = batch.getColor();

        drawRect(batch, frameX, frameY, frameWidth, frameHeight, ViewSettings.MINIMAP_BG_COLOR, parentAlpha);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = grid.getTileAt(row, col);
                Color tileColor = tile == null ? ViewSettings.MINIMAP_WATER_COLOR : resolveMinimapColor(tile);
                float[] minimapPos = gridToMinimap(row, col, rows, cols, mapCenterX, mapCenterY, isoHalfW, isoHalfH);
                float x = minimapPos[0] - (markerW * 0.5f);
                float y = minimapPos[1] - (markerH * 0.5f);
                drawRect(batch, x, y, markerW, markerH, tileColor, parentAlpha);
            }
        }

        drawBorder(batch, frameX, frameY, frameWidth, frameHeight, ViewSettings.MINIMAP_BORDER_COLOR, parentAlpha);

        drawCameraViewport(
                batch,
                rows, cols,
                mapX, mapY,
                mapWidth, mapHeight,
                mapCenterX, mapCenterY,
                isoHalfW, isoHalfH,
                parentAlpha
        );

        batch.setColor(previousColor);
    }

    @Override
    public void dispose() {
    }

    private void initInputHandling() {
        addListener(new InputListener() {
            private boolean dragging = false;

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                dragging = handleMinimapInteraction(x, y);
                return dragging;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (dragging) {
                    handleMinimapInteraction(x, y);
                }
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                dragging = false;
            }
        });
    }

    private boolean handleMinimapInteraction(float localX, float localY) {
        Grid grid = queryInterfaceProvider.getGrid();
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

    private void drawCameraViewport(
            Batch batch,
            int rows, int cols,
            float mapX, float mapY,
            float mapWidth, float mapHeight,
            float mapCenterX, float mapCenterY,
            float isoHalfW, float isoHalfH,
            float parentAlpha
    ) {
        var camera = gameCamera.getCamera();

        float[] centerGrid = worldToGrid(camera.position.x, camera.position.y);
        float[] centerMini = gridToMinimap(
                centerGrid[0], centerGrid[1],
                rows, cols,
                mapCenterX, mapCenterY,
                isoHalfW, isoHalfH
        );

        float halfWorldW = camera.viewportWidth * camera.zoom * 0.5f;
        float halfWorldH = camera.viewportHeight * camera.zoom * 0.5f;

        float halfTileW = ViewSettings.ISO_TILE_WIDTH * 0.5f;
        float halfTileH = ViewSettings.ISO_TILE_H * 0.5f;

        float gridHalfW = halfWorldW / halfTileW;
        float gridHalfH = halfWorldH / halfTileH;

        float miniHalfW = (gridHalfW + gridHalfH) * 0.5f * isoHalfW;
        float miniHalfH = (gridHalfW + gridHalfH) * 0.5f * isoHalfH;

        float rectX = centerMini[0] - miniHalfW;
        float rectY = centerMini[1] - miniHalfH;
        float rectW = miniHalfW * 2f;
        float rectH = miniHalfH * 2f;

        float clampedX = Math.max(mapX, Math.min(mapX + mapWidth, rectX));
        float clampedY = Math.max(mapY, Math.min(mapY + mapHeight, rectY));

        float clampedMaxX = Math.max(mapX, Math.min(mapX + mapWidth, rectX + rectW));
        float clampedMaxY = Math.max(mapY, Math.min(mapY + mapHeight, rectY + rectH));

        float finalW = clampedMaxX - clampedX;
        float finalH = clampedMaxY - clampedY;

        if (finalW <= 0 || finalH <= 0) return;

        drawBorder(
                batch,
                clampedX,
                clampedY,
                finalW,
                finalH,
                ViewSettings.MINIMAP_CAMERA_COLOR,
                parentAlpha
        );
    }

    private Color resolveMinimapColor(Tile tile) {
        return MinimapService.colorFor(tile);
    }

    private float[] gridToMinimap(float row, float col, int rows, int cols, float centerX, float centerY, float halfW, float halfH) {
        float x = centerX + (col - row) * halfW;
        float y = centerY + (((rows + cols - 2f) * 0.5f) - (col + row)) * halfH;
        return new float[] {x, y};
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